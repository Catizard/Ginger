package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.admin.AdminUser
import com.github.catizard.ginger.admin.service.AdminService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/admin")
class AdminController(
    private val adminService: AdminService,
) {
    @PostMapping("/login")
    fun login(@RequestBody credit: AdminUser): ResponseEntity<String> {
        val token = adminService.login(credit) ?: return ResponseEntity.status(401).build()
        return ResponseEntity.ok(token)
    }

    @GetMapping("/verify")
    fun verify(): ResponseEntity<Unit> {
        return ResponseEntity.ok().build()
    }
}