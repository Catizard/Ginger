package com.github.catizard.ginger.admin

class AdminUser(
    val id: Int = 0,
    val account: String,
    val password: String,
)

class AdminUserDto(
    val id: Int,
    val account: String,
)