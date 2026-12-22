package com.github.catizard.ginger.dict.mapper

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.dict.DictData
import com.github.catizard.ginger.dict.QueryDictDataVo
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class DictDataMapperTest : BaseMariaDBTest() {
    @Autowired
    lateinit var dictDataMapper: DictDataMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun insertAndSelect() {
            val data = DictData(
                typeID = 1,
                value = "TEST-VALUE",
                label = "TEST-LABEL",
                order = "1",
            )
            dictDataMapper.insert(data)
            assertEquals(1, dictDataMapper.selectCount(QueryDictDataVo()))
            val dataList = dictDataMapper.selectList(QueryDictDataVo())
            assertEquals(1, dataList.size)
            val saved = dataList.first()
            assertEquals(1, saved.typeID)
            assertEquals("TEST-VALUE", saved.value)
            assertEquals("TEST-LABEL", saved.label)
            assertEquals("1", saved.order)
            assertNotNull(saved.createTime)
        }

        @Test
        fun selectAllWithoutPaging() {
            (0..<3).forEach { i ->
                dictDataMapper.insert(
                    DictData(
                        typeID = 1,
                        value = "TEST-VALUE-$i",
                        label = "TEST-LABEL-$i",
                        order = "$i",
                    )
                )
            }
            assertEquals(3, dictDataMapper.selectCount(QueryDictDataVo()))
            assertEquals(3, dictDataMapper.selectList(QueryDictDataVo()).size)
        }
    }
}
