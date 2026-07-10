package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.StudyPlan;
import com.cet.correct.mapper.StudyPlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyPlanService {
    private final StudyPlanMapper studyPlanMapper;

    public List<StudyPlan> getWeekPlan() {
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getUserId, 1L);
        wrapper.orderByAsc(StudyPlan::getWeekDay);
        List<StudyPlan> plans = studyPlanMapper.selectList(wrapper);
        if (plans.isEmpty()) {
            plans = generateDefaultPlan();
        }
        return plans;
    }

    private List<StudyPlan> generateDefaultPlan() {
        List<StudyPlan> plans = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);

        String[][] defaultPlans = {
                {"阅读理解专项训练", "2篇仔细阅读 + 1篇信息匹配", "120"},
                {"听力真题训练", "1套听力真题 + 错题精听", "90"},
                {"翻译专项练习", "中国文化类翻译1篇", "60"},
                {"作文写作训练", "议论文写作 + AI批改", "90"},
                {"错题复盘", "本周错题重做 + 考点整理", "60"},
                {"完整模考", "一套完整模拟试题训练", "150"},
                {"休息复盘", "回顾本周知识点，调整计划", "30"}
        };

        for (int i = 0; i < defaultPlans.length; i++) {
            StudyPlan plan = new StudyPlan();
            plan.setUserId(1L);
            plan.setWeekDay(i + 1);
            plan.setTitle(defaultPlans[i][0]);
            plan.setContent(defaultPlans[i][1]);
            plan.setDuration(Integer.parseInt(defaultPlans[i][2]));
            plan.setPlanDate(monday.plusDays(i));
            plan.setStatus(i < DayOfWeek.from(today).getValue() - DayOfWeek.WEDNESDAY.getValue() + 2 ? 1 : 0);
            studyPlanMapper.insert(plan);
            plans.add(plan);
        }
        return plans;
    }

    public StudyPlan updateStatus(Long id, Integer status) {
        StudyPlan plan = studyPlanMapper.selectById(id);
        if (plan != null) {
            plan.setStatus(status);
            studyPlanMapper.updateById(plan);
        }
        return plan;
    }

    public List<StudyPlan> regeneratePlan(Integer examType, Integer dailyTime, String focus) {
        LambdaQueryWrapper<StudyPlan> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(StudyPlan::getUserId, 1L);
        studyPlanMapper.delete(deleteWrapper);
        return getWeekPlan();
    }
}
