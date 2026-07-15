package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("question_paragraph_matching")
public class QuestionParagraphMatching {
    @TableId(type = IdType.INPUT)
    private Long questionId;
    private Long materialId;
    private String stem;
    private String testPoint;
}
