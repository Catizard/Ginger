package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.resource.model.ResourceFile
import com.github.catizard.ginger.resource.model.QueryResourceFileVo
import com.github.catizard.ginger.resource.mapper.ResourceFileMapper
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ResourceFileMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var resourceFileMapper: ResourceFileMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun insertAndSelect() {
            val resourceFile = ResourceFile(
                fileName = "TEST-FILENAME",
                fileSize = 1024L,
                resourceCategory = "TEST-RESOURCE-CATEGORY",
                resourceType = "TEST-RESOURCE-TYPE",
                directoryID = "TEST-DIRECTORY-ID",
                sha256 = "TEST-SHA256",
                md5 = "TEST-MD5",
            )
            resourceFileMapper.insert(resourceFile)
            assertEquals(1, resourceFileMapper.selectCount(QueryResourceFileVo()))
            val resources = resourceFileMapper.selectList(QueryResourceFileVo())
            assertEquals(1, resources.size)
            val saved = resources.first()
            assertEquals("TEST-FILENAME", saved.fileName)
            assertEquals(1024L, saved.fileSize)
            assertEquals("TEST-RESOURCE-CATEGORY", saved.resourceCategory)
            assertEquals("TEST-RESOURCE-TYPE", saved.resourceType)
            assertEquals("TEST-DIRECTORY-ID", saved.directoryID)
            assertEquals("TEST-SHA256", saved.sha256)
            assertEquals("TEST-MD5", saved.md5)
            assertNotNull(saved.createTime)
        }
    }
}
