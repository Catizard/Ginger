package com.github.catizard.ginger.ip

import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.servlet.http.HttpServletRequest
import org.lionsoul.ip2region.service.Config
import org.lionsoul.ip2region.service.Ip2Region
import org.springframework.context.annotation.Bean
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component

@Component
class IPHelper(private val ip2Region: Ip2Region) {
    companion object {
        val logger = KotlinLogging.logger {  }
    }

    private val unknown = "UNKOWN"

    fun getClientIP(request: HttpServletRequest): String? {
        // 1. Try CF-Connecting-IP
        simpleMatch(request, "CF-Connecting-IP")?.let { return it }

        // 1. Try X-Forwarded-For
        fromForwardFor(request)?.let { return it }

        // 2. Try Proxy-Client-IP
        simpleMatch(request, "Proxy-Client-IP")?.let { return it }

        // 3. Try WL-Proxy-Client-IP
        simpleMatch(request, "WL-Proxy-Client-IP")?.let { return it }

        // 4. Try X-Real-IP
        simpleMatch(request, "X-Real-IP")?.let { return it }


        // No idea, falling to remoteAddr
        return request.remoteAddr
    }

    fun isCNIP(request: HttpServletRequest): Boolean {
        val ip = getClientIP(request) ?: return false
        val search = ip2Region.search(ip)
        logger.info { "Got ip: $ip, lookup result: $search" }
        return search.startsWith("中国")
    }

    private fun fromForwardFor(request: HttpServletRequest): String? {
        val ip = request.getHeader("X-Forwarded-For")
        if (ip == null || ip.isEmpty() || unknown.equals(ip, ignoreCase = true)) {
            return null
        }
        val ips = ip.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        for (subIp in ips) {
            val trimmedIp = subIp.trim { it <= ' ' }
            if (trimmedIp.isNotEmpty() && !unknown.equals(trimmedIp, ignoreCase = true)) {
                return trimmedIp
            }
        }
        return null
    }

    private fun simpleMatch(request: HttpServletRequest, headerName: String): String? {
        val ip = request.getHeader(headerName)
        if (ip != null && ip.isNotEmpty() && !unknown.equals(ip, ignoreCase = true)) {
            logger.info { "ip matched with header: $headerName" }
            return ip
        }
        return null
    }
}

@Component
class IP2RegionBuilder {
    @Bean
    fun ip2Region(): Ip2Region {
        val v4Config = Config.custom()
            .setCachePolicy(Config.BufferCache)
            .setXdbInputStream(ClassPathResource("ip2region_v4.xdb").inputStream)
            .asV4()
        val v6Config = Config.custom()
            .setCachePolicy(Config.BufferCache)
            .setXdbInputStream(ClassPathResource("ip2region_v6.xdb").inputStream)
            .asV6()
        return Ip2Region.create(v4Config, v6Config)
    }
}