package com.github.catizard.ginger.lr2ir.mapper

import com.github.catizard.ginger.lr2ir.LR2IRGhostData
import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

@Mapper
interface LR2IRGhostDataMapper {
    @Insert("""
        INSERT INTO lr2ir_ghost_data(md5, player_id, name, options, ghost, create_time, update_time)
        VALUES (#{md5}, #{playerId}, #{name}, #{options}, #{ghost}, #{createTime}, #{createTime})
    """)
    fun insert(ghostData: LR2IRGhostData)

    @Select("""
        SELECT * FROM lr2ir_ghost_data
        WHERE player_id = #{playerId} AND md5 = #{md5}
    """)
    fun select(md5: String, playerId: String): LR2IRGhostData?

    @Update("""
        UPDATE lr2ir_ghost_data
        SET name = #{name}, options = #{options}, ghost = #{ghost}
        WHERE id = #{id}
    """
    )
    fun updateGhost(ghostData: LR2IRGhostData)
}