package com.github.catizard.ginger.util

import org.springframework.core.MethodParameter
import org.springframework.http.HttpInputMessage
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice
import java.lang.reflect.Type

@ControllerAdvice
class PageParamAdvice : RequestBodyAdvice {
    override fun supports(
        methodParameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): Boolean {
        return HasPage::class.java.isAssignableFrom(methodParameter.parameterType)
    }

    override fun beforeBodyRead(
        inputMessage: HttpInputMessage,
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): HttpInputMessage {
        return inputMessage
    }

    override fun afterBodyRead(
        body: Any,
        inputMessage: HttpInputMessage,
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): Any {
        val body = body as HasPage
        val mustBePaged = parameter.hasMethodAnnotation(MustBePaged::class.java);
        if (mustBePaged && body.getPageRequest() == null) {
            throw IllegalArgumentException("Parameter ${parameter.parameterName} must have pageRequest")
        }
        val req = body.getPageRequest() ?: return body

        req.page = 1.coerceAtLeast(req.page)
        req.pageSize = 10.coerceAtLeast(req.pageSize)
        req.pageSize = 100.coerceAtMost(req.pageSize)
        return body
    }

    override fun handleEmptyBody(
        body: Any?,
        inputMessage: HttpInputMessage,
        parameter: MethodParameter,
        targetType: Type,
        converterType: Class<out HttpMessageConverter<*>>
    ): Any? {
        return body
    }

}