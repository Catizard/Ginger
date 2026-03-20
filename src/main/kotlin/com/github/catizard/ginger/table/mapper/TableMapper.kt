package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.DownloadableTableDataDto
import com.github.catizard.ginger.table.QueryTableDataVo
import com.github.catizard.ginger.table.QueryTableHeaderVo
import com.github.catizard.ginger.table.TableData
import com.github.catizard.ginger.table.TableHeader
import com.github.catizard.ginger.table.TableLevelEntry
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Delete
import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Options
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

@Mapper
interface TableMapper {
    @Insert("""
        INSERT INTO table_header (
            header_url, data_url, name, original_url, symbol, level_orders 
        ) VALUES (
            #{headerURL}, #{dataURL}, #{name}, #{originalURL}, #{symbol}, #{levelOrders}
        )
    """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    fun insertHeader(tableHeader: TableHeader)

    @Insert("""
        INSERT INTO table_data (
            header_id, artist, comment, level, sha256, md5, title, url
        ) VALUES (
            #{headerID}, #{artist}, #{comment}, #{level}, #{sha256}, #{md5}, #{title}, #{url}
        )
    """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    fun insertData(tableData: TableData): Int

    @Delete("""
        DELETE FROM table_header
        WHERE id = #{id};
        DELETE FROM table_data
        WHERE header_id = #{id}
    """)
    fun deleteTable(id: Int): Int

    @Update("""
        UPDATE table_header th
        SET data_count = (
       	    SELECT COUNT(1)
            from table_data td
            where td.header_id = th.id 
        ), missing_count = (
            SELECT COUNT(1)
            FROM table_data td
            WHERE td.header_id = th.id AND NOT EXISTS (
                SELECT 1
                FROM file_entries fe 
                WHERE FIND_IN_SET(td.md5, fe.md5s) > 0 
       	    )
        ) 
    """)
    fun syncAllTableCoverage()

    @Select("""
        SELECT * FROM table_header
        WHERE header_url = #{headerURL}
    """)
    fun queryExistedHeader(header_url: String): TableHeader?

    @Select("""
        SELECT * FROM table_header
        where id = #{id}
    """)
    fun queryHeaderByID(id: Int): TableHeader?

    @Select("""
        SELECT DISTINCT(`level`)
        FROM table_data
        WHERE header_id = #{headerID}
    """)
    fun selectLevels(headerID: Int): List<String>

    fun selectHeaderList(@Param("query") queryParam: QueryTableHeaderVo): List<TableHeader>

    fun selectDataList(@Param("query") queryParam: QueryTableDataVo, @Param("page") page: PageRequest? = queryParam.page): List<DownloadableTableDataDto>

    fun selectDataCount(@Param("query") queryParam: QueryTableDataVo): Int

    fun queryMissingDataCount(@Param("query") queryParam: QueryTableDataVo): Int
}