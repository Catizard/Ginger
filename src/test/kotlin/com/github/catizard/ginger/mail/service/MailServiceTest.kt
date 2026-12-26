package com.github.catizard.ginger.mail.service

import com.github.catizard.ginger.mail.model.SendMailVo
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MailServiceTest {
    private val service = MailService(token = "cf-token")

    private fun validRequest() = SendMailVo(
        from = "noreply@example.com",
        to = listOf("to@example.com"),
        subject = "Hello",
        text = "World",
    )

    @Test
    fun `rejects empty from`() {
        val ex = assertFailsWith<IllegalArgumentException> {
            service.send(validRequest().copy(from = ""))
        }
        assertTrue(ex.message!!.contains("from"))
    }

    @Test
    fun `rejects missing recipients`() {
        val ex = assertFailsWith<IllegalArgumentException> {
            service.send(validRequest().copy(to = emptyList()))
        }
        assertTrue(ex.message!!.contains("recipient"))
    }

    @Test
    fun `rejects missing content`() {
        val ex = assertFailsWith<IllegalArgumentException> {
            service.send(validRequest().copy(text = null, html = null))
        }
        assertTrue(ex.message!!.contains("content"))
    }

    @Test
    fun `rejects missing token`() {
        val ex = assertFailsWith<IllegalStateException> {
            MailService(token = "").send(validRequest())
        }
        assertTrue(ex.message!!.contains("CLOUDFLARE_TOKEN"))
    }
}
