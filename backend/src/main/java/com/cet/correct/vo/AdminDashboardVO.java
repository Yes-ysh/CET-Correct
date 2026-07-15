package com.cet.correct.vo;

import lombok.Data;

import java.util.Map;

@Data
public class AdminDashboardVO {
    private Long userCount;
    private Long paperCount;
    private Long totalCorrectionCount;
    private Map<String, Long> questionTypeCounts;
}
