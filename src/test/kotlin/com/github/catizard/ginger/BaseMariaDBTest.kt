package com.github.catizard.ginger

import bms.table.DifficultyTableElement
import com.github.catizard.ginger.BaseMariaDBTest.TestDataPattern.Companion.DefaultTestDataPattern
import com.github.catizard.ginger.files.model.FileEntry
import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.table.mapper.TableDataMapper
import com.github.catizard.ginger.table.mapper.TableHeaderMapper
import com.github.catizard.ginger.table.model.TableData
import com.github.catizard.ginger.table.model.TableHeader
import com.github.catizard.ginger.tags.ColorTag
import com.github.catizard.ginger.tags.mapper.ColorTagMapper
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.queryForObject
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MariaDBContainer
import org.testcontainers.utility.DockerImageName
import kotlin.test.assertEquals

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
abstract class BaseMariaDBTest {

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var fileEntryMapper: FileEntryMapper

    @Autowired
    private lateinit var headerMapper: TableHeaderMapper

    @Autowired
    private lateinit var dataMapper: TableDataMapper

    @Autowired
    private lateinit var songDataMapper: SongDataMapper

    @Autowired
    private lateinit var tagMapper: ColorTagMapper

    companion object {
        val mariaDB = MariaDBContainer(DockerImageName.parse("mariadb:11"))
            .apply {
                withDatabaseName("ginger_test")
                withUsername("test")
                withPassword("test")
                withEnv("MARIADB_ROOT_PASSWORD", "test")
                withEnv("MARIADB_DATABASE", "ginger_test")
                withEnv("MARIADB_USER", "test")
                withEnv("MARIADB_PASSWORD", "test")
                // Use this you can perserve the data in the container, use it wisely :)
                // withReuse(true)
            }

        @JvmStatic
        @DynamicPropertySource
        fun dataSourceProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", mariaDB::getJdbcUrl)
            registry.add("spring.datasource.username", mariaDB::getUsername)
            registry.add("spring.datasource.password", mariaDB::getPassword)
        }

        @JvmStatic
        @BeforeAll
        fun startContainer() {
            if (mariaDB.isRunning) {
                return
            }

            mariaDB.start()

            val schemaSql = ClassPathResource("schema.sql").inputStream.bufferedReader().readText()
            mariaDB.createConnection("?allowMultiQueries").use { conn ->
                conn.createStatement().use { stmt -> stmt.execute(schemaSql) }
            }
        }
    }

    /**
     * Defines the field pattern for the test data.
     */
    data class TestDataPattern(
        val fileName: String,
        val shardMD5: String,
        val directoryID: String,
        val md5: String,
        val sha256: String,
        val title: String,
        val subTitle: String,
        val artist: String,
        val subArtist: String,
    ) {
        companion object {
            val DefaultTestDataPattern = createPrefixedTestDataPattern("TEST")

            fun createPrefixedTestDataPattern(prefix: String): TestDataPattern {
                return TestDataPattern(
                    fileName = "${prefix}-FILENAME",
                    shardMD5 = "${prefix}-SHARDMD5",
                    directoryID = "${prefix}-DIRECTORYID",
                    md5 = "${prefix}-MD5",
                    sha256 = "${prefix}-SHA256",
                    title = "${prefix}-TITLE",
                    subTitle = "${prefix}-SUBTITLE",
                    artist = "${prefix}-ARTIST",
                    subArtist = "${prefix}-SUBARTIST",
                )
            }
        }
    }

    @BeforeEach
    fun `verify database connection`() {
        val result = jdbcTemplate.queryForObject<Int>("SELECT 1")
        assertEquals(1, result)
    }

    /**
     * Register mock packages into database.
     *
     * @param fileCount how many packages you want to create, defaults to 1
     * @param songCount how many songs each package should have, defaults to 1
     */
    fun createMockPackages(
        fileCount: Int = 1,
        songCount: Int = 1,
        dataPattern: TestDataPattern = DefaultTestDataPattern
    ) {
        for (i in 0..< fileCount) {
            val fe = FileEntry(
                shardMD5 = "${dataPattern.shardMD5}-${i}",
                fileName = "${dataPattern.fileName}-${i}",
                fileSize = 10L,
                directoryID = "${dataPattern.directoryID}-${i}",
                fileManifest = emptyMap(),
            )
            fileEntryMapper.insert(fe)

            val songs: List<SongData> = (0..< songCount).map { j ->
                SongData(
                    md5 = "${dataPattern.md5}-${i}-${j}",
                    sha256 = "${dataPattern.sha256}-${i}-${j}",
                    title = "${dataPattern.title}-${i}-${j}",
                    subTitle = "${dataPattern.subTitle}-${i}-${j}",
                    artist = "${dataPattern.artist}-${i}-${j}",
                    subArtist = "${dataPattern.subArtist}-${i}-${j}",
                    entryID = fe.id
                )
            }
            songDataMapper.insertBatch(songs)
        }
    }

    /**
     * Create mock difficult tables into database.
     *
     * @param headerCount how many tables you want to create, defaults to 1
     * @param songCount how many songs each table should have, defaults to 1
     */
    fun createMockTable(
        headerCount: Int = 1,
        songCount: Int = 1,
        dataPattern: TestDataPattern = DefaultTestDataPattern,
        songIDs: List<Int>? = null,
    ) {
        if (songIDs != null) {
            assert(songIDs.size == songCount)
        }
        for (i in 0..<headerCount) {
            val th = TableHeader()
            headerMapper.insert(th)
            val data = (0..<songCount).map { j ->
                TableData(
                    th.id, DifficultyTableElement(
                        title = "${dataPattern.title}-${i}-${j}",
                        artist = "${dataPattern.artist}-${i}-${j}",
                        md5 = "${dataPattern.md5}-${i}-${j}",
                        sha256 = "${dataPattern.sha256}-${i}-${j}",
                    )
                ).also {
                    if (songIDs != null) {
                        it.songID = songIDs[j]
                    }
                }
            }
            dataMapper.insertBatch(data)
        }
    }

    /**
     * Create one tag into database and returns it
     */
    fun createOneMockTag(): ColorTag {
        val tag = ColorTag(
            tagName = "TEST-TAGNAME",
            tagColor = "#77FF77",
            tagTextColor = "#00AAFF",
            tagComment = "TEST-COMMENT",
        )

        tagMapper.insert(tag)

        return tag
    }

    /**
     * Create one difficult table header into database and returns it
      */
    fun createOneMockHeader(): TableHeader {
        val header = TableHeader(
            name = "TEST-NAME",
        )

        headerMapper.insert(header)

        return header
    }
}