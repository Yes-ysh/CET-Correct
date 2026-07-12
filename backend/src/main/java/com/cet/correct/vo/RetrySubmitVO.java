package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RetrySubmitVO implements Serializable {
    private Long mistakeId;
    private String userAnswer;
    private Boolean correct;
    private String correctAnswer;
    private BigDecimal scoreGain;
    private String masteryLevel;
    private Integer abilityGain;
    private String aiSuggestion;
    private Boolean removedFromBook;
}
