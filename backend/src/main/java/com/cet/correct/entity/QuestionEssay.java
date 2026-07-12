package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("question_essay")
public class QuestionEssay {
    @TableId(type = IdType.INPUT)
    private Long questionId;
    private String standard;
    private String stem;
    @TableField("essay_restrions")
    private String essayRestrictions;
    private String aiAnalysis;
    private String theme;
}
