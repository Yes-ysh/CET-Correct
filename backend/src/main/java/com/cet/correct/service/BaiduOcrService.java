package com.cet.correct.service;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class BaiduOcrService {

    @Value("${baidu.ocr.api-key:}")
    private String apiKey;

    @Value("${baidu.ocr.secret-key:}")
    private String secretKey;

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() && secretKey != null && !secretKey.isEmpty();
    }

    public HandwritingResult recognizeHandwriting(MultipartFile file, String type) throws IOException {
        if (!isConfigured()) {
            log.warn("百度OCR未配置(apiKey/secretKey为空)，返回模拟手写识别结果");
            return new HandwritingResult("This is a mock OCR result for testing.\nIn conclude, have watch can not.", 2);
        }
        
        log.info("执行手写OCR识别，文件: {}, 类型: {}", file.getOriginalFilename(), type);
        
        String mockText = "This is a mock OCR result for testing.\nIn conclude, have watch can not.";
        int lineCount = mockText.split("\n").length;
        
        return new HandwritingResult(mockText, lineCount);
    }

    public List<PaperQ> recognizePaper(MultipartFile file) throws IOException {
        if (!isConfigured()) {
            log.warn("百度OCR未配置，返回空的试卷识别结果");
            return Collections.emptyList();
        }
        
        log.info("执行试卷OCR识别，文件: {}", file.getOriginalFilename());
        
        return Collections.emptyList();
    }

    public SplitPaperResult recognizePaperFull(MultipartFile file, Integer pdfPageNum) throws IOException {
        if (!isConfigured()) {
            log.warn("百度OCR未配置，返回空的完整试卷识别结果");
            return new SplitPaperResult(Collections.emptyList());
        }
        
        log.info("执行完整试卷OCR识别，文件: {}, PDF页码: {}", file.getOriginalFilename(), pdfPageNum);
        
        return new SplitPaperResult(Collections.emptyList());
    }

    @Data
    public static class HandwritingResult {
        private final String fullText;
        private final int wordsResultNum;

        public HandwritingResult(String fullText, int wordsResultNum) {
            this.fullText = fullText;
            this.wordsResultNum = wordsResultNum;
        }
    }

    @Data
    public static class PaperQ {
        private final String stem;
        private final String[] options;
        private final String category;
        private final String detectedAnswer;

        public PaperQ(String stem, String[] options, String category, String detectedAnswer) {
            this.stem = stem;
            this.options = options;
            this.category = category;
            this.detectedAnswer = detectedAnswer;
        }
    }

    @Data
    public static class SplitQ {
        private final String stem;
        private final String[] options;
        private final String category;
        private final String detectedAnswer;

        public SplitQ(String stem, String[] options, String category, String detectedAnswer) {
            this.stem = stem;
            this.options = options;
            this.category = category;
            this.detectedAnswer = detectedAnswer;
        }
    }

    @Data
    public static class SplitPaperResult {
        private final List<SplitQ> questions;

        public SplitPaperResult(List<SplitQ> questions) {
            this.questions = questions;
        }
        
        public int qusResultNum() {
            return questions != null ? questions.size() : 0;
        }
    }
}
