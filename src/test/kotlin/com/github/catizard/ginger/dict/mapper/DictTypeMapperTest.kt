package com.github.catizard.ginger.dict.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.dict.DictType
import com.github.catizard.ginger.dict.QueryDictTypeVo
import com.github.catizard.ginger.util.PageRequest
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class DictTypeMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var dictTypeMapper: DictTypeMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun insertAndSelect() {
            val type = DictType(
                code = "TEST-CODE",
                name = "TEST-NAME",
                status = 1,
            )
            dictTypeMapper.insert(type)
            assertEquals(1, dictTypeMapper.selectCount(QueryDictTypeVo()))
            val types = dictTypeMapper.selectList(QueryDictTypeVo())
            assertEquals(1, types.size)
            val saved = types.first()
            assertEquals("TEST-CODE", saved.code)
            assertEquals("TEST-NAME", saved.name)
            assertEquals(1, saved.status)
            assertNotNull(saved.createTime)
        }

        @Test
        fun pagedSelect() {
            (0..<3).forEach { i ->
                dictTypeMapper.insert(DictType(code = "TEST-CODE-$i", name = "TEST-NAME-$i"))
            }
            assertEquals(3, dictTypeMapper.selectCount(QueryDictTypeVo()))

            val firstPage = dictTypeMapper.selectList(
                QueryDictTypeVo(page = PageRequest(page = 1, pageSize = 2))
            )
            assertEquals(2, firstPage.size)

            val secondPage = dictTypeMapper.selectList(
                QueryDictTypeVo(page = PageRequest(page = 2, pageSize = 2))
            )
            assertEquals(1, secondPage.size)
        }
    }
}
