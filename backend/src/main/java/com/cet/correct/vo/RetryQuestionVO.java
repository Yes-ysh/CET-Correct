package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class RetryQuestionVO implements Serializable {
    private Long mistakeId;
    private Long questionId;
    private String taskTitle;
    private String taskSubtitle;
    private Integer currentIndex;
    private Integer totalCount;
    private Integer progress;
    private String passageTitle;
    private String passageContent;
    private List<VocabHint> vocabHints;
    private String questionStem;
    private List<String> options;
    private String correctAnswer;
    private String originalUserAnswer;
    private Boolean submitted;
    private String retryUserAnswer;
    private Boolean retryCorrect;
    private String masteryLevel;
    private Integer abilityGain;
    private String aiSuggestion;

    @Data
    public static class VocabHint implements Serializable {
        private String phrase;
        private String meaning;
    }
}
