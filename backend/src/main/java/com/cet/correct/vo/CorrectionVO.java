package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CorrectionVO implements Serializable {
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
    private java.time.LocalDateTime createdAt;
}
