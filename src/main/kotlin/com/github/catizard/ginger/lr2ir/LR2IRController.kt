package com.github.catizard.ginger.lr2ir

import com.github.catizard.ginger.lr2ir.service.LR2IRService
import com.github.catizard.ginger.score.IRBestScore
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/lr2ir")
class LR2IRController(private val service: LR2IRService) {
    @GetMapping("/getScoreData/{md5}")
    fun queryScoreData(@PathVariable md5: String): List<IRBestScore> {
        return service.getScoreData(md5)
    }

    @GetMapping("/getGhostData/{md5}/{playerId}")
    fun queryGhostData(@PathVariable md5: String, @PathVariable playerId: String): LR2IRGhostData {
        return service.getGhostData(md5, playerId)
    }
}
