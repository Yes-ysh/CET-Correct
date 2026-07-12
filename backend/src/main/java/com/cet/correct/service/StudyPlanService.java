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
    private static final Long DEFAULT_USER_ID = 1L;

    public List<StudyPlan> getWeekPlan() {
        LambdaQueryWrapper<StudyPlan> w = new LambdaQueryWrapper<>();
        w.eq(StudyPlan::getUserId, DEFAULT_USER_ID).orderByAsc(StudyPlan::getWeekDay);
        List<StudyPlan> list = studyPlanMapper.selectList(w);
        return list.isEmpty() ? generateDefault() : list;
    }

    public StudyPlan updateStatus(Long id, Integer status) {
        StudyPlan p = studyPlanMapper.selectById(id);
        if (p != null) {
            p.setStatus(status);
            studyPlanMapper.updateById(p);
        }
        return p;
    }

    public List<StudyPlan> regeneratePlan(Integer examType, Integer dailyTime, String focus) {
        studyPlanMapper.delete(new LambdaQueryWrapper<StudyPlan>().eq(StudyPlan::getUserId, DEFAULT_USER_ID));
        return getWeekPlan();
    }

    private List<StudyPlan> generateDefault() {
        String[][] data = {
                {"阅读理解专项训练", "2篇仔细阅读 + 1篇信息匹配", "120"},
                {"听力真题训练", "1套听力真题 + 错题精听", "90"},
                {"翻译专项练习", "中国文化类翻译1篇", "60"},
                {"作文写作训练", "议论文写作 + AI批改", "90"},
                {"错题复盘", "本周错题重做 + 考点整理", "60"},
                {"完整模考", "一套完整模拟试题训练", "150"},
                {"休息复盘", "回顾本周知识点，调整计划", "30"}
        };
        LocalDate mon = LocalDate.now().with(DayOfWeek.MONDAY);
        int todayVal = LocalDate.now().getDayOfWeek().getValue();
        List<StudyPlan> list = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            StudyPlan p = new StudyPlan();
            p.setUserId(DEFAULT_USER_ID);
            p.setWeekDay(i + 1);
            p.setTitle(data[i][0]);
            p.setContent(data[i][1]);
            p.setDuration(Integer.parseInt(data[i][2]));
            p.setPlanDate(mon.plusDays(i));
            p.setStatus((i + 1) < todayVal ? 1 : 0);
            studyPlanMapper.insert(p);
            list.add(p);
        }
        return list;
    }
}
