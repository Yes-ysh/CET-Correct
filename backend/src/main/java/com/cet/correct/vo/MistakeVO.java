package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MistakeVO implements Serializable {
    private Long id;
    private Long userId;
    private Long questionId;
    private String userAnswer;
    private String correctAnswer;
    private Integer errorCount;
    private String errorType;
    private BigDecimal scoreGot;
    private BigDecimal scoreTotal;
    private LocalDate lastErrorAt;
    private String source;
    private Integer examType;
    private String category;
    private QuestionVO question;
}
