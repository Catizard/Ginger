package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.admin.AdminUser
import com.github.catizard.ginger.admin.service.AdminService
import com.github.catizard.ginger.admin.service.LoginRateLimiter
import com.github.catizard.ginger.ip.IPHelper
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/admin")
class AdminController(
    private val adminService: AdminService,
    private val loginRateLimiter: LoginRateLimiter,
    private val ipHelper: IPHelper,
) {
    @PostMapping("/login")
    fun login(@RequestBody credit: AdminUser, request: HttpServletRequest): ResponseEntity<String> {
        val clientKey = ipHelper.getClientIP(request) ?: "unknown"
        if (!loginRateLimiter.tryAcquire(clientKey)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, loginRateLimiter.windowSeconds.toString())
                .body("Too many login attempts, please try again later")
        }

        val token = adminService.login(credit) ?: return ResponseEntity.status(401).build()
        loginRateLimiter.reset(clientKey)
        return ResponseEntity.ok(token)
    }

    @GetMapping("/verify")
    fun verify(): ResponseEntity<Unit> {
        return ResponseEntity.ok().build()
    }
}