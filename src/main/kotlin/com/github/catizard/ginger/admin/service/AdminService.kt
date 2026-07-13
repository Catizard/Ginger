package com.github.catizard.ginger.admin.service

import com.github.catizard.ginger.admin.AdminUser
import com.github.catizard.ginger.admin.service.JWTHelper
import com.github.catizard.ginger.admin.mapper.AdminUserMapper
import org.mindrot.jbcrypt.BCrypt
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service

@Service
class AdminService(
    private val adminUserMapper: AdminUserMapper,
    private val jwtHelper: JWTHelper
) {
    /**
     * Login into the admin backend module
     *
     * @return A jwt token if successfully logined, otherwise null
     */
    fun login(credit: AdminUser): String? {
        val adminUser = adminUserMapper.findByAccount(credit.account) ?: return null
        if (BCrypt.checkpw(credit.password, adminUser.password)) {
            return jwtHelper.generateToken(adminUser.account)
        }
        return null
    }
}