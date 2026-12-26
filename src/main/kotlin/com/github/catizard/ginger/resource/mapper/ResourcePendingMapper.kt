package com.github.catizard.ginger.resource.mapper

import com.github.catizard.ginger.resource.model.QueryResourcePendingVo
import com.github.catizard.ginger.resource.model.ResourcePending
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface ResourcePendingMapper {
    fun insert(entity: ResourcePending)

    fun selectCount(@Param("query") queryVo: QueryResourcePendingVo): Int

    fun selectList(
        @Param("query") queryVo: QueryResourcePendingVo,
        @Param("page") page: PageRequest? = queryVo.getPageRequest()
    ): List<ResourcePending>

    fun findByID(id: Int): ResourcePending?

    fun markDone(id: Int)

    fun markCancel(id: Int)

    fun lockRow(id: Int)

    fun deleteAllAwaitPendings()
}
