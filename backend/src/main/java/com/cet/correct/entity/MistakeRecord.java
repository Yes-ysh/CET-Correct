package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("mistake_record")
public class MistakeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long questionId;
    private Integer wrongCount;
    private String source;
    private LocalDateTime lastWrongTime;

    /** 非持久化字段，由题目信息推导 */
    @TableField(exist = false)
    private Integer examType;
    @TableField(exist = false)
    private String category;
    @TableField(exist = false)
    private String userAnswer;
    @TableField(exist = false)
    private String correctAnswer;
    @TableField(exist = false)
    private String errorType;
}
