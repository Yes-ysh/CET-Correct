package com.cet.correct.controller;

import com.cet.correct.common.PageResult;
import com.cet.correct.common.Result;
import com.cet.correct.entity.ErrorQuestion;
import com.cet.correct.service.ErrorQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/error-question")
@RequiredArgsConstructor
public class ErrorQuestionController {
    private final ErrorQuestionService errorQuestionService;

    @GetMapping("/page")
    public Result<PageResult<ErrorQuestion>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer examType,
            @RequestParam(required = false) Integer errorCount,
            @RequestParam(required = false) String keyword) {
        return Result.success(errorQuestionService.page(current, size, category, examType, errorCount, keyword));
    }

    @GetMapping("/list")
    public Result<List<ErrorQuestion>> list() {
        return Result.success(errorQuestionService.listByUserId(1L));
    }

    @PostMapping
    public Result<ErrorQuestion> add(@RequestBody Map<String, Object> params) {
        Long questionId = Long.valueOf(params.get("questionId").toString());
        String userAnswer = params.getOrDefault("userAnswer", "").toString();
        String correctAnswer = params.getOrDefault("correctAnswer", "").toString();
        String errorType = params.getOrDefault("errorType", "").toString();
        return Result.success(errorQuestionService.addToErrorBook(questionId, userAnswer, correctAnswer, errorType));
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        errorQuestionService.remove(id);
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        return Result.success(errorQuestionService.getCategoryStats());
    }

    @PostMapping("/export")
    public Result<Map<String, Object>> exportPrint() {
        List<ErrorQuestion> list = errorQuestionService.listByUserId(1L);
        return Result.success(Map.of(
                "total", (long) list.size(),
                "downloadUrl", "/export/error-book.pdf",
                "fileName", "错题本导出_" + System.currentTimeMillis() + ".pdf"
        ));
    }

    @PostMapping("/generate-quiz")
    public Result<Map<String, Object>> generateQuiz() {
        return Result.success(Map.of(
                "quizId", System.currentTimeMillis(),
                "questionCount", 15,
                "estimatedTime", 30
        ));
    }
}
