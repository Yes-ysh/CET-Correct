package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class QuestionVO implements Serializable {
    private Long id;
    private String type;
    private String category;
    private Integer examType;
    private String title;
    private String knowledgePoint;  // 知识点
    private String content;
    private String options;
    private String answer;
    private String analysis;
    private Integer difficulty;
    private String source;
    private BigDecimal score;
    private Integer status;
    private Long userId;
    private Long materialId;
    private Long optionGroupId;
    private Integer questionNumber;
}
