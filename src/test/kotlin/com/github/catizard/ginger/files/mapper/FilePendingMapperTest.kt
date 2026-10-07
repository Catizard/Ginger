package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.files.model.FilePending
import com.github.catizard.ginger.files.model.QueryFilePendingVo
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.test.assertEquals

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class FilePendingMapperTest: BaseMariaDBTest() {
    @Autowired
    lateinit var filePendingMapper: FilePendingMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun insert() {
            // This is actually a wrong usage that only fits in simple test like this
            filePendingMapper.insert(FilePending())
            filePendingMapper.insert(FilePending())
            assertEquals(2, filePendingMapper.selectCount(QueryFilePendingVo()))
            assertEquals(2, filePendingMapper.selectList(QueryFilePendingVo()).size)
        }

        @Test
        fun createTime() {
            filePendingMapper.insert(FilePending())

            val totallyBefore = QueryFilePendingVo(createTimeEnd = Instant.now().minus(1, ChronoUnit.DAYS))
            assertEquals(0, filePendingMapper.selectCount(totallyBefore))

            val between = QueryFilePendingVo(
                createTimeStart = Instant.now().minus(1, ChronoUnit.DAYS),
                createTimeEnd = Instant.now().plus(1, ChronoUnit.DAYS)
            )
            assertEquals(1, filePendingMapper.selectCount(between))

            val totallyAfter = QueryFilePendingVo(createTimeStart = Instant.now().plus(1, ChronoUnit.DAYS))
            assertEquals(0, filePendingMapper.selectCount(totallyAfter))
        }
    }
}