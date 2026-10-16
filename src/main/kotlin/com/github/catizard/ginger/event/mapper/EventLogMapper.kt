package com.github.catizard.ginger.event.mapper

import com.github.catizard.ginger.event.model.EventLog
import com.github.catizard.ginger.event.model.QueryEventLogVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface EventLogMapper {
    fun insert(insert: EventLog)

    fun selectList(@Param("query") query: QueryEventLogVo, @Param("page") page: PageRequest? = query.getPageRequest()): List<EventLog>

    fun selectCount(@Param("query") query: QueryEventLogVo): Int

    fun deleteAll()
}