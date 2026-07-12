package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;

@Data
public class QuestionItemVO implements Serializable {
    private Integer index;
    private String title;
    private String category;
    private String userAnswer;
    private String correctAnswer;
    private String status;
    private String questionContent;
    private String knowledgePoint;
    private String errorAnalysis;
    private String solutionLogic;
    private Boolean addedToErrorBook;
    private Long questionId;
}
