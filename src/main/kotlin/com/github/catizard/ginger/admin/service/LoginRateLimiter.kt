package com.github.catizard.ginger.admin.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

/**
 * A lightweight, dependency-free rate limiter for the admin login endpoint.
 *
 * Attempts are counted per client key in a fixed time window. The state is kept
 * in-memory, so it is not shared between instances and resets on restart.
 */
@Component
class LoginRateLimiter(
    @Value($$"${admin.login.rate-limit.max-attempts:5}") private val maxAttempts: Int = 5,
    @Value($$"${admin.login.rate-limit.window-seconds:60}") val windowSeconds: Long = 60,
) {
    private class Window(val startedAt: Long, var count: Int)

    private val windows = ConcurrentHashMap<String, Window>()

    /**
     * Record an attempt for [key] and return whether it is still within the limit.
     */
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

    /**
     * Clear the attempt counter for [key], e.g. after a successful login.
     */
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
