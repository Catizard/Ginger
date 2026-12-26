package com.github.catizard.ginger.resource.service

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.resource.model.QueryResourceFileVo
import com.github.catizard.ginger.resource.model.QueryResourcePendingVo
import com.github.catizard.ginger.resource.model.RegisterResourceConfirmVo
import com.github.catizard.ginger.resource.model.RegisterResourceVo
import com.github.catizard.ginger.resource.model.ResourcePendingStatus
import com.github.catizard.ginger.resource.model.ResourcePendingType
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ResourcePendingServiceTest : BaseMariaDBTest() {
    @Autowired
    private lateinit var resourcePendingService: ResourcePendingService

    @Autowired
    private lateinit var resourceFileService: ResourceFileService

    @Nested
    @Transactional
    inner class WorkflowTest {
        @Test
        fun `insert a new resource upload request`() {
            simpleInitialize()

            val pendings = resourcePendingService.selectList(QueryResourcePendingVo())
            assertEquals(1, pendings.size)
            val pending = pendings[0]
            assertEquals(ResourcePendingStatus.AWAIT, ResourcePendingStatus.valueOf(pending.status))
            assertEquals(ResourcePendingType.NEW, ResourcePendingType.valueOf(pending.type))
            assertNull(pending.resourceID)
            assertEquals("test-fileName", pending.fileName)
            assertEquals("test-category", pending.resourceCategory)
            assertEquals("test-type", pending.resourceType)
        }

        @Test
        fun `confirm a new resource upload request`() {
            val dto = simpleInitialize()

            resourcePendingService.confirm(RegisterResourceConfirmVo(dto.id, dto.cert))

            val pendings = resourcePendingService.selectList(QueryResourcePendingVo())
            assertEquals(1, pendings.size)
            assertEquals(ResourcePendingStatus.DONE, ResourcePendingStatus.valueOf(pendings[0].status))

            val resources = resourceFileService.selectList(QueryResourceFileVo())
            assertEquals(1, resources.size)
            val resource = resources[0]
            assertEquals("test-fileName", resource.fileName)
            assertEquals(10L, resource.fileSize)
            assertEquals("test-category", resource.resourceCategory)
            assertEquals("test-type", resource.resourceType)
            assertEquals("test-directoryID", resource.directoryID)
            assertEquals("test-sha256", resource.sha256)
            assertEquals("test-md5", resource.md5)
        }

        @Test
        fun `confirm an update resource upload request`() {
            val first = simpleInitialize()
            resourcePendingService.confirm(RegisterResourceConfirmVo(first.id, first.cert))
            val resource = resourceFileService.selectList(QueryResourceFileVo()).first()

            val updateVo = simpleRegisterVo().let {
                RegisterResourceVo(
                    id = resource.id,
                    sha256 = "updated-sha256",
                    md5 = "updated-md5",
                    fileName = "updated-fileName",
                    fileSize = 20L,
                    resourceCategory = it.resourceCategory,
                    resourceType = it.resourceType,
                    directoryID = "updated-directoryID",
                )
            }
            val initializeDto = resourcePendingService.initialize(updateVo)
            val pending = resourcePendingService.selectList(
                QueryResourcePendingVo(type = ResourcePendingType.UPDATE.name)
            ).first()
            assertEquals(resource.id, pending.resourceID)

            resourcePendingService.confirm(
                RegisterResourceConfirmVo(initializeDto.id, initializeDto.cert)
            )

            val resources = resourceFileService.selectList(QueryResourceFileVo())
            assertEquals(1, resources.size)
            val updated = resources[0]
            assertEquals("updated-fileName", updated.fileName)
            assertEquals(20L, updated.fileSize)
            assertEquals("updated-sha256", updated.sha256)
            assertEquals("updated-md5", updated.md5)
            assertEquals("updated-directoryID", updated.directoryID)
        }

        @Test
        fun `cancel after inserting`() {
            val dto = simpleInitialize()

            resourcePendingService.cancel(dto.id)

            val pendings = resourcePendingService.selectList(QueryResourcePendingVo())
            assertEquals(1, pendings.size)
            assertEquals(ResourcePendingStatus.CANCEL, ResourcePendingStatus.valueOf(pendings[0].status))
        }

        @Test
        fun `initialize duplicate should fail`() {
            simpleInitialize()
            assertThrows<Exception> {
                simpleInitialize()
            }
        }

        @Test
        fun `confirm cancelled request should fail`() {
            val dto = simpleInitialize()
            resourcePendingService.cancel(dto.id)
            assertThrows<IllegalArgumentException> {
                resourcePendingService.confirm(RegisterResourceConfirmVo(dto.id, dto.cert))
            }
            assertEquals(0, resourceFileService.selectList(QueryResourceFileVo()).size)
        }

        @Test
        fun `confirm with wrong cert should fail`() {
            val dto = simpleInitialize()
            assertThrows<IllegalArgumentException> {
                resourcePendingService.confirm(RegisterResourceConfirmVo(dto.id, "wrongcert"))
            }
            assertEquals(0, resourceFileService.selectList(QueryResourceFileVo()).size)
        }
    }

    private fun simpleInitialize() = resourcePendingService.initialize(simpleRegisterVo())

    private fun simpleRegisterVo(): RegisterResourceVo {
        return RegisterResourceVo(
            id = null,
            sha256 = "test-sha256",
            md5 = "test-md5",
            fileName = "test-fileName",
            fileSize = 10L,
            resourceCategory = "test-category",
            resourceType = "test-type",
            directoryID = "test-directoryID",
        )
    }
}
