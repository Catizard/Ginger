package com.github.catizard.ginger.util

import org.apache.ibatis.type.BaseTypeHandler
import org.apache.ibatis.type.JdbcType
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue
import java.sql.CallableStatement
import java.sql.PreparedStatement
import java.sql.ResultSet

@Component
class JsonMapTypeHandler(
    private val objectMapper: ObjectMapper
) : BaseTypeHandler<Map<String, Int>>() {

    override fun setNonNullParameter(ps: PreparedStatement, i: Int, parameter: Map<String, Int>, jdbcType: JdbcType?) {
        ps.setString(i, objectMapper.writeValueAsString(parameter))
    }

    override fun getNullableResult(rs: ResultSet, columnName: String): Map<String, Int>? {
        val json = rs.getString(columnName) ?: return null
        return objectMapper.readValue(json)
    }

    override fun getNullableResult(rs: ResultSet, columnIndex: Int): Map<String, Int>? {
        val json = rs.getString(columnIndex) ?: return null
        return objectMapper.readValue(json)
    }

    override fun getNullableResult(cs: CallableStatement, columnIndex: Int): Map<String, Int>? {
        val json = cs.getString(columnIndex) ?: return null
        return objectMapper.readValue(json)
    }
}