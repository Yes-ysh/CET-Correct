package com.cet.correct.vo;

import lombok.Data;

@Data
public class MatchKnowledgeVO {
    private Boolean matched;
    private Double score;
    private Long questionId;
    private String knowledgePoint;
    private String answer;
    private String analysis;
    private String errorAnalysis;
    private String solutionLogic;
}

