package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cet.correct.common.PageResult;
import com.cet.correct.entity.*;
import com.cet.correct.mapper.*;
import com.cet.correct.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionBankService {
    private final ExamQuestionMapper examQuestionMapper;
    private final QuestionEssayMapper essayMapper;
    private final QuestionTranslationMapper translationMapper;
    private final QuestionListeningMapper listeningMapper;
    private final QuestionReadingMapper readingMapper;
    private final ReadingMaterialMapper materialMapper;

    public QuestionVO getById(Long id) {
        ExamQuestion q = examQuestionMapper.selectById(id);
        if (q == null) return null;
        return buildVO(q);
    }

    public QuestionVO save(QuestionVO vo) {
        ExamQuestion q;
        if (vo.getId() == null) {
            q = new ExamQuestion();
            copyFromVO(vo, q);
            examQuestionMapper.insert(q);
            vo.setId(q.getId());
        } else {
            q = examQuestionMapper.selectById(vo.getId());
            if (q == null) q = new ExamQuestion();
            copyFromVO(vo, q);
            examQuestionMapper.updateById(q);
        }
        return buildVO(q);
    }

    public void delete(Long id) {
        examQuestionMapper.deleteById(id);
    }

    public PageResult<QuestionVO> page(Long current, Long size, String type,
                                       String category, Integer examType, Integer difficulty,
                                       Integer status, String keyword) {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.apply("question_type IN ({0})", typeInClause(type));
        }
        wrapper.orderByDesc(ExamQuestion::getCreatedAt);
        Page<ExamQuestion> page = examQuestionMapper.selectPage(Page.of(current, size), wrapper);
        List<QuestionVO> vos = page.getRecords().stream().map(this::buildVO).collect(Collectors.toList());
        return PageResult.of(vos, page.getTotal(), current, size);
    }

    public List<QuestionVO> list(String type, Integer examType) {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) wrapper.apply("question_type IN ({0})", typeInClause(type));
        wrapper.orderByDesc(ExamQuestion::getCreatedAt);
        return examQuestionMapper.selectList(wrapper).stream().map(this::buildVO).collect(Collectors.toList());
    }

    public List<QuestionVO> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return examQuestionMapper.selectBatchIds(ids).stream().map(this::buildVO).collect(Collectors.toList());
    }

    public List<QuestionVO> getMyUploaded(Long userId) {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ExamQuestion::getCreatedAt);
        return examQuestionMapper.selectList(wrapper).stream().limit(10).map(this::buildVO).collect(Collectors.toList());
    }

    public PageResult<QuestionVO> composeQuestionPage(Long current, Long size,
                                                       Integer examType,
                                                       List<String> categories,
                                                       String difficultyLevel,
                                                       String knowledgeTag,
                                                       String keyword) {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        if (categories != null && !categories.isEmpty()) {
            wrapper.in(ExamQuestion::getQuestionType, categories);
        }
        if (difficultyLevel != null && !difficultyLevel.isEmpty()) {
            BigDecimal low, high;
            switch (difficultyLevel) {
                case "easy":
                    low = BigDecimal.ZERO; high = new BigDecimal("0.35");
                    wrapper.between(ExamQuestion::getDifficultyCoef, low, high);
                    break;
                case "hard":
                    low = new BigDecimal("0.65"); high = BigDecimal.ONE;
                    wrapper.between(ExamQuestion::getDifficultyCoef, low, high);
                    break;
                default:
                    low = new BigDecimal("0.35"); high = new BigDecimal("0.65");
                    wrapper.between(ExamQuestion::getDifficultyCoef, low, high);
            }
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(ExamQuestion::getAnalysisText, keyword.trim())
                    .or().like(ExamQuestion::getStandardAnswer, keyword.trim());
        }
        wrapper.orderByDesc(ExamQuestion::getCreatedAt);
        Page<ExamQuestion> page = examQuestionMapper.selectPage(Page.of(current, size), wrapper);
        List<QuestionVO> vos = page.getRecords().stream().map(this::buildVO).collect(Collectors.toList());
        return PageResult.of(vos, page.getTotal(), current, size);
    }

    public long countTotal(Integer examType) {
        return examQuestionMapper.selectCount(new LambdaQueryWrapper<>());
    }

    private void copyFromVO(QuestionVO vo, ExamQuestion q) {
        q.setQuestionType(vo.getCategory() != null ? vo.getCategory() : vo.getType());
        q.setFullScore(vo.getScore() != null ? vo.getScore() : new BigDecimal("10"));
        q.setDifficultyCoef(vo.getDifficulty() != null ?
                BigDecimal.valueOf(vo.getDifficulty()).divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP)
                : new BigDecimal("0.5"));
        q.setAnalysisText(vo.getAnalysis());
        q.setStandardAnswer(vo.getAnswer());
        q.setIsPublic(1);
    }

    private List<String> typeInClause(String type) {
        Map<String, List<String>> map = new HashMap<>();
        map.put("reading", Arrays.asList("仔细阅读", "信息匹配", "选词填空"));
        map.put("listening", Collections.singletonList("听力"));
        map.put("translation", Collections.singletonList("翻译"));
        map.put("essay", Collections.singletonList("作文"));
        map.put("info_matching", Collections.singletonList("信息匹配"));
        map.put("cloze", Collections.singletonList("选词填空"));
        return map.getOrDefault(type, Collections.singletonList(type));
    }

    public QuestionVO buildVO(ExamQuestion q) {
        QuestionVO vo = new QuestionVO();
        vo.setId(q.getId());
        vo.setAnswer(q.getStandardAnswer());
        vo.setAnalysis(q.getAnalysisText());
        vo.setScore(q.getFullScore());
        vo.setSource("2024年12月六级真题");
        vo.setStatus(1);
        vo.setUserId(1L);
        vo.setExamType(2);

        String qt = q.getQuestionType();
        if (qt == null) qt = "";
        switch (qt) {
            case "作文":
                vo.setType("essay");
                vo.setCategory("作文");
                fillEssay(vo, q.getId());
                break;
            case "翻译":
                vo.setType("translation");
                vo.setCategory("翻译");
                fillTranslation(vo, q.getId());
                break;
            case "听力":
                vo.setType("listening");
                vo.setCategory("听力理解");
                fillListening(vo, q.getId());
                break;
            case "仔细阅读":
                vo.setType("reading");
                vo.setCategory("仔细阅读");
                fillReading(vo, q.getId());
                break;
            case "信息匹配":
                vo.setType("info_matching");
                vo.setCategory("信息匹配");
                fillReading(vo, q.getId());
                break;
            case "选词填空":
                vo.setType("cloze");
                vo.setCategory("选词填空");
                fillReading(vo, q.getId());
                break;
            default:
                vo.setType("reading");
                vo.setCategory(qt);
                vo.setTitle("题目");
                vo.setContent("");
        }
        vo.setDifficulty(q.getDifficultyCoef() == null ? 2 :
                q.getDifficultyCoef().compareTo(new BigDecimal("0.35")) < 0 ? 1 :
                        q.getDifficultyCoef().compareTo(new BigDecimal("0.65")) > 0 ? 3 : 2);
        return vo;
    }

    private void fillEssay(QuestionVO vo, Long qid) {
        QuestionEssay e = essayMapper.selectById(qid);
        if (e != null) {
            vo.setTitle(e.getTheme() != null ? e.getTheme() + " - 作文写作" : "作文题目");
            vo.setContent(e.getStem() != null ? e.getStem() : "");
        } else {
            vo.setTitle("作文写作");
            vo.setContent("");
        }
    }

    private void fillTranslation(QuestionVO vo, Long qid) {
        QuestionTranslation t = translationMapper.selectById(qid);
        if (t != null) {
            vo.setTitle(t.getTheme() != null ? t.getTheme() + "翻译" : "中译英段落翻译");
            vo.setContent(t.getStem() != null ? t.getStem() : "");
        } else {
            vo.setTitle("段落翻译");
            vo.setContent("");
        }
    }

    private void fillListening(QuestionVO vo, Long qid) {
        QuestionListening l = listeningMapper.selectById(qid);
        if (l != null) {
            vo.setTitle(l.getStem() != null ? l.getStem() : "听力题目");
            vo.setOptions(l.getOptions());
            vo.setContent("[听力音频内容 - 请播放音频作答]");
        }
    }

    private void fillReading(QuestionVO vo, Long qid) {
        QuestionReading r = readingMapper.selectById(qid);
        if (r != null) {
            vo.setTitle(r.getStem() != null ? r.getStem() : "阅读题目");
            vo.setOptions(r.getOptions());
            if (r.getMaterialId() != null) {
                ReadingMaterial m = materialMapper.selectById(r.getMaterialId());
                if (m != null) vo.setContent(m.getContent());
            }
        }
    }
}
