package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("exam_question")
public class ExamQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String questionType;
    private BigDecimal fullScore;
    private BigDecimal difficultyCoef;
    private String analysisText;
    private String standardAnswer;
    private Integer isPublic;
}
