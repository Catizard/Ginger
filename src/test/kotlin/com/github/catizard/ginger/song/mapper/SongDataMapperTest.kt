package com.github.catizard.ginger.song.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.song.model.QuerySongDataVo
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class SongDataMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var songDataMapper: SongDataMapper

    @Nested
    @Transactional
    inner class QueryParametersTests {
        @Test
        fun `simple single fuzzy field query`() {
            val groupA = TestDataPattern.createPrefixedTestDataPattern("GROUP-A")
            val groupB = TestDataPattern.createPrefixedTestDataPattern("GROUP-B")

            createMockPackages(1, 3, groupA)
            createMockPackages(1, 3, groupB)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                titleLike = groupA.title
            )))

            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                titleLike = groupB.title
            )).size)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                titleLike = groupA.subTitle
            )))

            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                titleLike = groupB.subTitle
            )).size)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                artistLike = groupA.artist
            )))

            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                artistLike = groupB.artist
            )).size)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                artistLike = groupA.subArtist
            )))

            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                artistLike = groupB.subArtist
            )).size)
        }

        @Test
        fun `simple fuzzy keyword query`() {
            val groupA = TestDataPattern.createPrefixedTestDataPattern("GROUP-A")
            val groupB = TestDataPattern.createPrefixedTestDataPattern("GROUP-B")

            createMockPackages(1, 3, groupA)
            createMockPackages(1, 3, groupB)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                fuzzyKeyword = groupA.title
            )))
            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                fuzzyKeyword = groupA.title
            )).size)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                fuzzyKeyword = groupA.subTitle
            )))
            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                fuzzyKeyword = groupA.subTitle
            )).size)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                fuzzyKeyword = groupA.artist
            )))
            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                fuzzyKeyword = groupA.artist
            )).size)

            assertEquals(3, songDataMapper.selectCount(QuerySongDataVo(
                fuzzyKeyword = groupA.subArtist
            )))
            assertEquals(3, songDataMapper.selectList(QuerySongDataVo(
                fuzzyKeyword = groupA.subArtist
            )).size)
        }
    }
}