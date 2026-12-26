package com.github.catizard.ginger.resource.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.resource.model.InsertResourcePendingVo
import com.github.catizard.ginger.resource.model.QueryResourcePendingVo
import com.github.catizard.ginger.resource.model.ResourcePendingStatus
import com.github.catizard.ginger.resource.model.ResourcePendingType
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
class ResourcePendingMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var resourcePendingMapper: ResourcePendingMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun insertAndSelect() {
            val insertVo = InsertResourcePendingVo(
                resourceID = null,
                type = ResourcePendingType.NEW,
                fileName = "TEST-FILENAME",
                fileSize = 1024L,
                resourceCategory = "TEST-CATEGORY",
                resourceType = "TEST-TYPE",
                directoryID = "TEST-DIRECTORY-ID",
                sha256 = "TEST-SHA256",
                md5 = "TEST-MD5",
                publicID = "testcert",
            )
            resourcePendingMapper.insert(insertVo.toEntity())

            assertEquals(1, resourcePendingMapper.selectCount(QueryResourcePendingVo()))
            val pendings = resourcePendingMapper.selectList(QueryResourcePendingVo())
            assertEquals(1, pendings.size)
            val pending = pendings.first()
            assertEquals(ResourcePendingStatus.AWAIT.name, pending.status)
            assertEquals(ResourcePendingType.NEW.name, pending.type)
            assertEquals("TEST-FILENAME", pending.fileName)
            assertEquals("TEST-CATEGORY", pending.resourceCategory)
            assertEquals("TEST-TYPE", pending.resourceType)
        }

        @Test
        fun createTime() {
            resourcePendingMapper.insert(
                InsertResourcePendingVo(
                    resourceID = null,
                    type = ResourcePendingType.NEW,
                    fileName = "TEST-FILENAME",
                    fileSize = 1024L,
                    resourceCategory = "TEST-CATEGORY",
                    resourceType = "TEST-TYPE",
                    directoryID = "TEST-DIRECTORY-ID",
                    sha256 = "TEST-SHA256",
                    md5 = "TEST-MD5",
                    publicID = "testcert",
                ).toEntity()
            )

            val totallyBefore = QueryResourcePendingVo(createTimeEnd = Instant.now().minus(1, ChronoUnit.DAYS))
            assertEquals(0, resourcePendingMapper.selectCount(totallyBefore))

            val between = QueryResourcePendingVo(
                createTimeStart = Instant.now().minus(1, ChronoUnit.DAYS),
                createTimeEnd = Instant.now().plus(1, ChronoUnit.DAYS)
            )
            assertEquals(1, resourcePendingMapper.selectCount(between))

            val totallyAfter = QueryResourcePendingVo(createTimeStart = Instant.now().plus(1, ChronoUnit.DAYS))
            assertEquals(0, resourcePendingMapper.selectCount(totallyAfter))
        }
    }
}
