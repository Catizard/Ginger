package com.github.catizard.ginger.lr2ir

import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.serialization.XmlElement
import nl.adaptivity.xmlutil.serialization.XmlSerialName

data class LR2IRSongData(
    val md5: String,
    val id: String,
    val lastUpdate: String = "" // Currently unused because lr2ir service seems having no different behavior based on this parameter
) {
    fun toURLEncodeForm(): String {
        return "songmd5=${md5}&id=$id&lastupdate=$lastUpdate"
    }
}

data class LR2IRGhostData(
    val name: String,
    val seed: Int,
    val options: Int,
    val ghost: String
)

@Serializable
@XmlSerialName("ranking")
data class LR2IRRanking(
    @XmlElement val score: List<LR2IRScoreData>
)

@Serializable
@XmlSerialName("score")
data class LR2IRScoreData(
    @XmlElement val name: String,
    @XmlElement val id: String,
    @XmlElement val clear: Int,
    @XmlElement val notes: Int,
    @XmlElement val combo: Int,
    @XmlElement @XmlSerialName("pg") val pgreat: Int = 0,
    @XmlElement @XmlSerialName("gr") val great: Int = 0,
    val good: Int = 0,
    val bad: Int = 0,
    val poor: Int = 0,
    @XmlElement val minbp: Int,
)
