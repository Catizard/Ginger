package com.github.catizard.ginger.async

import jakarta.annotation.PreDestroy
import kotlinx.coroutines.*
import kotlinx.coroutines.time.withTimeout
import org.springframework.stereotype.Component
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.CoroutineContext

@Component
class AsyncTaskExecutor : CoroutineScope {

    private val job = SupervisorJob()
    override val coroutineContext: CoroutineContext = Dispatchers.IO + job + CoroutineName("AsyncTaskExecutor")

    private val transientTaskIDGenerator = AtomicInteger()
    private val transientHandles = ConcurrentHashMap<Int, CompletableDeferred<Any?>>()

    /**
     * Submit a trasient async task that returns a result of type T. The result will be kept in memory temporarily. To
     *  query the task's status, result, use the handle returned by this function
     *
     * @param timeout how long would the result be kept in memory, which defaults to 5 minutes
     */
    fun <T> submitTransientTask(
        timeout: Duration = Duration.ofMinutes(5),
        block: suspend () -> T,
    ): TransientTaskHandle {
        val taskID = transientTaskIDGenerator.incrementAndGet()
        val deferred = CompletableDeferred<T>()
        transientHandles[taskID] = deferred as CompletableDeferred<Any?>

        launch {
            try {
                val result = block()
                deferred.complete(result)
            } catch (e: Exception) {
                deferred.completeExceptionally(e)
            } finally {
                delay(timeout.toMillis())
                transientHandles.remove(taskID)
            }
        }

        return TransientTaskHandle(taskID)
    }

    /**
     * Submit a transient task that has no return value
     */
    suspend fun <T> submitUnitTransientTask(
        timeout: Duration = Duration.ofMinutes(5),
        block: suspend () -> Unit
    ): TransientTaskHandle {
        return submitTransientTask(timeout) {
            block()
        }
    }

    /**
     * Hangs up current thread and wait on a transient task
     *
     * @param taskID transient task's id
     * @param timeout maximum waiting time
     * @return task execution result or empty if task is not existed or timeout
     */
    suspend fun <T> awaitTransientTask(taskID: Int, timeout: Duration = Duration.ofMinutes(5)): T? {
        val deferred: CompletableDeferred<T> = transientHandles[taskID] as? CompletableDeferred<T> ?: return null
        return try {
            withTimeout(timeout) {
                deferred.await()
            }
        } catch (ex: TimeoutCancellationException) {
            null
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * Query a transient task is whether completed or not without hanging up
     */
    fun isTransientComplete(taskId: Int): Boolean {
        val deferred = transientHandles[taskId] ?: return false
        return deferred.isCompleted
    }

    /**
     * Query a transient task's result without hanging up
     *
     * @return Task's result if it's completed, null if not or task not exists
     */
    fun <T> getTransientResultIfPresent(taskId: Int): T? {
        val deferred = transientHandles[taskId] as? CompletableDeferred<T> ?: return null
        return if (deferred.isCompleted) {
            try {
                deferred.getCompleted()
            } catch (e: Exception) {
                null
            }
        } else null
    }

    /**
     * Query a transient task's status without hanging up
     */
    fun getTransientTaskStatus(taskId: Int): TaskStatus? {
        val deferred = transientHandles[taskId] ?: return null
        return when {
            deferred.isCompleted -> TaskStatus.SUCCESS
            deferred.isCancelled -> TaskStatus.FAILED
            else -> TaskStatus.RUNNING
        }
    }

    @PreDestroy
    fun shutdown() {
        job.cancel()
    }
}

data class TransientTaskHandle(val taskID: Int)