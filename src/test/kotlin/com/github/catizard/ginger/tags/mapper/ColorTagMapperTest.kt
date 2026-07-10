package com.github.catizard.ginger.tags.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.tags.ColorTag
import com.github.catizard.ginger.tags.QueryColorTagVo
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ColorTagMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var colorTagMapper: ColorTagMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun `insert and query`() {
            val tag = ColorTag(
                tagName = "test",
                tagColor = "#FF00FF",
                tagTextColor = "#FFFFFF",
                tagComment = "test"
            )
            colorTagMapper.insert(tag)
            assertEquals(1, colorTagMapper.selectCount(QueryColorTagVo()))
            assertEquals(1, colorTagMapper.selectList(QueryColorTagVo()).size)
        }
    }
}