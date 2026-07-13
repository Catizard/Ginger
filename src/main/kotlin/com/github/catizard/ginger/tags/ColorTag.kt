package com.github.catizard.ginger.tags

import org.bouncycastle.crypto.modes.gcm.Tables1kGCMExponentiator

class ColorTag(
    val id: Int = 0,
    val tagName: String,
    val tagColor: String,
    val tagTextColor: String,
    val tagComment: String,
) {
    constructor(insertParam: InsertColorTagVo): this(
        tagName = insertParam.tagName,
        tagColor = insertParam.tagColor,
        tagTextColor = insertParam.tagTextColor,
        tagComment = insertParam.tagComment
    )
}

class UpdateColorTagVo(
    val id: Int,
    val tagName: String,
    val tagColor: String,
    val tagTextColor: String,
    val tagComment: String
)

class InsertColorTagVo(
    val tagName: String,
    val tagColor: String,
    val tagTextColor: String,
    val tagComment: String
)

class QueryColorTagVo()

class BindTagToTableVo(
    val headerID: Int,
    val tagID: Int
)