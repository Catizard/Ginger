package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.TableHeader
import com.github.catizard.ginger.table.model.UpdateTableHeaderVo
import com.github.catizard.ginger.tags.ColorTag
import com.github.catizard.ginger.tags.mapper.ColorTagMapper
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class TableHeaderMapperTest(@Autowired private val tableHeaderMapper: TableHeaderMapper) : BaseMariaDBTest() {
    @Autowired
    lateinit var headerMapper: TableHeaderMapper

    @Autowired
    lateinit var tagMapper: ColorTagMapper

    @Nested
    @Transactional
    inner class BasicQueryTest {
        @Test
        fun insert() {
            createOneMockHeader()
            assertEquals(1, headerMapper.selectCount(QueryTableHeaderVo()))
            assertEquals(1, headerMapper.selectList(QueryTableHeaderVo()).size)
        }

        @Test
        fun `insert with tag`() {
            val tag = createOneMockTag()
            val header = TableHeader(
                name = "TEST",
                tagID = tag.id
            )
            headerMapper.insert(header)

            val rhs = tableHeaderMapper.queryHeaderByIDWithFullInfo(header.id)
            assertNotNull(rhs)
            assertEquals(tag.id, rhs.tagID)
            assertEquals(tag.tagName, rhs.tagName)
            assertEquals(tag.tagColor, rhs.tagColor)
            assertEquals(tag.tagTextColor, rhs.tagTextColor)
        }

        @Test
        fun `simple update`() {
            val header = createOneMockHeader()
            headerMapper.update(UpdateTableHeaderVo(
                id = header.id,
                name = "NEW-NAME",
                symbol = "NEW-SYMBOL",
            ))
            val rhs = headerMapper.queryHeaderByID(header.id)
            assertNotNull(rhs)
            assertEquals(rhs.name, "NEW-NAME")
            assertEquals(rhs.symbol, "NEW-SYMBOL")
        }

        @Test
        fun `update with tag`() {
            val header = createOneMockHeader()
            val tag = createOneMockTag()

            headerMapper.update(UpdateTableHeaderVo(
                id = header.id,
                name = header.name,
                symbol = header.symbol,
                tagID = tag.id
            ))

            val rhs = tableHeaderMapper.queryHeaderByIDWithFullInfo(header.id)
            assertNotNull(rhs)
            assertEquals(tag.id, rhs.tagID)
            assertEquals(tag.tagName, rhs.tagName)
            assertEquals(tag.tagColor, rhs.tagColor)
            assertEquals(tag.tagTextColor, rhs.tagTextColor)
        }
    }
}