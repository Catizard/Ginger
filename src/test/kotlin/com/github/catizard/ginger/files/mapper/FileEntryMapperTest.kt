package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.BaseMariaDBTest.TestDataPattern.Companion.DefaultTestDataPattern
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.table.mapper.TableDataMapper
import com.github.catizard.ginger.table.mapper.TableHeaderMapper
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class FileEntryMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var fileEntryMapper: FileEntryMapper

    @Autowired
    lateinit var songDataMapper: SongDataMapper

    @Autowired
    lateinit var headerMapper: TableHeaderMapper

    @Autowired
    lateinit var dataMapper: TableDataMapper

    @Test
    fun smokeTest() {
        // create 2 files with 3 songs
        createMockPackages(2, 3)
        assertEquals(2, fileEntryMapper.selectCount(QueryFileEntryVo()))
        val fileEntries = fileEntryMapper.selectList(QueryFileEntryVo())
        assertEquals(2, fileEntries.size)
        assertEquals(6, songDataMapper.selectCount(QuerySongDataVo()))
        assertEquals(6, songDataMapper.selectList(QuerySongDataVo()).size)
        assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(entryID = fileEntries.first().id)))
    }

    @Nested
    @Transactional
    inner class QueryParameterTests {
        @Test
        fun `simple file name queries`() {
            createMockPackages(2, 3)

            assertEquals(
                2, fileEntryMapper.selectCount(
                    QueryFileEntryVo(
                        fileNameLike = DefaultTestDataPattern.fileName
                    )
                )
            )
            assertEquals(
                2, fileEntryMapper.selectList(
                    QueryFileEntryVo(
                        fileNameLike = DefaultTestDataPattern.fileName
                    )
                ).size
            )
            assertEquals(
                1, fileEntryMapper.selectCount(
                    QueryFileEntryVo(
                        fileNameLike = "${DefaultTestDataPattern.fileName}-1",
                    )
                )
            )
            assertEquals(
                1, fileEntryMapper.selectList(
                    QueryFileEntryVo(
                        fileNameLike = "${DefaultTestDataPattern.fileName}-1",
                    )
                ).size
            )
        }

        @Test
        fun `fuzzy title name queries`() {
            createMockPackages(2, 3)
            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    titleLike = DefaultTestDataPattern.title
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    titleLike = DefaultTestDataPattern.title
                )
            ).size)

            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    titleLike = DefaultTestDataPattern.subTitle
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    titleLike = DefaultTestDataPattern.subTitle
                )
            ).size)
        }

        @Test
        fun `fuzzy artist name queries`() {
            createMockPackages(2, 3)
            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    artistLike = DefaultTestDataPattern.artist
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    artistLike = DefaultTestDataPattern.artist
                )
            ).size)
            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    artistLike = DefaultTestDataPattern.subArtist
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    artistLike = DefaultTestDataPattern.subArtist
                )
            ).size)
        }

        @Test
        fun `simple fuzzy keyword queries`() {
            createMockPackages(2, 3)
            assertEquals(
                2, fileEntryMapper.selectCount(
                    QueryFileEntryVo(
                        fuzzyKeyword = DefaultTestDataPattern.fileName
                    )
                )
            )
            assertEquals(
                2, fileEntryMapper.selectList(
                    QueryFileEntryVo(
                        fuzzyKeyword = DefaultTestDataPattern.fileName
                    )
                ).size
            )
            assertEquals(
                1, fileEntryMapper.selectCount(
                    QueryFileEntryVo(
                        fuzzyKeyword = "${DefaultTestDataPattern.fileName}-1",
                    )
                )
            )
            assertEquals(
                1, fileEntryMapper.selectList(
                    QueryFileEntryVo(
                        fuzzyKeyword = "${DefaultTestDataPattern.fileName}-1",
                    )
                ).size
            )
        }

        @Test
        fun `fuzzy keyword matched on songs`() {
            createMockPackages(2, 3)
            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.title,
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.title,
                )
            ).size)

            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.subTitle,
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.subTitle,
                )
            ).size)

            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.artist,
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.artist,
                )
            ).size)

            assertEquals(2, fileEntryMapper.selectCount(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.subArtist,
                )
            ))
            assertEquals(2, fileEntryMapper.selectList(
                QueryFileEntryVo(
                    fuzzyKeyword = DefaultTestDataPattern.subArtist,
                )
            ).size)
        }

        @Test
        fun `fuzzy keyword with 2 groups`() {
            val groupA = TestDataPattern.createPrefixedTestDataPattern("GROUP-A")
            val groupB = TestDataPattern.createPrefixedTestDataPattern("GROUP-B")

            createMockPackages(2, 3, groupA)
            createMockPackages(2, 3, groupB)

            assertEquals(2, fileEntryMapper.selectCount(QueryFileEntryVo(
                fuzzyKeyword = "GROUP-A"
            )))
            assertEquals(2, fileEntryMapper.selectList(QueryFileEntryVo(
                fuzzyKeyword = "GROUP-A"
            )).size)

            assertEquals(2, fileEntryMapper.selectCount(QueryFileEntryVo(
                fuzzyKeyword = "GROUP-B"
            )))
            assertEquals(2, fileEntryMapper.selectList(QueryFileEntryVo(
                fuzzyKeyword = "GROUP-B"
            )).size)
        }

        @Test
        fun `simple table id queries`() {
            val groupA = TestDataPattern.createPrefixedTestDataPattern("GROUP-A")
            val groupB = TestDataPattern.createPrefixedTestDataPattern("GROUP-B")

            createMockPackages(1, 3, groupA)
            createMockPackages(1, 3, groupB)

            val fileEntries = fileEntryMapper.selectList(QueryFileEntryVo())
            assertEquals(2, fileEntries.size)

            val songsA = songDataMapper.selectList(QuerySongDataVo(entryID = fileEntries[0].id))
            val songsB = songDataMapper.selectList(QuerySongDataVo(entryID = fileEntries[1].id))

            createMockTable(1, 3, groupA, songsA.map { it.id })
            createMockTable(1, 3, groupB, songsB.map { it.id })

            val headers = headerMapper.selectList(QueryTableHeaderVo())
            assertEquals(2, headers.size)

            assertEquals(1, fileEntryMapper.selectCount(QueryFileEntryVo(
                tableID = headers.first().id,
            )))
            assertEquals(1, fileEntryMapper.selectList(QueryFileEntryVo(
                tableID = headers.first().id,
            )).size)
        }
    }
}