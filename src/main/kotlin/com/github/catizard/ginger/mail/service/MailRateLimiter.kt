package com.github.catizard.ginger.mail.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory per-IP rate limiter for the mail forwarding endpoint.
 *
 * Uses a fixed time window. State is not shared between instances and resets on restart.
 */
@Component
class MailRateLimiter(
    @Value($$"${mail.rate-limit.max-attempts:2}") private val maxAttempts: Int = 2,
    @Value($$"${mail.rate-limit.window-seconds:60}") val windowSeconds: Long = 60,
) {
    private class Window(val startedAt: Long, var count: Int)

    private val windows = ConcurrentHashMap<String, Window>()

    fun tryAcquire(key: String): Boolean {
        val now = System.currentTimeMillis()
        cleanup(now)

        val window = windows.compute(key) { _, current ->
            when {
                current == null || now - current.startedAt >= windowSeconds * 1000 -> Window(now, 1)
                else -> current.apply { count++ }
            }
        }!!

        return window.count <= maxAttempts
    }

    fun reset(key: String) {
        windows.remove(key)
    }

    private fun cleanup(now: Long) {
        if (windows.size < CLEANUP_THRESHOLD) return
        windows.entries.removeIf { now - it.value.startedAt >= windowSeconds * 1000 }
    }

    companion object {
        private const val CLEANUP_THRESHOLD = 10_000
    }
}
