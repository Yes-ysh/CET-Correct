package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cet.correct.common.PageResult;
import com.cet.correct.entity.MistakeRecord;
import com.cet.correct.mapper.MistakeRecordMapper;
import com.cet.correct.vo.MistakeDetailVO;
import com.cet.correct.vo.MistakeVO;
import com.cet.correct.vo.QuestionVO;
import com.cet.correct.vo.RetryQuestionVO;
import com.cet.correct.vo.RetrySubmitVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MistakeService {
    private final MistakeRecordMapper mistakeRecordMapper;
    private final QuestionBankService questionBankService;
    private static final Long DEFAULT_USER_ID = 1L;

    public PageResult<MistakeVO> page(Long current, Long size, String category, Integer examType,
                                      Integer errorCount, String keyword) {
        LambdaQueryWrapper<MistakeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MistakeRecord::getUserId, DEFAULT_USER_ID);
        wrapper.orderByDesc(MistakeRecord::getLastWrongTime);
        Page<MistakeRecord> page = mistakeRecordMapper.selectPage(Page.of(current, size), wrapper);
        List<MistakeVO> vos = toVOList(page.getRecords());
        return PageResult.of(vos, page.getTotal(), current, size);
    }

    public List<MistakeVO> listByUserId(Long userId) {
        LambdaQueryWrapper<MistakeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MistakeRecord::getUserId, userId);
        wrapper.orderByDesc(MistakeRecord::getLastWrongTime);
        return toVOList(mistakeRecordMapper.selectList(wrapper));
    }

    public long countByType(String type) {
        return mistakeRecordMapper.selectCount(
                new LambdaQueryWrapper<MistakeRecord>().eq(MistakeRecord::getUserId, DEFAULT_USER_ID));
    }

    public MistakeVO addToErrorBook(Long questionId, String userAnswer, String correctAnswer, String errorType) {
        LambdaQueryWrapper<MistakeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MistakeRecord::getUserId, DEFAULT_USER_ID).eq(MistakeRecord::getQuestionId, questionId);
        MistakeRecord exist = mistakeRecordMapper.selectOne(wrapper);
        if (exist != null) {
            exist.setWrongCount(exist.getWrongCount() + 1);
            exist.setLastWrongTime(LocalDateTime.now());
            mistakeRecordMapper.updateById(exist);
        } else {
            exist = new MistakeRecord();
            exist.setUserId(DEFAULT_USER_ID);
            exist.setQuestionId(questionId);
            exist.setWrongCount(1);
            exist.setLastWrongTime(LocalDateTime.now());
            if (errorType != null) {
                QuestionVO q = questionBankService.getById(questionId);
                exist.setSource(q != null && q.getSource() != null ? q.getSource() : "智能批改系统");
            } else {
                exist.setSource("练习作答");
            }
            mistakeRecordMapper.insert(exist);
        }
        MistakeVO vo = toVO(exist);
        vo.setUserAnswer(userAnswer);
        vo.setCorrectAnswer(correctAnswer);
        vo.setErrorType(errorType);
        return vo;
    }

    public void remove(Long id) {
        mistakeRecordMapper.deleteById(id);
    }

    public Map<String, Long> getCategoryStats() {
        Map<String, Long> result = new LinkedHashMap<>();
        List<MistakeVO> all = listByUserId(DEFAULT_USER_ID);
        for (MistakeVO vo : all) {
            String cat = vo.getQuestion() != null && vo.getQuestion().getCategory() != null
                    ? vo.getQuestion().getCategory() : "其他";
            result.merge(cat, 1L, Long::sum);
        }
        return result;
    }

    private List<MistakeVO> toVOList(List<MistakeRecord> records) {
        List<Long> qids = records.stream()
                .map(MistakeRecord::getQuestionId).filter(Objects::nonNull).toList();
        Map<Long, QuestionVO> qmap = new HashMap<>();
        if (!qids.isEmpty()) {
            qmap = questionBankService.listByIds(qids).stream()
                    .collect(Collectors.toMap(QuestionVO::getId, q -> q, (a, b) -> a));
        }
        Map<Long, QuestionVO> finalQmap = qmap;
        return records.stream().map(r -> {
            MistakeVO vo = toVO(r);
            if (vo.getQuestionId() != null) {
                QuestionVO q = finalQmap.get(vo.getQuestionId());
                vo.setQuestion(q);
                if (q != null) {
                    if (vo.getCorrectAnswer() == null) vo.setCorrectAnswer(q.getAnswer());
                    if (vo.getScoreTotal() == null || BigDecimal.ZERO.equals(vo.getScoreTotal())) {
                        vo.setScoreTotal(q.getScore() != null ? q.getScore() : new BigDecimal("15"));
                    }
                }
            }
            return vo;
        }).toList();
    }

    private MistakeVO toVO(MistakeRecord r) {
        MistakeVO vo = new MistakeVO();
        vo.setId(r.getId());
        vo.setUserId(r.getUserId());
        vo.setQuestionId(r.getQuestionId());
        vo.setErrorCount(r.getWrongCount());
        vo.setSource(r.getSource());
        vo.setScoreGot(BigDecimal.ZERO);
        vo.setScoreTotal(new BigDecimal("15"));
        if (r.getLastWrongTime() != null) vo.setLastErrorAt(r.getLastWrongTime().toLocalDate());
        else vo.setLastErrorAt(LocalDate.now());
        QuestionVO q = questionBankService.getById(r.getQuestionId());
        if (q != null) {
            if (vo.getCorrectAnswer() == null) vo.setCorrectAnswer(q.getAnswer());
            vo.setScoreTotal(q.getScore() != null ? q.getScore() : vo.getScoreTotal());
        }
        return vo;
    }

    public MistakeDetailVO getMistakeDetail(Long mistakeId) {
        MistakeRecord record = mistakeRecordMapper.selectById(mistakeId);
        if (record == null) record = mistakeRecordMapper.selectOne(
                new LambdaQueryWrapper<MistakeRecord>()
                        .eq(MistakeRecord::getUserId, DEFAULT_USER_ID)
                        .orderByDesc(MistakeRecord::getLastWrongTime)
                        .last("LIMIT 1"));
        if (record == null) return buildDefaultDetail(null);
        return buildDefaultDetail(record);
    }

    public RetryQuestionVO startRetry(Long mistakeId) {
        MistakeRecord record = mistakeRecordMapper.selectById(mistakeId);
        if (record == null) record = mistakeRecordMapper.selectOne(
                new LambdaQueryWrapper<MistakeRecord>()
                        .eq(MistakeRecord::getUserId, DEFAULT_USER_ID)
                        .orderByDesc(MistakeRecord::getLastWrongTime)
                        .last("LIMIT 1"));
        RetryQuestionVO vo = new RetryQuestionVO();
        vo.setMistakeId(record != null ? record.getId() : 1L);
        vo.setQuestionId(record != null ? record.getQuestionId() : 101L);
        vo.setTaskTitle("阅读专项重做");
        vo.setTaskSubtitle("Section B 长篇阅读");
        vo.setCurrentIndex(3);
        vo.setTotalCount(10);
        vo.setProgress(35);
        vo.setPassageTitle("Reading Passage");
        vo.setPassageContent("Artificial intelligence has developed rapidly in recent years.\n\nIt has improved the efficiency of many industries and changed the way people work.\n\nHowever, experts believe that AI should work together with humans.");
        RetryQuestionVO.VocabHint v1 = new RetryQuestionVO.VocabHint();
        v1.setPhrase("efficiency");
        v1.setMeaning("n. 效率");
        RetryQuestionVO.VocabHint v2 = new RetryQuestionVO.VocabHint();
        v2.setPhrase("experts believe");
        v2.setMeaning("专家观点信号词");
        vo.setVocabHints(List.of(v1, v2));
        vo.setQuestionStem("According to the passage, what can we learn about AI?");
        vo.setOptions(List.of(
                "A. AI will replace humans completely.",
                "B. AI can improve work efficiency.",
                "C. AI is only used in laboratories.",
                "D. AI has no impact on society."
        ));
        vo.setCorrectAnswer("B");
        vo.setOriginalUserAnswer(record != null ? "A" : "A");
        vo.setSubmitted(false);
        vo.setRetryUserAnswer(null);
        return vo;
    }

    public RetrySubmitVO submitRetry(Long mistakeId, String userAnswer) {
        RetrySubmitVO vo = new RetrySubmitVO();
        vo.setMistakeId(mistakeId);
        vo.setUserAnswer(userAnswer);
        vo.setCorrectAnswer("B");
        boolean correct = "B".equalsIgnoreCase(userAnswer != null ? userAnswer.trim() : "");
        vo.setCorrect(correct);
        vo.setScoreGain(correct ? new BigDecimal("3.5") : BigDecimal.ZERO);
        if (correct) {
            vo.setMasteryLevel("⭐⭐⭐⭐☆");
            vo.setAbilityGain(5);
            vo.setAiSuggestion("你已经掌握主旨定位方法，建议继续训练新闻类阅读文章。");
            vo.setRemovedFromBook(true);
            MistakeRecord record = mistakeRecordMapper.selectById(mistakeId);
            if (record != null && record.getWrongCount() <= 1) {
                mistakeRecordMapper.deleteById(mistakeId);
            } else if (record != null) {
                record.setWrongCount(Math.max(0, record.getWrongCount() - 1));
                mistakeRecordMapper.updateById(record);
            }
        } else {
            vo.setMasteryLevel("⭐⭐☆☆☆");
            vo.setAbilityGain(1);
            vo.setAiSuggestion("主旨理解仍有偏差，建议先阅读首段首句与各段转折句后再看选项。");
            vo.setRemovedFromBook(false);
            if (mistakeId != null) {
                addToErrorBook(mistakeId, userAnswer, "B", "错题重做再次错误");
            }
        }
        return vo;
    }

    private MistakeDetailVO buildDefaultDetail(MistakeRecord record) {
        MistakeDetailVO vo = new MistakeDetailVO();
        vo.setId(record != null ? record.getId() : 1L);
        vo.setMistakeId(record != null ? record.getId() : 1L);
        vo.setQuestionId(record != null ? record.getQuestionId() : 101L);
        vo.setExamType("CET-6 阅读理解");
        vo.setQuestionType("Section B 长篇阅读");
        vo.setErrorCount(record != null ? record.getWrongCount() : 2);
        int stars = 5 - Math.min(4, Math.max(1, vo.getErrorCount()));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < stars ? "⭐" : "☆");
        vo.setMasteryLevel(sb.toString());
        vo.setLastErrorDate(record != null && record.getLastWrongTime() != null
                ? record.getLastWrongTime().toLocalDate() : LocalDate.of(2025, 5, 26));
        vo.setSource(record != null && record.getSource() != null ? record.getSource() : "拍照批改系统");
        vo.setOcrStatus("识别完成");
        vo.setPassageTitle("Passage 3");
        vo.setPassageContent("Artificial intelligence has developed rapidly in recent years.\n\nAccording to the passage, what can we learn about AI?");
        vo.setQuestionStem("According to the passage, what can we learn about AI?");
        vo.setOptions(List.of(
                "A. AI will replace humans completely.",
                "B. AI can improve work efficiency.",
                "C. AI is only used in laboratories.",
                "D. AI has no impact on society."
        ));
        vo.setUserAnswer("A");
        vo.setCorrectAnswer("B");
        vo.setErrorType("主旨理解偏差");
        vo.setErrorReason("错误类型：主旨理解偏差");
        vo.setUserFocus("replace humans");
        vo.setPassageFocus("improve efficiency");
        vo.setLongSentence("Although artificial intelligence has developed rapidly,");
        vo.setLongSentenceAnalysis("although：表示让步关系");
        vo.setLongSentenceCore("AI has developed rapidly");
        MistakeDetailVO.VocabItem w1 = new MistakeDetailVO.VocabItem();
        w1.setWord("efficiency");
        w1.setPos("n.");
        w1.setMeaning("效率");
        MistakeDetailVO.VocabItem w2 = new MistakeDetailVO.VocabItem();
        w2.setWord("efficient");
        w2.setPos("adj.");
        w2.setMeaning("高效的");
        vo.setVocabList(List.of(w1, w2));
        MistakeDetailVO.AbilityDimension a1 = new MistakeDetailVO.AbilityDimension();
        a1.setName("阅读理解");
        a1.setScore(80);
        MistakeDetailVO.AbilityDimension a2 = new MistakeDetailVO.AbilityDimension();
        a2.setName("词汇量");
        a2.setScore(70);
        MistakeDetailVO.AbilityDimension a3 = new MistakeDetailVO.AbilityDimension();
        a3.setName("长难句");
        a3.setScore(55);
        MistakeDetailVO.AbilityDimension a4 = new MistakeDetailVO.AbilityDimension();
        a4.setName("写作表达");
        a4.setScore(60);
        vo.setAbilities(List.of(a1, a2, a3, a4));
        vo.setSuggestion("建议强化转折信号词训练，并对AI/环保/教育等高频话题做主题词汇总结。");
        return vo;
    }
}
