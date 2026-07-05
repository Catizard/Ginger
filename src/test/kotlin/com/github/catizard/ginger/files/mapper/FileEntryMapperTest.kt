package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.BaseMariaDBTest.TestDataPattern.Companion.DefaultTestDataPattern
import com.github.catizard.ginger.files.QueryFileEntryVo
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@Transactional
@SpringBootTest
class FileEntryMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var fileEntryMapper: FileEntryMapper

    @Autowired
    lateinit var songDataMapper: SongDataMapper

    @Test
    fun smokeTest() {
        // create 2 files with 3 songs
        createEmptyFileEntries(2, 3)
        assertEquals(2, fileEntryMapper.selectCount(QueryFileEntryVo()))
        val fileEntries = fileEntryMapper.selectList(QueryFileEntryVo())
        assertEquals(2, fileEntries.size)
        assertEquals(6, songDataMapper.selectCount(QuerySongDataVo()))
        assertEquals(6, songDataMapper.selectList(QuerySongDataVo()).size)
        assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(fileEntries.first().id)))
    }

    @Nested
    @Transactional
    inner class QueryParameterTests {
        @Test
        fun `simple file name queries`() {
            createEmptyFileEntries(2, 3)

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
            createEmptyFileEntries(2, 3)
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
            createEmptyFileEntries(2, 3)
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
            createEmptyFileEntries(2, 3)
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
            createEmptyFileEntries(2, 3)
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
    }
}