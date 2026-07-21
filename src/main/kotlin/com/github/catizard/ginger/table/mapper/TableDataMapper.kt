package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.DownloadableTableDataDto
import com.github.catizard.ginger.table.model.QueryTableDataVo
import com.github.catizard.ginger.table.model.TableData
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface TableDataMapper {

    fun insert(data: TableData)

    fun insertBatch(@Param("data") data: List<TableData>)

    fun selectList(@Param("query") queryParam: QueryTableDataVo, @Param("page") page: PageRequest? = queryParam.page): List<DownloadableTableDataDto>

    fun selectCount(@Param("query") queryParam: QueryTableDataVo): Int

    fun deleteDataBatch(@Param("ids") ids: List<Int>)

    /**
     * Query unique levels inside a difficult table. The result's order is unpredictable
     */
    fun selectLevels(headerID: Int): List<String>

    fun cleanHangingSongID()

    /**
     * Sync difficult table's song_id data with song_data
     *
     * @param id table's id, when null it updates all data in table. Be careful with this behavior cause it's gonna
     *  be very slow that can lock up the entire service
     */
    fun syncSongID(id: Int?)

    fun queryMissingDataCount(@Param("query") queryVo: QueryTableDataVo): Int
}