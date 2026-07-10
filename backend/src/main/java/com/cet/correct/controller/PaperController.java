package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.entity.Paper;
import com.cet.correct.entity.Question;
import com.cet.correct.service.PaperService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/paper")
@RequiredArgsConstructor
public class PaperController {
    private final PaperService paperService;

    @GetMapping("/list")
    public Result<List<Paper>> list() {
        return Result.success(paperService.list());
    }

    @GetMapping("/{id}")
    public Result<Paper> getById(@PathVariable Long id) {
        return Result.success(paperService.getById(id));
    }

    @GetMapping("/{id}/questions")
    public Result<List<Question>> getQuestions(@PathVariable Long id) {
        return Result.success(paperService.getPaperQuestions(id));
    }

    @PostMapping
    public Result<Paper> save(@RequestBody Paper paper) {
        return Result.success(paperService.save(paper));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        paperService.delete(id);
        return Result.success();
    }

    @PostMapping("/compose")
    public Result<Paper> compose(@RequestBody Paper config) {
        return Result.success(paperService.composePaper(config));
    }

    @PostMapping("/{id}/submit")
    public Result<java.util.Map<String, Object>> submit(@PathVariable Long id, @RequestBody java.util.Map<String, Object> answers) {
        return Result.success(java.util.Map.of(
                "score", 520,
                "totalScore", 710,
                "level", "良好",
                "correctCount", 28,
                "totalCount", 30,
                "timeUsed", 120
        ));
    }
}
