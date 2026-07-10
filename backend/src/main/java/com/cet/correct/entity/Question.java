package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;
    private String category;
    private Integer examType;
    private String title;
    private String content;
    private String options;
    private String answer;
    private String analysis;
    private Integer difficulty;
    private String source;
    private BigDecimal score;
    private Integer status;
    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
