package com.github.catizard.ginger.reconcile.mapper

import com.github.catizard.ginger.reconcile.QueryReconcileRunVo
import com.github.catizard.ginger.reconcile.ReconcileRun
import com.github.catizard.ginger.reconcile.UpdateReconcileRunVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface ReconcileRunMapper {
    fun insert(entity: ReconcileRun)

    fun update(@Param("param") param: UpdateReconcileRunVo)

    fun selectList(@Param("query") query: QueryReconcileRunVo): List<ReconcileRun>

    fun delete(@Param("id") id: Int)
}