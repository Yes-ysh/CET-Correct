package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.service.PaperService;
import com.cet.correct.vo.PaperVO;
import com.cet.correct.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/paper")
@RequiredArgsConstructor
public class PaperController {
    private final PaperService paperService;

    @GetMapping("/list")
    public Result<List<PaperVO>> list() {
        return Result.success(paperService.list());
    }

    @GetMapping("/{id}")
    public Result<PaperVO> getById(@PathVariable Long id) {
        return Result.success(paperService.getById(id));
    }

    @GetMapping("/{id}/questions")
    public Result<List<QuestionVO>> getQuestions(@PathVariable Long id) {
        return Result.success(paperService.getPaperQuestions(id));
    }

    @PostMapping
    public Result<PaperVO> save(@RequestBody PaperVO vo) {
        return Result.success(paperService.save(vo));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        paperService.delete(id);
        return Result.success();
    }

    @PostMapping("/compose")
    public Result<PaperVO> compose(@RequestBody PaperVO config) {
        return Result.success(paperService.composePaper(config));
    }

    @PostMapping("/{id}/submit")
    public Result<Map<String, Object>> submit(@PathVariable Long id, @RequestBody Map<String, Object> answers) {
        return Result.success(Map.of(
                "score", 520,
                "totalScore", 710,
                "level", "良好",
                "correctCount", 28,
                "totalCount", 30,
                "timeUsed", 120
        ));
    }

    @PostMapping("/compose-manual")
    public Result<Map<String, Object>> composeManual(@RequestBody Map<String, Object> params) {
        String title = params.getOrDefault("title", "手动组卷").toString();
        Integer examType = params.get("examType") != null
                ? Integer.parseInt(params.get("examType").toString())
                : 2;
        Object rawIds = params.get("questionIds");
        List<Long> ids = new java.util.ArrayList<>();
        if (rawIds instanceof List) {
            for (Object o : (List<?>) rawIds) {
                try { ids.add(Long.valueOf(o.toString())); } catch (Exception ignored) {}
            }
        }
        PaperVO vo = paperService.composeManualPaper(title, examType, ids);
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("paperId", vo.getId());
        data.put("paperName", vo.getName());
        data.put("examType", vo.getExamType());
        data.put("mode", vo.getMode());
        data.put("totalScore", vo.getTotalScore());
        data.put("questionCount", ids.size());
        return Result.success("手动组卷成功", data);
    }
}
