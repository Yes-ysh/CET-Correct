package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PaperVO implements Serializable {
    private Long id;
    private Long userId;
    private String name;
    // 新增试卷类型字段
    private String paperType;
    private Integer examType;
    private Integer difficulty;
    private BigDecimal totalScore;
    private Integer duration;
    private String mode;
    private String questionIds;
    private String config;
}
