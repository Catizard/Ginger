package com.github.catizard.ginger.admin.config

import com.github.catizard.ginger.admin.AdminActorInterceptor
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
@Profile("!prod")
class LocalWebConfig(val adminActorInterceptor: AdminActorInterceptor): WebMvcConfigurer {
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(adminActorInterceptor)
    }
}