package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("correction")
public class Correction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String correctionType;
    private String inputType;
    private String originalContent;
    private String correctedContent;
    private BigDecimal score;
    private BigDecimal scoreTotal;
    private String level;
    private String errorMarks;
    private String dimensions;
    private String suggestions;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
