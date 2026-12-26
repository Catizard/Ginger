package com.github.catizard.ginger.mail.service

import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MailRateLimiterTest {
    @Test
    fun `allows at most two requests per window per key`() {
        val limiter = MailRateLimiter(maxAttempts = 2, windowSeconds = 60)

        assertTrue(limiter.tryAcquire("1.2.3.4"))
        assertTrue(limiter.tryAcquire("1.2.3.4"))
        assertFalse(limiter.tryAcquire("1.2.3.4"))

        assertTrue(limiter.tryAcquire("5.6.7.8"))
    }
}
