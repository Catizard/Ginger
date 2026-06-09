package com.github.catizard.ginger

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync

@EnableAsync
@SpringBootApplication
class GingerApplication

fun main(args: Array<String>) {
    runApplication<GingerApplication>(*args)
}
