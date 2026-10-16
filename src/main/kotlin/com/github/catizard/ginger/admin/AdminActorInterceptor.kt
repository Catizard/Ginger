package com.github.catizard.ginger.admin

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor

/**
 * An interceptor that sets the admin identity from header field 'X-Actor'. This can be viewed
 *  as a subset of `AdminTokenInterceptor`. The reason having this is because the other one
 *  is only present in prod profile. So we need this to test things in local profiles.
 */
@Component
@Profile("!prod")
class AdminActorInterceptor: HandlerInterceptor {
    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        OperatorContext.clear()

        if (handler !is HandlerMethod) return true

        val actor = request.getHeader("X-Actor")
        if (actor != null && actor != "") {
            OperatorContext.set(actor)
        }

        return true
    }
}