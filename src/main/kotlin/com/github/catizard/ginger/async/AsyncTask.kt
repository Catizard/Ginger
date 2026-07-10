package com.github.catizard.ginger.async

import java.time.LocalDateTime

enum class TaskStatus {
    PENDING, RUNNING, SUCCESS, FAILED
}

class AsyncTask(
    val id: Int = 0,
    val status: TaskStatus = TaskStatus.PENDING,
    val errorMessage: String? = null,
    val resultJSON: String? = null,
    val createTime: LocalDateTime = LocalDateTime.now(),
    val updateTime: LocalDateTime = LocalDateTime.now()
)

class QueryAsyncTaskDto<T>(
    val id: Int,
    val status: TaskStatus?,
    val payload: T?
)
