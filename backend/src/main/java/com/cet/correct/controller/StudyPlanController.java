package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.entity.StudyPlan;
import com.cet.correct.service.StudyPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/study-plan")
@RequiredArgsConstructor
public class StudyPlanController {
    private final StudyPlanService studyPlanService;

    @GetMapping("/week")
    public Result<List<StudyPlan>> getWeekPlan() {
        return Result.success(studyPlanService.getWeekPlan());
    }

    @PutMapping("/{id}/status")
    public Result<StudyPlan> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.getOrDefault("status", 1);
        return Result.success(studyPlanService.updateStatus(id, status));
    }

    @PostMapping("/regenerate")
    public Result<List<StudyPlan>> regenerate(@RequestBody Map<String, Object> params) {
        Integer examType = params.get("examType") != null ? Integer.valueOf(params.get("examType").toString()) : 2;
        Integer dailyTime = params.get("dailyStudyTime") != null ? Integer.valueOf(params.get("dailyStudyTime").toString()) : 120;
        String focus = params.getOrDefault("focus", "").toString();
        return Result.success(studyPlanService.regeneratePlan(examType, dailyTime, focus));
    }
}
