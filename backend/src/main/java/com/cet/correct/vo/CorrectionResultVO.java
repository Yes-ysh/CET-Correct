package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CorrectionResultVO implements Serializable {
    private Long id;
    private String paperTitle;
    private BigDecimal score;
    private BigDecimal scoreTotal;
    private Integer correctRate;
    private Integer timeUsedMinutes;
    private Integer correctCount;
    private Integer wrongCount;
    private Integer pendingCount;
    private Integer totalCount;
    private String level;
    private LocalDateTime correctedAt;
    private List<QuestionItemVO> questions;
    private Long userAnswerId;
}
