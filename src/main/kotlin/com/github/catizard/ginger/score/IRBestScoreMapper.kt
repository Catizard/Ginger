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
            sha256, md5, player_id, player_name, clear, seed, option, 
            epg, lpg, egr, lgr, egd, lgd, ebd, lbd, epr, lpr, ems, lms,
            notes, pass_note, combo, minbp, device, source, rule, 
            client_timestamp, create_time, update_time
        ) VALUES (
            #{sha256}, #{md5}, #{playerId}, #{playerName}, #{clear}, #{seed}, #{option},
            #{epg}, #{lpg}, #{egr}, #{lgr}, #{egd}, #{lgd}, #{ebd}, #{lbd}, #{epr}, #{lpr}, #{ems}, #{lms},
            #{notes}, #{passNote}, #{combo}, #{minbp}, #{device}, #{source}, #{rule},
            #{clientTimestamp}, #{createTime}, #{createTime}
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
        clear = #{score.clear}, seed = #{score.seed}, option = #{score.option},
        epg = #{score.epg}, lpg = #{score.lpg}, egr = #{score.egr}, lgr = #{score.lgr},
        egd = #{score.egd}, lgd = #{score.lgd}, ebd = #{score.ebd}, lbd = #{score.lbd}, 
        epr = #{score.epr}, lpr = #{score.lpr}, ems = #{score.ems}, lms = #{score.lms}, 
        notes = #{score.notes}, combo = #{score.combo}, minbp = #{score.minbp}, device = #{score.device},
        rule = #{score.rule}, client_timestamp = #{score.clientTimestamp},
        update_time = CURRENT_TIMESTAMP
        WHERE id = #{updateId}
    """)
    fun updateBestScore(@Param("updateId") updateId: Int, @Param("score") score: IRBestScore)
}