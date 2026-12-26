package com.github.catizard.ginger.mail.service

import com.github.catizard.ginger.mail.model.SendMailResult
import com.github.catizard.ginger.mail.model.SendMailVo
import jakarta.mail.Authenticator
import jakarta.mail.Message
import jakarta.mail.MessagingException
import jakarta.mail.PasswordAuthentication
import jakarta.mail.Session
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeBodyPart
import jakarta.mail.internet.MimeMessage
import jakarta.mail.internet.MimeMultipart
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Properties

@Service
class MailService(
    @Value($$"${CLOUDFLARE_TOKEN}") private val token: String = "",
) {
    fun send(request: SendMailVo): SendMailResult {
        validate(request)
        if (token.isBlank()) {
            throw IllegalStateException("CLOUDFLARE_TOKEN is not configured")
        }

        try {
            val session = buildSession()
            val message = buildMessage(session, request)
            session.getTransport("smtps").use { transport ->
                transport.connect(SMTP_HOST, SMTP_PORT, SMTP_USERNAME, token)
                transport.sendMessage(message, message.allRecipients)
            }
            return SendMailResult(
                messageID = message.messageID ?: "",
                recipients = request.to + request.cc + request.bcc,
            )
        } catch (ex: MessagingException) {
            throw IllegalStateException("Failed to send email through Cloudflare SMTP: ${ex.message}", ex)
        }
    }

    private fun validate(request: SendMailVo) {
        if (request.from.isBlank()) {
            throw IllegalArgumentException("Sender (from) cannot be empty")
        }
        if (request.to.isEmpty() && request.cc.isEmpty() && request.bcc.isEmpty()) {
            throw IllegalArgumentException("At least one recipient must be provided")
        }
        if (request.subject.isBlank()) {
            throw IllegalArgumentException("Subject cannot be empty")
        }
        if (request.text.isNullOrBlank() && request.html.isNullOrBlank()) {
            throw IllegalArgumentException("Either text or html content must be provided")
        }
    }

    private fun buildSession(): Session {
        val props = Properties().apply {
            put("mail.smtps.host", SMTP_HOST)
            put("mail.smtps.port", SMTP_PORT.toString())
            put("mail.smtps.auth", "true")
            put("mail.smtps.ssl.enable", "true")
        }
        return Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication() = PasswordAuthentication(SMTP_USERNAME, token)
        })
    }

    private fun buildMessage(session: Session, request: SendMailVo): MimeMessage {
        val message = MimeMessage(session).apply {
            setFrom(InternetAddress(request.from))
            setRecipients(Message.RecipientType.TO, request.to.toInternetAddresses())
            setRecipients(Message.RecipientType.CC, request.cc.toInternetAddresses())
            setRecipients(Message.RecipientType.BCC, request.bcc.toInternetAddresses())
            request.replyTo?.takeIf { it.isNotBlank() }?.let {
                setReplyTo(arrayOf(InternetAddress(it)))
            }
            setSubject(request.subject, "UTF-8")

            val text = request.text?.takeIf { it.isNotBlank() }
            val html = request.html?.takeIf { it.isNotBlank() }
            when {
                text != null && html != null -> {
                    val multipart = MimeMultipart("alternative")
                    multipart.addBodyPart(MimeBodyPart().apply { setText(text, "UTF-8") })
                    multipart.addBodyPart(MimeBodyPart().apply { setText(html, "UTF-8", "html") })
                    setContent(multipart)
                }
                html != null -> setContent(html, "text/html; charset=UTF-8")
                text != null -> setText(text, "UTF-8")
            }

            request.headers.forEach { (name, value) -> setHeader(name, value) }
            saveChanges()
        }
        return message
    }

    private fun List<String>.toInternetAddresses(): Array<InternetAddress> =
        filter { it.isNotBlank() }.map { InternetAddress(it) }.toTypedArray()

    companion object {
        private const val SMTP_HOST = "smtp.mx.cloudflare.net"
        private const val SMTP_PORT = 465
        private const val SMTP_USERNAME = "api_token"
    }
}
