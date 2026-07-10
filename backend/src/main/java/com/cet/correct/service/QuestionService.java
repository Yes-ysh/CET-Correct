package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cet.correct.common.PageResult;
import com.cet.correct.entity.Question;
import com.cet.correct.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionMapper questionMapper;

    public Question getById(Long id) {
        return questionMapper.selectById(id);
    }

    public PageResult<Question> page(Long current, Long size, String type, String category, Integer examType, Integer difficulty, Integer status, String keyword) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) wrapper.eq(Question::getType, type);
        if (category != null && !category.isEmpty()) wrapper.eq(Question::getCategory, category);
        if (examType != null) wrapper.eq(Question::getExamType, examType);
        if (difficulty != null) wrapper.eq(Question::getDifficulty, difficulty);
        if (status != null) wrapper.eq(Question::getStatus, status);
        if (keyword != null && !keyword.isEmpty()) wrapper.like(Question::getTitle, keyword);
        wrapper.orderByDesc(Question::getCreatedAt);

        Page<Question> page = questionMapper.selectPage(Page.of(current, size), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), current, size);
    }

    public List<Question> list(String type, Integer examType) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) wrapper.eq(Question::getType, type);
        if (examType != null) wrapper.eq(Question::getExamType, examType);
        wrapper.eq(Question::getStatus, 1);
        wrapper.orderByDesc(Question::getCreatedAt);
        return questionMapper.selectList(wrapper);
    }

    public Question save(Question question) {
        if (question.getId() == null) {
            questionMapper.insert(question);
        } else {
            questionMapper.updateById(question);
        }
        return question;
    }

    public void delete(Long id) {
        questionMapper.deleteById(id);
    }

    public List<Question> getMyUploaded(Long userId) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getUserId, userId);
        wrapper.orderByDesc(Question::getCreatedAt);
        return questionMapper.selectList(wrapper);
    }
}
