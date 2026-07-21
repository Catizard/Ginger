package com.github.catizard.ginger.schedule.model

import java.time.Instant

const val ErrorState: String = "E";
const val OKState: String = "O"

class ScheduleLog(
    val id: Int = 0,
    type: ScheduleTaskType = ScheduleTaskType.ERROR,
    val affectID: Int = 0,
    val createTime: Instant = Instant.now(),
    var updateTime: Instant? = null,
) {
    var type: String = type.name
    val taskType: ScheduleTaskType
        get() = ScheduleTaskType.entries.find { it.name == type }!!

    var state: String = ErrorState
    var message: String = ""
    var exception: String = ""

    fun recordException(ex: Exception) {
        this.state = ErrorState
        this.message = ex.message ?: ""
        this.exception = ex.stackTraceToString()
        this.updateTime = Instant.now()
    }

    fun markSuccess() {
        this.state = OKState
        this.updateTime = Instant.now()
    }

    companion object {
        fun createSyncTableContentsLog(headerID: Int): ScheduleLog {
            return ScheduleLog(affectID = headerID, type = ScheduleTaskType.SYNC_TABLE_CONTENTS)
        }

        fun createSyncTableCoverageLog(): ScheduleLog {
            return ScheduleLog(type = ScheduleTaskType.SYNC_TABLE_COVERAGE)
        }

        fun createRecordMissingSabunsLog(): ScheduleLog {
            return ScheduleLog(type = ScheduleTaskType.RECORD_MISSING_SABUNS)
        }

        fun createSyncSongIDLog(): ScheduleLog {
            return ScheduleLog(type = ScheduleTaskType.SYNC_SONG_ID)
        }

        fun createCleanSongIDLog(): ScheduleLog {
            return ScheduleLog(type = ScheduleTaskType.CLEAN_SONG_ID)
        }
    }
}

enum class ScheduleTaskType {
    ERROR,
    SYNC_TABLE_CONTENTS,
    SYNC_TABLE_COVERAGE,
    RECORD_MISSING_SABUNS,
    SYNC_SONG_ID,
    CLEAN_SONG_ID
}

