package com.github.catizard.ginger.lr2ir

interface LR2IRScoreDataListener {
    fun listen(md5: String, scores: List<LR2IRScoreData>)
}

interface LR2IRGhostDataListener {
    fun listen(md5: String, playerId: String, ghostDataVo: LR2IRGhostDataVo)
}