package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.files.model.ClientResource
import com.github.catizard.ginger.files.model.QueryClientResourceVo
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ClientResourceMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var clientResourceMapper: ClientResourceMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun insertAndSelect() {
            val resource = ClientResource(
                fileName = "TEST-FILENAME",
                fileSize = 1024L,
                clientType = "TEST-CLIENT-TYPE",
                directoryID = "TEST-DIRECTORY-ID",
                sha256 = "TEST-SHA256",
                md5 = "TEST-MD5",
            )
            clientResourceMapper.insert(resource)
            assertEquals(1, clientResourceMapper.selectCount(QueryClientResourceVo()))
            val resources = clientResourceMapper.selectList(QueryClientResourceVo())
            assertEquals(1, resources.size)
            val saved = resources.first()
            assertEquals("TEST-FILENAME", saved.fileName)
            assertEquals(1024L, saved.fileSize)
            assertEquals("TEST-CLIENT-TYPE", saved.clientType)
            assertEquals("TEST-DIRECTORY-ID", saved.directoryID)
            assertEquals("TEST-SHA256", saved.sha256)
            assertEquals("TEST-MD5", saved.md5)
            assertNotNull(saved.createTime)
        }
    }
}
