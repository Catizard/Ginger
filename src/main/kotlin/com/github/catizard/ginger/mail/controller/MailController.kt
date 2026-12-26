package com.github.catizard.ginger.mail.controller

import com.github.catizard.ginger.ip.IPHelper
import com.github.catizard.ginger.mail.model.SendMailResult
import com.github.catizard.ginger.mail.model.SendMailVo
import com.github.catizard.ginger.mail.service.MailRateLimiter
import com.github.catizard.ginger.mail.service.MailService
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/mail")
class MailController(
    private val service: MailService,
    private val rateLimiter: MailRateLimiter,
    private val ipHelper: IPHelper,
) {
    /**
     * Forward an email through Cloudflare Email Sending.
     *
     * Either `text` or `html` must be provided. `to`, `cc` and `bcc` accept either a single address or a list.
     * Rate limited to at most 2 requests per minute per client IP.
     */
    @PostMapping("/forward")
    fun forward(
        @RequestBody requestVo: SendMailVo,
        request: HttpServletRequest,
    ): ResponseEntity<Any> {
        val clientKey = ipHelper.getClientIP(request) ?: "unknown"
        if (!rateLimiter.tryAcquire(clientKey)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, rateLimiter.windowSeconds.toString())
                .body("Too many mail forwarding requests, please try again later")
        }

        return ResponseEntity.ok(service.send(requestVo))
    }
}
