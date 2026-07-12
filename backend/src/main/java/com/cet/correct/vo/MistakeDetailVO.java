package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class MistakeDetailVO implements Serializable {
    private Long id;
    private Long mistakeId;
    private Long questionId;
    private String examType;
    private String questionType;
    private Integer errorCount;
    private String masteryLevel;
    private LocalDate lastErrorDate;
    private String source;
    private String ocrStatus;
    private String passageTitle;
    private String passageContent;
    private String questionStem;
    private List<String> options;
    private String userAnswer;
    private String correctAnswer;
    private String errorType;
    private String errorReason;
    private String userFocus;
    private String passageFocus;
    private String longSentence;
    private String longSentenceAnalysis;
    private String longSentenceCore;
    private List<VocabItem> vocabList;
    private List<AbilityDimension> abilities;
    private String suggestion;

    @Data
    public static class VocabItem implements Serializable {
        private String word;
        private String pos;
        private String meaning;
    }

    @Data
    public static class AbilityDimension implements Serializable {
        private String name;
        private Integer score;
    }
}
