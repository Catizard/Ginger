package com.github.catizard.ginger.reconcile

import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.reconcile.mapper.ReconcileRunMapper
import com.github.catizard.ginger.util.PageResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Service
class ReconcileRunService(
    val mapper: ReconcileRunMapper,
    val manager: ReconcileRunManager,
) {
    companion object {
        private val logger = KotlinLogging.logger { }
    }

    // Wrap functions of manager, to make other modules don't have to deal with it

    fun start(type: ReconcileRunType): ReconcileRun {
        return manager.start(type)
    }

    fun endProperly(reconcileRun: ReconcileRun) {
        manager.endProperly(reconcileRun)
    }

    fun endWithException(reconcileRun: ReconcileRun, ex: Exception) {
        manager.endWithException(reconcileRun, ex)
    }

    fun selectList(queryVo: QueryReconcileRunVo): List<ReconcileRun> {
        return mapper.selectList(queryVo)
    }

    fun pageList(queryVo: QueryReconcileRunVo): PageResponse<List<ReconcileRun>> {
        val runs = mapper.selectList(queryVo)
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, runs)
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun delete(id: Int) {
        return mapper.delete(id)
    }

    /**
     * Wrap other services' task into a reconcile run, normally other modules
     *  shouldn't call these functions' original ones, call this instead.
     * These wrap functions still throw the exception up if the wrapped one
     *  throws. This is by design, to make controller layer call this layer
     *  without having extra code
      */
    fun run(type: ReconcileRunType, execution: () -> Unit) {
        val run = manager.start(type)
        try {
            execution()
        } catch (ex: Exception) {
            manager.endWithException(run, ex)
            throw ex
        }
        manager.endProperly(run)
    }
}

@Service
class ReconcileRunManager(
    val mapper: ReconcileRunMapper,
) {
    /**
     * Start an execution that needs to be recorded
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun start(type: ReconcileRunType): ReconcileRun {
        val triggerBy = OperatorContext.get() ?: "SYSTEM"
        val insert = InsertReconcileRunVo(type = type, triggerBy = triggerBy)
        val run = ReconcileRun(insert)
        mapper.insert(run)
        return run
    }

    /**
     * End a reconcile run
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun endProperly(reconcileRun: ReconcileRun) {
        val update = UpdateReconcileRunVo(
            id = reconcileRun.id,
            startAt = reconcileRun.startAt,
            result = "O",
            message = ""
        )
        mapper.update(update)
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun endWithException(reconcileRun: ReconcileRun, ex: Exception) {
        val update = UpdateReconcileRunVo(
            id = reconcileRun.id,
            startAt = reconcileRun.startAt,
            result = "E",
            message = ex.message ?: ""
        )
        mapper.update(update)
    }
}