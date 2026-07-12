package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("question_translation")
public class QuestionTranslation {
    @TableId(type = IdType.INPUT)
    private Long questionId;
    private String stem;
    private String theme;
    private String scoringStandard;
}
