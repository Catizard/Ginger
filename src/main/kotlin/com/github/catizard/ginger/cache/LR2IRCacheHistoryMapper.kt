package com.github.catizard.ginger.cache

import org.apache.ibatis.annotations.*
import java.time.Instant

@Mapper
interface LR2IRCacheHistoryMapper {
    @Insert("INSERT INTO lr2ir_cache_history(md5, player_id, update_time, source) VALUES (#{md5}, #{playerId}, #{updateTime}, #{source})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    fun insert(history: LR2IRCacheHistory)

    @Select("SELECT id, md5, player_id, last_status, fail_count, source, create_time, update_time FROM lr2ir_cache_history WHERE player_id = #{playerId} AND md5 = #{md5} AND source = #{source}")
    fun select(md5: String, playerId: String, source: String): List<LR2IRCacheHistory>

    @Update("UPDATE lr2ir_cache_history SET update_time = #{updateTime} WHERE id = #{id}")
    fun refreshTimestamp(id: Int, updateTime: Instant)
}