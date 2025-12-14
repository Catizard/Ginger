package com.github.catizard.ginger.lr2ir.service

import com.github.catizard.ginger.lr2ir.LR2IRGhostData
import com.github.catizard.ginger.lr2ir.LR2IRGhostDataListener
import com.github.catizard.ginger.lr2ir.LR2IRGhostDataVo
import com.github.catizard.ginger.lr2ir.mapper.LR2IRGhostDataMapper
import org.springframework.beans.factory.InitializingBean
import org.springframework.stereotype.Service

@Service
class LR2IRGhostDataService(val mapper: LR2IRGhostDataMapper): InitializingBean, LR2IRGhostDataListener {

    override fun afterPropertiesSet() {
        LR2IRService.registerGhostDataListener(this)
    }

    fun queryGhostData(md5: String, playerId: String): LR2IRGhostData? {
        return mapper.select(md5, playerId)
    }

    override fun listen(md5: String, playerId: String, ghostDataVo: LR2IRGhostDataVo) {
        mapper.select(md5 = md5, playerId)?.let {
            mapper.updateGhost(LR2IRGhostData(id = it.id, md5 = md5, playerId = playerId, ghostDataVo = ghostDataVo))
        } ?: mapper.insert(ghostData = LR2IRGhostData(md5 = md5, playerId = playerId, ghostDataVo = ghostDataVo))
    }
}