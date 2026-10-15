package com.github.catizard.ginger.admin

import com.github.catizard.ginger.admin.service.JWTHelper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor

@Component
@Profile("prod")
class AdminTokenInterceptor(
    private val jwtHelper: JWTHelper
) : HandlerInterceptor {
    @Value($$"${ADMIN_TOKEN}")
    private val adminToken: String = ""

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        OperatorContext.clear()

        if (handler !is HandlerMethod) return true

        val token = request.getHeader("X-Admin-Token")

        if (adminToken == token) {
            val actor = request.getHeader("X-Actor")
            if (actor != null && actor != "") {
                OperatorContext.set(actor)
            }
            return true
        }

        val authorization = request.getHeader("Authorization")

        val who = jwtHelper.validateToken(authorization)
        if (who != null) {
            OperatorContext.set(who)
            return true
        }

        response.status = HttpServletResponse.SC_UNAUTHORIZED
        response.writer.write("Invalid or missing admin token")
        return false
    }

    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        ex: Exception?
    ) {
        OperatorContext.clear()
    }
}