package com.github.catizard.ginger.event.service

import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.event.mapper.EventLogMapper
import com.github.catizard.ginger.event.model.EventLog
import com.github.catizard.ginger.event.model.EventType
import com.github.catizard.ginger.event.model.InsertEventLogVo
import com.github.catizard.ginger.event.model.InsertManualEventLogVo
import com.github.catizard.ginger.event.model.ManualEventLogVo
import com.github.catizard.ginger.event.model.PackageDeleteEvent
import com.github.catizard.ginger.event.model.PackageUploadEvent
import com.github.catizard.ginger.event.model.QueryEventLogVo
import com.github.catizard.ginger.util.PageResponse
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import tools.jackson.databind.ObjectMapper

@Service
class EventLogService(
    val objectMapper: ObjectMapper,
    val mapper: EventLogMapper
) {
    fun<T> insert(insertEventLogVo: InsertEventLogVo<T>) {
        val entity = insertEventLogVo.toEntity(objectMapper)
        mapper.insert(entity)
    }

    fun manualNote(insertVo: InsertManualEventLogVo) {
        val entity = ManualEventLogVo(insertVo.message, OperatorContext.safeGet()).toEntity()
        mapper.insert(entity)
    }

    fun selectList(queryVo: QueryEventLogVo): List<EventLog> {
        return mapper.selectList(queryVo)
    }

    fun pageList(queryVo: QueryEventLogVo): PageResponse<List<EventLog>> {
        val count = mapper.selectCount(queryVo)
        val eventLogs = mapper.selectList(queryVo)
        return PageResponse(queryVo, count, eventLogs)
    }

    fun deleteAll() {
        mapper.deleteAll()
    }
}

@Component
class EventLogListener(
    val service: EventLogService,
) {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onPackageUpload(event: PackageUploadEvent) {
        service.insert(InsertEventLogVo(
            eventType = EventType.UPLOAD_PACKAGE,
            payload = event,
            createUser = event.actor,
        ))
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onPackageDelete(event: PackageDeleteEvent) {
        service.insert(InsertEventLogVo(
            eventType = EventType.DELETE_PACKAGE,
            payload = event,
            createUser = event.actor,
        ))
    }
}
