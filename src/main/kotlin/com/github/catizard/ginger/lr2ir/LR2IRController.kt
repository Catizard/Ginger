package com.github.catizard.ginger.lr2ir

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/lr2ir")
class LR2IRController(private val service: LR2IRService) {
    @GetMapping("/getScoreData/{md5}")
    fun queryScoreData(@PathVariable md5: String): List<LR2IRScoreData> {
        return service.getScoreData(md5)
    }
}
