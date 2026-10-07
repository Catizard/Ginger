package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.files.model.*
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class FilePendingServiceTest: BaseMariaDBTest() {
    @Autowired
    private lateinit var filePendingService: FilePendingService

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var fileEntryMapper: FileEntryMapper

    @Autowired
    private lateinit var songDataMapper: SongDataMapper

    @Nested
    @Transactional
    inner class WorkflowTest {
        @Test
        fun `insert a fully new upload request`() {
            simpleInitialize()

            val pendings = filePendingService.selectList(QueryFilePendingVo())
            assertEquals(1, pendings.size)
            val pending = pendings[0]
            assertEquals(FilePendingStatus.AWAIT, FilePendingStatus.valueOf(pending.status))
            assertEquals(FilePendingType.FULLY_NEW, FilePendingType.valueOf(pending.type))
            assertNull(pending.entryID)
            assertEquals("test-shardMD5", pending.shardMD5)
            assertEquals("test-fileName", pending.fileName)
            assertEquals(1, pending.fileManifest[".ogg"])
            assertEquals(1, pending.fileManifest[".bms"])
            val diffSongs: List<DiffSongVo> = objectMapper.readValue<List<DiffSongVo>>(pending.diffSong)
            assertEquals(1, diffSongs.size)
            val diffSong = diffSongs[0]
            assertEquals(DiffSongType.INSERT, diffSong.type)
            assertEquals("test-md5", diffSong.songData.md5)
            assertEquals("test-sha256", diffSong.songData.sha256)
            assertEquals("test-title", diffSong.songData.title)
        }

        @Test
        fun `confirm a fully new upload request`() {
            val initializeDto = simpleInitialize()

            filePendingService.confirm(
                RegisterConfirmVo(
                    initializeDto.id,
                    initializeDto.cert,
                    "test-directoryID",
                    10L
                )
            )

            val pendings = filePendingService.selectList(QueryFilePendingVo())
            assertEquals(1, pendings.size)
            assertEquals(FilePendingStatus.DONE, FilePendingStatus.valueOf(pendings[0].status))

            val fileEntries = fileEntryMapper.selectList(QueryFileEntryVo())
            val songs = songDataMapper.selectList(QuerySongDataVo())

            assertEquals(1, fileEntries.size)
            val fileEntry = fileEntries[0]
            assertEquals("test-shardMD5", fileEntry.shardMD5)
            assertEquals("test-fileName", fileEntry.fileName)
            assertEquals(10L, fileEntry.fileSize)
            assertEquals("test-directoryID", fileEntry.directoryID)
            assertEquals(1, fileEntry.fileManifest[".ogg"])
            assertEquals(1, fileEntry.fileManifest[".bms"])

            assertEquals(1, songs.size)
            val song = songs[0]
            assertEquals("test-md5", song.md5)
            assertEquals("test-sha256", song.sha256)
            assertEquals("test-title", song.title)
            assertEquals(fileEntry.id, song.entryID)
        }

        @Test
        fun `cancel after inserting`() {
            val initializeDto = simpleInitialize()

            filePendingService.cancel(initializeDto.id)
            val pendings = filePendingService.selectList(QueryFilePendingVo())
            assertEquals(1, pendings.size)
            assertEquals(FilePendingStatus.CANCEL, FilePendingStatus.valueOf(pendings[0].status))
        }

        @Test
        fun `request a superset and confirm it`() {
            val registerPackageVo = simpleRegisterPackage()
            val initializeDto = filePendingService.initialize(registerPackageVo)
            filePendingService.confirm(RegisterConfirmVo(initializeDto.id, initializeDto.cert, "test-directoryID", 20L))
            val mixRegisterVo = RegisterPackageVo(
                shardMD5 = "mixed-shardMD5",
                fileName = "mixed-fileName",
                fileSize = 20L,
                directoryID = "mixed-directoryID",
                models = listOf(
                    RegisterModelVo(
                        md5 = "test-md5",
                        sha256 = "test-sha256",
                        title = "mixed-title",
                    ),
                    RegisterModelVo(
                        md5 = "test-md5-2",
                        sha256 = "test-sha256-2",
                        title = "test-title-2"
                    )
                ),
                fileManifest = mapOf(
                    Pair(".ogg", 2),
                    Pair(".bms", 2)
                )
            )
            val secondInitializeDto = filePendingService.initialize(mixRegisterVo)
            filePendingService.confirm(RegisterConfirmVo(secondInitializeDto.id, secondInitializeDto.cert, "mixed-directoryID", 20L))

            val pendings = filePendingService.selectList(QueryFilePendingVo())
            assertEquals(2, pendings.size)
            assertTrue { pendings.all { FilePendingStatus.valueOf(it.status) == FilePendingStatus.DONE } }

            val files = fileEntryMapper.selectList(QueryFileEntryVo())
            assertEquals(1, files.size)

            val fileEntry = files[0]
            assertEquals("mixed-shardMD5", fileEntry.shardMD5)
            assertEquals("mixed-fileName", fileEntry.fileName)
            assertEquals(20L, fileEntry.fileSize)
            assertEquals("mixed-directoryID", fileEntry.directoryID)
            assertEquals(2, fileEntry.fileManifest[".ogg"])
            assertEquals(2, fileEntry.fileManifest[".bms"])

            val songs = songDataMapper.selectList(QuerySongDataVo())
            assertEquals(2, songs.size)
            val oldSong = songs.filter { it.md5 == "test-md5" }[0]
            assertEquals("test-md5", oldSong.md5)
            assertEquals("test-sha256", oldSong.sha256)
            assertEquals("mixed-title", oldSong.title)
            val newSong = songs.filter { it.md5 == "test-md5-2" }[0]
            assertEquals("test-md5-2", newSong.md5)
            assertEquals("test-sha256-2", newSong.sha256)
            assertEquals("test-title-2", newSong.title)
            assertTrue { songs.all { it.entryID == fileEntry.id } }
        }

        @Test
        fun `initialize duplicate should fail`() {
            val vo = simpleRegisterPackage()
            filePendingService.initialize(vo)
            assertThrows<Exception> {
                filePendingService.initialize(vo)
            }
        }

        @Test
        fun `confirm cancelled request should fail`() {
            val initializeDto = simpleInitialize()
            filePendingService.cancel(initializeDto.id)
            assertThrows<IllegalArgumentException> {
                filePendingService.confirm(RegisterConfirmVo(initializeDto.id, initializeDto.cert, "Anything", 10L))
            }

            val pendings = filePendingService.selectList(QueryFilePendingVo())
            assertEquals(1, pendings.size)
            val pending = pendings.first()
            assertEquals(FilePendingStatus.CANCEL, FilePendingStatus.valueOf(pending.status))
            assertEquals(0, fileEntryMapper.selectCount(QueryFileEntryVo()))
        }

        @Test
        fun `cancel done request should not change status`() {
            val initializeDto = simpleInitialize()
            filePendingService.confirm(RegisterConfirmVo(initializeDto.id, initializeDto.cert, "test-directory", 10L))
            filePendingService.cancel(initializeDto.id)

            val pendings = filePendingService.selectList(QueryFilePendingVo())
            assertEquals(1, pendings.size)
            val pending = pendings.first()
            assertEquals(FilePendingStatus.DONE, FilePendingStatus.valueOf(pending.status))
            assertEquals(1, fileEntryMapper.selectCount(QueryFileEntryVo()))
        }
    }

    @Nested
    @Transactional
    inner class QueryParametersTest {
        @Test
        fun `in some status`() {
            simpleInitialize()

            // No restriction
            assertEquals(1, filePendingService.selectCount(QueryFilePendingVo()))
            assertEquals(1, filePendingService.selectList(QueryFilePendingVo()).size)

            // AWAIT
            assertEquals(1, filePendingService.selectCount(QueryFilePendingVo(status = FilePendingStatus.AWAIT.name)))
            assertEquals(1, filePendingService.selectList(QueryFilePendingVo(status = FilePendingStatus.AWAIT.name)).size)

            // Should be none
            assertEquals(0, filePendingService.selectCount(QueryFilePendingVo(status = FilePendingStatus.CANCEL.name)))
            assertEquals(0, filePendingService.selectList(QueryFilePendingVo(status = FilePendingStatus.CANCEL.name)).size)
        }
    }

    fun simpleInitialize(): RegisterInitializeDto {
        return filePendingService.initialize(simpleRegisterPackage())
    }

    fun simpleRegisterPackage(): RegisterPackageVo {
        return RegisterPackageVo(
            shardMD5 = "test-shardMD5",
            fileName = "test-fileName",
            fileSize = 10L,
            directoryID = "test-directoryID",
            models = listOf(
                RegisterModelVo(
                    md5 = "test-md5",
                    sha256 = "test-sha256",
                    title = "test-title"
                )
            ),
            fileManifest = mapOf(
                Pair(".ogg", 1),
                Pair(".bms", 1)
            )
        )
    }
}