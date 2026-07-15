package com.cet.correct.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cet.correct.entity.PaperQuestion;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PaperQuestionMapper extends BaseMapper<PaperQuestion> {

    @Select("SELECT question_id FROM paper_question WHERE paper_id = #{paperId} ORDER BY sort_order")
    List<Long> listQuestionIdsByPaperId(@Param("paperId") Long paperId);

    @Delete("DELETE FROM paper_question WHERE paper_id = #{paperId}")
    int deleteByPaperId(@Param("paperId") Long paperId);

    @Insert("INSERT INTO paper_question (paper_id, question_id, sort_order) VALUES (#{paperId}, #{questionId}, #{sortOrder})")
    int insertRel(@Param("paperId") Long paperId, @Param("questionId") Long questionId, @Param("sortOrder") Integer sortOrder);

    @Delete("DELETE FROM paper_question WHERE paper_id = #{paperId} AND question_id = #{questionId}")
    int deleteRel(@Param("paperId") Long paperId, @Param("questionId") Long questionId);
}
