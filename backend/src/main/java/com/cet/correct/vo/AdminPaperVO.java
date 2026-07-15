package com.cet.correct.vo;

import lombok.Data;

import java.util.Map;

@Data
public class AdminPaperVO {
    private Long id;
    private String title;
    private String paperType;
    private Integer isCet4;
    private Integer questionCount;
    private Map<String, Long> typeSummary;
}
