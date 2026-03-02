package com.github.catizard.ginger.util

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor

@Component
@Profile("prod")
class AdminTokenInterceptor : HandlerInterceptor {
    @Value($$"${ADMIN_TOKEN}")
    private val adminToken: String = ""

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        if (handler !is HandlerMethod) return true
        if (!handler.hasMethodAnnotation(RequiresAdminToken::class.java)) return true

        val token = request.getHeader("X-Admin-Token")

        if (adminToken == token) {
            return true
        }

        response.status = HttpServletResponse.SC_UNAUTHORIZED
        response.writer.write("Invalid or missing admin token")
        return false
    }
}

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class RequiresAdminToken