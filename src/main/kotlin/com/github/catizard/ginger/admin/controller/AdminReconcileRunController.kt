package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.reconcile.QueryReconcileRunVo
import com.github.catizard.ginger.reconcile.ReconcileRun
import com.github.catizard.ginger.reconcile.ReconcileRunService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController()
@RequestMapping("/api/v1/admin/reconcile")
class AdminReconcileRunController(
    private val service: ReconcileRunService
) {
    @MustBePaged
    @PostMapping("/selectList")
    fun selectList(queryVo: QueryReconcileRunVo): ResponseEntity<PageResponse<List<ReconcileRun>>> {
        return ResponseEntity.ok(service.pageList(queryVo))
    }
}