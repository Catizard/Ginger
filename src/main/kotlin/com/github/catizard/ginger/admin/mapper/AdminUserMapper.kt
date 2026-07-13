package com.github.catizard.ginger.admin.mapper

import com.github.catizard.ginger.admin.AdminUser
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

@Mapper
interface AdminUserMapper {
    @Select("SELECT * FROM admin_users WHERE account = #{account}")
    fun findByAccount(@Param("account") account: String): AdminUser?
}