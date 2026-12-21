package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.files.model.ClientResource
import com.github.catizard.ginger.files.model.QueryClientResourceVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface ClientResourceMapper {
    fun insert(clientResource: ClientResource)

    fun selectCount(@Param("query") query: QueryClientResourceVo): Int

    fun selectList(
        @Param("query") query: QueryClientResourceVo,
        @Param("page") page: PageRequest? = query.page
    ): List<ClientResource>
}
