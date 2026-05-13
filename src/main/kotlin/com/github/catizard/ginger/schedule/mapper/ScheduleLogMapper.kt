package com.github.catizard.ginger.schedule.mapper

import com.github.catizard.ginger.schedule.model.ScheduleLog
import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Options
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

@Mapper
interface ScheduleLogMapper {
    @Insert("""
        INSERT INTO schedule_log (
            `type`, affect_id, state, message, `exception`, create_time, update_time
        ) VALUES (
            #{type}, #{affectID}, #{state}, #{message}, #{exception}, #{createTime}, #{createTime} 
        )
    """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    fun insert(log: ScheduleLog)

    @Update("""
        UPDATE schedule_log
        SET 
        state = #{state},
        message = #{message},
        exception = #{exception},
        update_time = #{updateTime}
        WHERE id = #{id} 
    """)
    fun update(log: ScheduleLog)

    @Select("SELECT * FROM schedule_log")
    fun selectList()
}