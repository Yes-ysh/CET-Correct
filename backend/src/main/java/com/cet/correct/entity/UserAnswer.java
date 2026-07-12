package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_answer")
public class UserAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long paperId;
    private Long questionId;
    private String userResponse;
    private String revisedEssay;
    private BigDecimal scoreObtained;
    private String errorReason;
    private Integer answerCount;
    private LocalDateTime answerTime;
}
