package com.github.catizard.ginger.reconcile

import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.reconcile.mapper.ReconcileRunMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Service
class ReconcileRunService(
    val mapper: ReconcileRunMapper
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

    fun selectList(queryVo: QueryReconcileRunVo): List<ReconcileRun> {
        return mapper.selectList(queryVo)
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun delete(id: Int) {
        return mapper.delete(id)
    }
}