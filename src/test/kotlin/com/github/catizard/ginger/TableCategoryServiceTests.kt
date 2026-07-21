package com.github.catizard.ginger

import com.github.catizard.ginger.table.model.InsertTableCategoryVo
import com.github.catizard.ginger.table.model.QueryTableCategoryVo
import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.UpdateSortsVo
import com.github.catizard.ginger.table.service.TableCategoryService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest
@Transactional
@Rollback
class TableCategoryServiceTests : BaseMariaDBTest() {
    @Autowired
    private lateinit var service: TableCategoryService

    @Test
    fun contextLoads() {

    }

    @Test
    fun simpleInsertAndQuery() {
        service.insert(TableCategory(name = "test", orderIndex = 1))
        val categories = service.selectList(QueryTableCategoryVo())
        assertEquals(1, categories.size, "categories size is not equal")
        val justInserted = categories[0]
        assertEquals("test", justInserted.name)
        assertEquals(1, justInserted.orderIndex)
    }

    @Test
    fun simpleUpdateSorts() {
        val first = TableCategory(name = "first", orderIndex = 0)
        val second = TableCategory(name = "second", orderIndex = 0)

        service.insert(first)
        service.insert(second)

        service.updateSorts(
            listOf(
                UpdateSortsVo(id = first.id, orderIndex = 2),
                UpdateSortsVo(id = second.id, orderIndex = 1)
            )
        )

        val categories = service.selectList(QueryTableCategoryVo())
        assertEquals(2, categories.size, "categories size is not equal")
        assertEquals("first", categories[1].name)
        assertEquals("second", categories[0].name)
    }
}