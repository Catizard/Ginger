package com.github.catizard.ginger

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class GingerApplication

fun main(args: Array<String>) {
    runApplication<GingerApplication>(*args)
}
