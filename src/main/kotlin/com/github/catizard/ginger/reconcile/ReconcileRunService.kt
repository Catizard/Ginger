package com.github.catizard.ginger.reconcile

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
        TODO()
    }

    /**
     * End a reconcile run
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun end(reconcileRun: ReconcileRun) {
        TODO()
    }
}