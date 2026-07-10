package com.github.catizard.ginger.async

import org.springframework.stereotype.Service
import java.time.Duration

@Service
class AsyncTaskService(
    private val executor: AsyncTaskExecutor
) {
    fun <T> submitTransientTask(timeout: Duration = Duration.ofMinutes(5), block: suspend () -> T): Int {
        return executor.submitTransientTask(timeout, block).taskID
    }

    fun <T> queryAsyncTaskStatus(taskID: Int): TaskStatus {
        return executor.getTransientTaskStatus(taskID) ?: throw IllegalArgumentException("Task $taskID not found")
            // TODO: Query persistent task if needed
    }

    suspend fun <T> queryAsyncTaskResult(taskID: Int): T {
        return executor.awaitTransientTask(taskID) ?: throw IllegalArgumentException("Task $taskID not found")
            // TODO: Query persistent task if needed
    }
}