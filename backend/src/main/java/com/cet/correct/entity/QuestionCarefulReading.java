package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("question_careful_reading")
public class QuestionCarefulReading {
    @TableId(type = IdType.INPUT)
    private Long questionId;
    private Long materialId;
    private String stem;
    private String options;
    private String testPoint;
}
