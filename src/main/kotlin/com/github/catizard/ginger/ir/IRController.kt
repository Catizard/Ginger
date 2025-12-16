package com.github.catizard.ginger.ir

import com.github.catizard.ginger.score.IRBestScore
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/ir")
class IRController(val service: IRService) {
    @PostMapping("/login")
    fun login(@RequestBody credit: IRLoginVo): IRPlayerData {
        // TODO: We don't have a user system yet
        return IRPlayerData(id = credit.id, name = credit.id)
    }

    @PostMapping("/submit")
    fun submit(@RequestBody result: IRPlayRecord): String {
        service.importIRScore(result)
        // TODO: Replace this with better return type
        return "SUCCESS"
    }

    @PostMapping("/getChartScoreData")
    fun getChartScoreData(@RequestBody param: IRChartScoreQueryVo): List<IRScoreData> {
        return service.queryChartScore(param).map { IRScoreData(it) }
    }

    @PostMapping("/getCourseScoreData")
    fun getCourseScoreData(@RequestBody query: IRCourseScoreQueryVo): List<IRBestScore> {
        TODO()
    }

    @GetMapping("/getRivals")
    fun getRivals(): String = "[]"

    @GetMapping("/getTableData")
    fun getTableData(): String = "[]"
}