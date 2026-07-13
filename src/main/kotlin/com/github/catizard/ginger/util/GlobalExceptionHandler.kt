package com.github.catizard.ginger.util

import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.servlet.ServletRequest
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.time.Instant

@ControllerAdvice
class GlobalExceptionHandler {
    companion object {
        private val log = KotlinLogging.logger {}
    }

    @ExceptionHandler(Throwable::class)
    fun handleAllExceptions(ex: Exception, request: ServletRequest?): ResponseEntity<ErrorResponse> {

        log.error(ex) { "Unexpected error occurred" }

        val message = ex.message ?: "Internal server error"
        val path = (request as? HttpServletRequest)?.requestURI
        val response = ErrorResponse(message = message, path = path)

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(response)
    }
}

data class ErrorResponse(
    val message: String,
    val timestamp: Instant = Instant.now(),
    val path: String? = null,
)