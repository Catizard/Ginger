package com.github.catizard.ginger.lr2ir

interface LR2IRScoreDataListener {
    fun listen(md5: String, scores: List<LR2IRScoreData>)
}