package com.github.catizard.ginger.admin.config

import com.github.catizard.ginger.admin.AdminTokenInterceptor
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
@Profile("prod")
class ProdWebConfig(val adminTokenInterceptor: AdminTokenInterceptor) : WebMvcConfigurer {
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(adminTokenInterceptor)
            .addPathPatterns("/api/v1/admin/**")
            .excludePathPatterns("/api/v1/admin/login")
    }
}