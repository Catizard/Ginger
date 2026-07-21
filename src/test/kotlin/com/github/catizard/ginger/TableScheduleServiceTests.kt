package com.github.catizard.ginger

import com.github.catizard.ginger.schedule.service.TableScheduleService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class TableScheduleServiceTests {
    @Autowired
    private lateinit var service: TableScheduleService

    @Test
    fun contextLoads() {
    }

    @Test
    fun smoke() {
        service.syncTableData()
    }
}
