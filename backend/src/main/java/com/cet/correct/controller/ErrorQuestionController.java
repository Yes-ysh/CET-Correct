package com.cet.correct.controller;

import com.cet.correct.common.PageResult;
import com.cet.correct.common.Result;
import com.cet.correct.service.MistakeService;
import com.cet.correct.vo.MistakeDetailVO;
import com.cet.correct.vo.MistakeVO;
import com.cet.correct.vo.RetryQuestionVO;
import com.cet.correct.vo.RetrySubmitVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/error-question")
@RequiredArgsConstructor
public class ErrorQuestionController {
    private final MistakeService mistakeService;

    @GetMapping("/page")
    public Result<PageResult<MistakeVO>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer examType,
            @RequestParam(required = false) Integer errorCount,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String activeCategory) {
        return Result.success(mistakeService.page(current, size, category, examType, errorCount, keyword, activeCategory));
    }

    @GetMapping("/list")
    public Result<List<MistakeVO>> list() {
        return Result.success(mistakeService.listByUserId(1L));
    }

    @GetMapping("/{id}/detail")
    public Result<MistakeDetailVO> getDetail(@PathVariable Long id) {
        return Result.success(mistakeService.getMistakeDetail(id));
    }

    @GetMapping("/{id}/retry/start")
    public Result<RetryQuestionVO> startRetry(@PathVariable Long id) {
        return Result.success(mistakeService.startRetry(id));
    }

    @PostMapping("/{id}/retry/submit")
    public Result<RetrySubmitVO> submitRetry(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String userAnswer = params.getOrDefault("userAnswer", "");
        return Result.success(mistakeService.submitRetry(id, userAnswer));
    }

    @PostMapping
    public Result<MistakeVO> add(@RequestBody Map<String, Object> params) {
        Long questionId = Long.valueOf(params.get("questionId").toString());
        String userAnswer = params.getOrDefault("userAnswer", "").toString();
        String correctAnswer = params.getOrDefault("correctAnswer", "").toString();
        String errorType = params.getOrDefault("errorType", "").toString();
        return Result.success(mistakeService.addToErrorBook(questionId, userAnswer, correctAnswer, errorType));
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        mistakeService.remove(id);
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        return Result.success(mistakeService.getCategoryStats());
    }

    @PostMapping("/export")
    public Result<Map<String, Object>> exportPrint() {
        List<MistakeVO> list = mistakeService.listByUserId(1L);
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
