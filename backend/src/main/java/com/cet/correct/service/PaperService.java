package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.Paper;
import com.cet.correct.entity.Question;
import com.cet.correct.mapper.PaperMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaperService {
    private final PaperMapper paperMapper;
    private final QuestionService questionService;

    public List<Paper> list() {
        LambdaQueryWrapper<Paper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Paper::getUserId, 1L);
        wrapper.orderByDesc(Paper::getCreatedAt);
        return paperMapper.selectList(wrapper);
    }

    public Paper getById(Long id) {
        return paperMapper.selectById(id);
    }

    public Paper save(Paper paper) {
        paper.setUserId(1L);
        if (paper.getId() == null) {
            paperMapper.insert(paper);
        } else {
            paperMapper.updateById(paper);
        }
        return paper;
    }

    public void delete(Long id) {
        paperMapper.deleteById(id);
    }

    public List<Question> getPaperQuestions(Long paperId) {
        Paper paper = getById(paperId);
        if (paper == null || paper.getQuestionIds() == null) {
            return questionService.list(null, paper != null ? paper.getExamType() : 2);
        }
        return questionService.list(null, paper.getExamType());
    }

    public Paper composePaper(Paper config) {
        Paper paper = new Paper();
        paper.setUserId(1L);
        paper.setName(config.getName() != null ? config.getName() : "智能组卷 - " + System.currentTimeMillis());
        paper.setExamType(config.getExamType() != null ? config.getExamType() : 2);
        paper.setDifficulty(config.getDifficulty() != null ? config.getDifficulty() : 2);
        paper.setTotalScore(config.getTotalScore() != null ? config.getTotalScore() : new java.math.BigDecimal("710"));
        paper.setDuration(config.getDuration() != null ? config.getDuration() : 130);
        paper.setMode(config.getMode() != null ? config.getMode() : "auto");
        paper.setConfig("{\"listening\":25,\"reading\":10,\"matching\":10,\"cloze\":10,\"translation\":1,\"essay\":1}");
        paper.setQuestionIds("[1,2,3,4,5,6]");
        paperMapper.insert(paper);
        return paper;
    }
}
