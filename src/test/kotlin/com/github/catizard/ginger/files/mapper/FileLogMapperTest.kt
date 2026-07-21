package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.files.model.FileLog
import com.github.catizard.ginger.files.model.QueryFileLogVo
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class FileLogMapperTest: BaseMariaDBTest() {
    @Autowired
    lateinit var fileLogMapper: FileLogMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun insert() {
            fileLogMapper.insert(FileLog(type = "DELETE", fileSize = 10, fileName = "TEST"))
            assertEquals(1, fileLogMapper.selectCount(QueryFileLogVo()))
            val logs = fileLogMapper.selectList(QueryFileLogVo())
            assertEquals(1, logs.size)
            assertEquals("DELETE", logs[0].type)
            assertEquals(10, logs[0].fileSize)
            assertEquals("TEST", logs[0].fileName)
            assertNotNull(logs[0].createTime)
        }

        @Test
        fun insertBatch() {
            fileLogMapper.insertBatch(listOf(
                FileLog(type = "UPLOAD", fileSize = 10, fileName = "TEST"),
                FileLog(type = "DELETE", fileSize = 10, fileName = "TEST")
            ))

            assertEquals(2, fileLogMapper.selectCount(QueryFileLogVo()))
            assertEquals(2, fileLogMapper.selectList(QueryFileLogVo()).size)
        }
    }
}