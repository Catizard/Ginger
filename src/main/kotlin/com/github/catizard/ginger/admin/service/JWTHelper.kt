package com.github.catizard.ginger.admin.service

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.Date

/**
 * Help creating and validating JWT token
 */
@Component
class JWTHelper {
    @Value($$"${JWT_TOKEN}")
    private val SECRET_KEY: String = ""

    fun validateToken(inToken: String?): String? {
        if (inToken == null) {
            return null
        }

        val token = if (inToken.startsWith("Bearer ")) {
            inToken.substring(7)
        } else {
            inToken
        }

        return try {
            val key = Keys.hmacShaKeyFor(SECRET_KEY.toByteArray())
            val claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload

            claims.subject
        } catch (e: Exception) {
            null
        }
    }

    fun generateToken(userName: String): String {
        val key = Keys.hmacShaKeyFor(SECRET_KEY.toByteArray())

        return Jwts.builder()
            .subject(userName)
            .issuedAt(Date.from(Instant.now()))
            .expiration(Date.from(Instant.now().plusSeconds(86400)))
            .signWith(key)
            .compact()
    }
}