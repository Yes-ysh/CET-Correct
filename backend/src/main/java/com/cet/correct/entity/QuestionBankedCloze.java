package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("question_banked_cloze")
public class QuestionBankedCloze {
    @TableId(type = IdType.INPUT)
    private Long questionId;
    private Long materialId;
    private Long optionGroupId;
    private Integer questionNumber;
}
