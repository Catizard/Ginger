package com.github.catizard.ginger.reconcile

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant

class ReconcileRun(
    val id: Int,
    val startAt: Instant,
    val endAt: Instant?,
    val result: String?,
    val message: String?,
    val elapsedTime: Long?,
    val type: String,
    val triggerBy: String
) {
    constructor(insert: InsertReconcileRunVo): this(
        id = 0,
        startAt = insert.startAt,
        endAt = insert.endAt,
        result = insert.result,
        message = insert.message,
        elapsedTime = insert.elpasedTime,
        type = insert.type,
        triggerBy = insert.triggerBy
    )
}

class InsertReconcileRunVo(
    val startAt: Instant = Instant.now(),
    val endAt: Instant? = null,
    val result: String? = null,
    val message: String? = null,
    val elpasedTime: Long? = null,
    val type: String,
    val triggerBy: String,
) {
    constructor(type: ReconcileRunType, triggerBy: String): this(type = type.name, triggerBy = triggerBy)
}

class UpdateReconcileRunVo(
    val id: Int,
    val endAt: Instant,
    val result: String,
    val message: String? = null,
    val elapsedTime: Long,
) {
    constructor(id: Int, startAt: Instant, endAt: Instant = Instant.now(), result: String, message: String): this(
        id = id,
        endAt = endAt,
        result = result,
        message = message,
        elapsedTime = endAt.toEpochMilli() - startAt.toEpochMilli()
    )
}

class QueryReconcileRunVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

enum class ReconcileRunType {
    AUDIT_MISMATCH_FILES,
    SYNC_TABLE_CONTENTS,
    CLEAN_HANGING_SONG_ID,
    SYNC_SONG_ID,
    SYNC_TABLE_COVERAGE,
    UPDATE_MISSING_SABUNS,
    DELETE_MISMATCH_FILES,
}