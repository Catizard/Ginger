package com.github.catizard.ginger.score

import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

@Mapper
interface IRBestScoreMapper {
    @Insert("""
        INSERT INTO ir_best_score (
            sha256, md5, player_id, clear, epg, lpg, egr, lgr, egd, lgd, ebd, lbd, epr, lpr, ems, lms,
            notes, combo, minbp, device, source, update_time
        ) VALUES (
            #{sha256}, #{md5}, #{playerId}, #{clear}, #{epg}, #{lpg}, #{egr}, #{lgr}, #{egd}, #{lgd}, #{ebd}, #{lbd},
            #{epr}, #{lpr}, #{ems}, #{lms}, #{notes}, #{combo}, #{minbp}, #{device}, #{source}, #{createTime}
        )
    """)
    fun insert(score: IRBestScore)

    @Select("""
        SELECT *
        FROM ir_best_score
        WHERE md5 = #{md5} AND source = #{source}
    """)
    fun queryScoreByMd5(md5: String, source: String): List<IRBestScore>

    fun selectList(vo: IRBestScoreVo): List<IRBestScore>

    @Select("""
        SELECT *
        FROM ir_best_score
        WHERE sha256 = #{sha256} AND source = #{source}
    """)
    fun queryScoreBySha256(sha256: String, source: String): List<IRBestScore>

    @Update("""
        UPDATE ir_best_score SET
        clear = #{clear}, epg = #{epg}, lpg = #{lpg}, egr = #{egr}, lgr = #{lgr}, egd = #{egd}, lgd = #{lgd},
        epr = #{epr}, lpr = #{lpr}, ems = #{ems}, lms = #{lms}, notes = #{notes}, combo = #{combo}, minbp = #{minbp}, 
        device = #{device}, update_time = CURRENT_TIMESTAMP
        WHERE id = #{updateId}
    """)
    fun updateBestScore(@Param("updateId") updateId: Int, score: IRBestScore)
}