package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cet.correct.common.PageResult;
import com.cet.correct.entity.ErrorQuestion;
import com.cet.correct.entity.Question;
import com.cet.correct.mapper.ErrorQuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ErrorQuestionService {
    private final ErrorQuestionMapper errorQuestionMapper;
    private final QuestionService questionService;

    public PageResult<ErrorQuestion> page(Long current, Long size, String category, Integer examType, Integer errorCount, String keyword) {
        LambdaQueryWrapper<ErrorQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorQuestion::getUserId, 1L);
        wrapper.orderByDesc(ErrorQuestion::getLastErrorAt);

        Page<ErrorQuestion> page = errorQuestionMapper.selectPage(Page.of(current, size), wrapper);
        List<ErrorQuestion> records = page.getRecords();

        List<Long> questionIds = records.stream()
                .map(ErrorQuestion::getQuestionId)
                .filter(id -> id != null)
                .collect(Collectors.toList());

        if (!questionIds.isEmpty()) {
            Map<Long, Question> questionMap = questionService.list(null, examType).stream()
                    .collect(Collectors.toMap(Question::getId, q -> q));
            records.forEach(eq -> {
                if (eq.getQuestionId() != null) {
                    eq.setQuestion(questionMap.get(eq.getQuestionId()));
                }
            });
        }

        return PageResult.of(records, page.getTotal(), current, size);
    }

    public List<ErrorQuestion> listByUserId(Long userId) {
        LambdaQueryWrapper<ErrorQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorQuestion::getUserId, userId);
        wrapper.orderByDesc(ErrorQuestion::getLastErrorAt);
        List<ErrorQuestion> list = errorQuestionMapper.selectList(wrapper);

        List<Long> questionIds = list.stream()
                .map(ErrorQuestion::getQuestionId)
                .filter(id -> id != null)
                .collect(Collectors.toList());

        if (!questionIds.isEmpty()) {
            Map<Long, Question> questionMap = questionService.list(null, null).stream()
                    .collect(Collectors.toMap(Question::getId, q -> q));
            list.forEach(eq -> {
                if (eq.getQuestionId() != null) {
                    eq.setQuestion(questionMap.get(eq.getQuestionId()));
                }
            });
        }
        return list;
    }

    public long countByType(String type) {
        LambdaQueryWrapper<ErrorQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorQuestion::getUserId, 1L);
        return errorQuestionMapper.selectCount(wrapper);
    }

    public ErrorQuestion addToErrorBook(Long questionId, String userAnswer, String correctAnswer, String errorType) {
        LambdaQueryWrapper<ErrorQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorQuestion::getUserId, 1L);
        wrapper.eq(ErrorQuestion::getQuestionId, questionId);
        ErrorQuestion existing = errorQuestionMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setErrorCount(existing.getErrorCount() + 1);
            existing.setLastErrorAt(LocalDate.now());
            existing.setUserAnswer(userAnswer);
            errorQuestionMapper.updateById(existing);
            return existing;
        }

        ErrorQuestion eq = new ErrorQuestion();
        eq.setUserId(1L);
        eq.setQuestionId(questionId);
        eq.setUserAnswer(userAnswer);
        eq.setCorrectAnswer(correctAnswer);
        eq.setErrorCount(1);
        eq.setErrorType(errorType);
        eq.setLastErrorAt(LocalDate.now());
        errorQuestionMapper.insert(eq);
        return eq;
    }

    public void remove(Long id) {
        errorQuestionMapper.deleteById(id);
    }

    public Map<String, Long> getCategoryStats() {
        List<ErrorQuestion> all = listByUserId(1L);
        return all.stream()
                .filter(eq -> eq.getQuestion() != null)
                .collect(Collectors.groupingBy(
                        eq -> {
                            String cat = eq.getQuestion().getCategory();
                            return cat != null ? cat : "其他";
                        },
                        Collectors.counting()
                ));
    }
}
