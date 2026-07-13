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
    private final AiChatService aiChatService;
    private static final Long DEFAULT_USER_ID = 1L;

    public PageResult<MistakeVO> page(Long current, Long size, String category, Integer examType,
                                      Integer errorCount, String keyword, String activeCategory) {
        LambdaQueryWrapper<MistakeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MistakeRecord::getUserId, DEFAULT_USER_ID);
        if (errorCount != null && errorCount > 0) {
            if (errorCount == 3) wrapper.ge(MistakeRecord::getWrongCount, 3);
            else wrapper.eq(MistakeRecord::getWrongCount, errorCount);
        }
        wrapper.orderByDesc(MistakeRecord::getLastWrongTime);
        List<MistakeVO> all = toVOList(mistakeRecordMapper.selectList(wrapper));
        List<MistakeVO> filtered = all.stream().filter(vo -> {
            if (activeCategory != null && !activeCategory.isEmpty() && !"all".equals(activeCategory)) {
                String cat = vo.getQuestion() != null && vo.getQuestion().getCategory() != null
                        ? vo.getQuestion().getCategory() : (vo.getCategory() != null ? vo.getCategory() : "其他");
                int ec = vo.getErrorCount() != null ? vo.getErrorCount() : 0;
                boolean essayMatch = "作文".equals(cat);
                boolean translationMatch = "翻译".equals(cat);
                switch (activeCategory) {
                    case "objective":
                        if (essayMatch || translationMatch) return false;
                        break;
                    case "essay":
                        if (!essayMatch) return false;
                        break;
                    case "translation":
                        if (!translationMatch) return false;
                        break;
                    case "frequent":
                        if (ec < 3) return false;
                        break;
                    default:
                        break;
                }
            }
            if (category != null && !category.isEmpty()) {
                String qcat = vo.getQuestion() != null && vo.getQuestion().getCategory() != null
                        ? vo.getQuestion().getCategory() : vo.getCategory();
                if (qcat == null || !qcat.contains(category)) return false;
            }
            if (examType != null) {
                Integer et = vo.getQuestion() != null ? vo.getQuestion().getExamType() : vo.getExamType();
                if (et == null) et = 2;
                if (!examType.equals(et)) return false;
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = keyword.trim().toLowerCase(Locale.ROOT);
                String t = vo.getQuestion() != null ? vo.getQuestion().getTitle() : "";
                if (t == null) t = "";
                String c = vo.getQuestion() != null ? vo.getQuestion().getContent() : "";
                if (c == null) c = "";
                String a = vo.getQuestion() != null ? vo.getQuestion().getAnalysis() : "";
                if (a == null) a = "";
                String et = vo.getErrorType() == null ? "" : vo.getErrorType();
                String src = vo.getSource() == null ? "" : vo.getSource();
                String bag = (t + " " + c + " " + a + " " + et + " " + src).toLowerCase(Locale.ROOT);
                if (!bag.contains(kw)) return false;
            }
            return true;
        }).collect(Collectors.toList());
        long total = filtered.size();
        int from = (int) Math.max(0, (current - 1) * size);
        int to = (int) Math.min(filtered.size(), from + size);
        List<MistakeVO> pageRecords = from >= filtered.size()
                ? Collections.emptyList()
                : filtered.subList(from, to);
        return PageResult.of(pageRecords, total, current, size);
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
        QuestionVO q = questionBankService.getById(questionId);
        if (exist != null) {
            exist.setWrongCount(exist.getWrongCount() + 1);
            exist.setLastWrongTime(LocalDateTime.now());
            if (userAnswer != null && !userAnswer.isEmpty()) exist.setUserAnswer(userAnswer);
            if (correctAnswer != null && !correctAnswer.isEmpty()) exist.setCorrectAnswer(correctAnswer);
            if (errorType != null && !errorType.isEmpty()) exist.setErrorType(errorType);
            if (q != null) {
                if (q.getExamType() != null) exist.setExamType(q.getExamType());
                if (q.getCategory() != null && !q.getCategory().isEmpty()) exist.setCategory(q.getCategory());
                if (exist.getCorrectAnswer() == null || exist.getCorrectAnswer().isEmpty()) {
                    exist.setCorrectAnswer(q.getAnswer());
                }
            }
            mistakeRecordMapper.updateById(exist);
        } else {
            exist = new MistakeRecord();
            exist.setUserId(DEFAULT_USER_ID);
            exist.setQuestionId(questionId);
            exist.setWrongCount(1);
            exist.setLastWrongTime(LocalDateTime.now());
            exist.setUserAnswer(userAnswer);
            exist.setCorrectAnswer(correctAnswer);
            exist.setErrorType(errorType);
            if (q != null) {
                exist.setSource(q.getSource() != null && !q.getSource().isEmpty() ? q.getSource() : "智能批改系统");
                exist.setExamType(q.getExamType());
                exist.setCategory(q.getCategory());
                if ((exist.getCorrectAnswer() == null || exist.getCorrectAnswer().isEmpty()) && q.getAnswer() != null) {
                    exist.setCorrectAnswer(q.getAnswer());
                }
            } else {
                exist.setSource("练习作答");
                exist.setExamType(2);
            }
            mistakeRecordMapper.insert(exist);
        }
        MistakeVO vo = toVO(exist);
        return vo;
    }

    public void remove(Long id) {
        mistakeRecordMapper.deleteById(id);
    }

    public Map<String, Long> getCategoryStats() {
        Map<String, Long> result = new LinkedHashMap<>();
        List<MistakeVO> all = listByUserId(DEFAULT_USER_ID);
        long total = all.size();
        long objective = 0, essay = 0, translation = 0, frequent = 0;
        for (MistakeVO vo : all) {
            String cat = vo.getQuestion() != null && vo.getQuestion().getCategory() != null
                    ? vo.getQuestion().getCategory() : (vo.getCategory() != null ? vo.getCategory() : "其他");
            int ec = vo.getErrorCount() != null ? vo.getErrorCount() : 0;
            boolean essayMatch = "作文".equals(cat);
            boolean translationMatch = "翻译".equals(cat);
            if (essayMatch) essay++;
            else if (translationMatch) translation++;
            else objective++;
            if (ec >= 3) frequent++;
        }
        result.put("all", total);
        result.put("objective", objective);
        result.put("essay", essay);
        result.put("translation", translation);
        result.put("frequent", frequent);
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
                    if (vo.getCategory() == null || vo.getCategory().isEmpty()) vo.setCategory(q.getCategory());
                    if (vo.getExamType() == null) vo.setExamType(q.getExamType());
                    if (vo.getCorrectAnswer() == null || vo.getCorrectAnswer().isEmpty()) vo.setCorrectAnswer(q.getAnswer());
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
        vo.setErrorCount(r.getWrongCount() != null ? r.getWrongCount() : 1);
        vo.setSource(r.getSource());
        vo.setExamType(r.getExamType());
        vo.setCategory(r.getCategory());
        vo.setUserAnswer(r.getUserAnswer());
        vo.setCorrectAnswer(r.getCorrectAnswer());
        vo.setErrorType(r.getErrorType());
        vo.setScoreGot(BigDecimal.ZERO);
        vo.setScoreTotal(new BigDecimal("15"));
        if (r.getLastWrongTime() != null) vo.setLastErrorAt(r.getLastWrongTime().toLocalDate());
        else vo.setLastErrorAt(LocalDate.now());
        QuestionVO q = questionBankService.getById(r.getQuestionId());
        if (q != null) {
            if (vo.getCorrectAnswer() == null || vo.getCorrectAnswer().isEmpty()) vo.setCorrectAnswer(q.getAnswer());
            vo.setScoreTotal(q.getScore() != null ? q.getScore() : vo.getScoreTotal());
            if (vo.getCategory() == null || vo.getCategory().isEmpty()) vo.setCategory(q.getCategory());
            if (vo.getExamType() == null) vo.setExamType(q.getExamType());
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
        if (record == null) return buildMistakeDetail(null, null);
        QuestionVO q = questionBankService.getById(record.getQuestionId());
        return buildMistakeDetail(record, q);
    }

    private static List<String> parseOptions(String options) {
        if (options == null || options.trim().isEmpty()) return Collections.emptyList();
        String raw = options.trim();
        List<String> result = new ArrayList<>();
        if (raw.contains("A.") || raw.contains("A)") || raw.matches("(?s).*\\bA\\s*[.、:：)）].*")) {
            for (char ch = 'A'; ch <= 'Z'; ch++) {
                String regex = "(?s).*?\\b" + ch + "\\s*[.、:：)）]\\s*(.+?)(?=\\s*\\b[A-Z]\\s*[.、:：)）]|\\Z)";
                java.util.regex.Pattern p = java.util.regex.Pattern.compile(regex);
                java.util.regex.Matcher m = p.matcher(raw);
                if (m.find()) {
                    String opt = m.group(1).trim().replaceAll("\\s+", " ");
                    if (!opt.isEmpty()) result.add(ch + ". " + opt);
                }
            }
            if (!result.isEmpty()) return result;
        }
        String[] splits;
        if (raw.contains("\n")) splits = raw.split("\n");
        else if (raw.contains("||")) splits = raw.split("\\|\\|");
        else splits = raw.split(",");
        for (String s : splits) {
            String t = s.trim();
            if (!t.isEmpty()) result.add(t);
        }
        return result;
    }

    private static String firstNonEmpty(String a, String b, String c) {
        if (a != null && !a.trim().isEmpty()) return a.trim();
        if (b != null && !b.trim().isEmpty()) return b.trim();
        return c != null ? c.trim() : "";
    }

    public RetryQuestionVO startRetry(Long mistakeId) {
        MistakeRecord record = mistakeRecordMapper.selectById(mistakeId);
        if (record == null) record = mistakeRecordMapper.selectOne(
                new LambdaQueryWrapper<MistakeRecord>()
                        .eq(MistakeRecord::getUserId, DEFAULT_USER_ID)
                        .orderByDesc(MistakeRecord::getLastWrongTime)
                        .last("LIMIT 1"));
        QuestionVO q = record != null ? questionBankService.getById(record.getQuestionId()) : null;
        RetryQuestionVO vo = new RetryQuestionVO();
        vo.setMistakeId(record != null ? record.getId() : 1L);
        vo.setQuestionId(record != null ? record.getQuestionId() : 101L);
        String cat = q != null && q.getCategory() != null ? q.getCategory() : "阅读";
        vo.setTaskTitle(cat + "专项重做");
        vo.setTaskSubtitle(q != null && q.getSource() != null ? q.getSource() : "Section B 长篇阅读");
        vo.setCurrentIndex(1);
        vo.setTotalCount(10);
        vo.setProgress(10);
        if (q != null) {
            vo.setPassageTitle(firstNonEmpty(q.getTitle(), cat + " Passage", cat + " Passage"));
            vo.setPassageContent(firstNonEmpty(q.getContent(), q.getTitle(), cat));
            List<String> opts = parseOptions(q.getOptions());
            if (!opts.isEmpty()) vo.setOptions(opts);
            else vo.setOptions(List.of("A. Option 1", "B. Option 2", "C. Option 3", "D. Option 4"));
            vo.setQuestionStem(firstNonEmpty(q.getTitle(), q.getContent(), cat));
            vo.setCorrectAnswer(firstNonEmpty(q.getAnswer(), "B", "B"));
            RetryQuestionVO.VocabHint v1 = new RetryQuestionVO.VocabHint();
            v1.setPhrase("核心术语提示");
            v1.setMeaning(cat);
            vo.setVocabHints(List.of(v1));
        } else {
            vo.setPassageTitle("Reading Passage");
            vo.setPassageContent("Artificial intelligence has developed rapidly in recent years.");
            vo.setOptions(List.of("A. AI will replace humans completely.", "B. AI can improve work efficiency.", "C. AI is only used in laboratories.", "D. AI has no impact on society."));
            vo.setQuestionStem("According to the passage, what can we learn about AI?");
            vo.setCorrectAnswer("B");
        }
        vo.setOriginalUserAnswer(record != null && record.getUserAnswer() != null ? record.getUserAnswer() : "A");
        vo.setSubmitted(false);
        vo.setRetryUserAnswer(null);
        return vo;
    }

    public RetrySubmitVO submitRetry(Long mistakeId, String userAnswer) {
        RetrySubmitVO vo = new RetrySubmitVO();
        vo.setMistakeId(mistakeId);
        vo.setUserAnswer(userAnswer);
        MistakeRecord record = mistakeRecordMapper.selectById(mistakeId);
        QuestionVO q = record != null ? questionBankService.getById(record.getQuestionId()) : null;
        String trueAns = firstNonEmpty(q != null ? q.getAnswer() : null, "B", "B");
        vo.setCorrectAnswer(trueAns);
        boolean correct = trueAns.equalsIgnoreCase(userAnswer != null ? userAnswer.trim() : "");
        vo.setCorrect(correct);
        vo.setScoreGain(correct ? new BigDecimal("3.5") : BigDecimal.ZERO);
        if (correct) {
            vo.setMasteryLevel("⭐⭐⭐⭐☆");
            vo.setAbilityGain(5);
            vo.setAiSuggestion("作答正确！已按该错题同类考点给出训练建议：" +
                    (q != null && q.getCategory() != null ? "【" + q.getCategory() + "】" : "") +
                    "建议整理同主题错题 10 道，2-3 天后复盘重做。");
            vo.setRemovedFromBook(true);
            if (record != null) {
                if (record.getWrongCount() <= 1) mistakeRecordMapper.deleteById(mistakeId);
                else {
                    record.setWrongCount(Math.max(0, record.getWrongCount() - 1));
                    mistakeRecordMapper.updateById(record);
                }
            }
        } else {
            vo.setMasteryLevel("⭐⭐☆☆☆");
            vo.setAbilityGain(1);
            vo.setAiSuggestion("作答错误，正确答案 " + trueAns + "。建议再仔细阅读 AI 解析中对长难句、生词和错因的拆解，20 分钟后再重做本题。");
            vo.setRemovedFromBook(false);
            if (mistakeId != null) {
                addToErrorBook(mistakeId, userAnswer, trueAns, "错题重做再次错误");
            }
        }
        return vo;
    }

    private MistakeDetailVO buildMistakeDetail(MistakeRecord record, QuestionVO q) {
        MistakeDetailVO vo = new MistakeDetailVO();
        vo.setId(record != null ? record.getId() : 1L);
        vo.setMistakeId(record != null ? record.getId() : 1L);
        vo.setQuestionId(record != null ? record.getQuestionId() : 101L);
        vo.setLastErrorDate(record != null && record.getLastWrongTime() != null
                ? record.getLastWrongTime().toLocalDate() : LocalDate.now());
        vo.setSource(record != null && record.getSource() != null ? record.getSource()
                : (q != null && q.getSource() != null ? q.getSource() : "智能批改系统"));
        vo.setErrorCount(record != null && record.getWrongCount() != null ? record.getWrongCount() : 1);

        Integer examTypeCode = record != null && record.getExamType() != null ? record.getExamType()
                : (q != null && q.getExamType() != null ? q.getExamType() : 2);
        vo.setExamType(examTypeCode == 1 ? "CET-4 四级" : "CET-6 六级");
        String qType = q != null && q.getCategory() != null && !q.getCategory().isEmpty() ? q.getCategory()
                : (record != null && record.getCategory() != null ? record.getCategory() : "客观题");
        vo.setQuestionType(qType);

        vo.setOcrStatus(q != null ? "识别完成" : "OCR未识别，请联系管理员");
        if (q != null) {
            if (qType.contains("作文")) {
                vo.setPassageTitle("作文题目（" + firstNonEmpty(q.getTitle(), "CET真题", "CET真题") + "）");
                vo.setPassageContent(firstNonEmpty(q.getContent(),
                        firstNonEmpty(q.getTitle(), "请写一篇关于…的作文", "请写一篇关于…的作文"),
                        "请写一篇关于…的作文"));
                vo.setQuestionStem(firstNonEmpty(q.getTitle(),
                        "作文要求：字数不少于150词，结构清晰，观点明确。",
                        "作文要求：字数不少于150词，结构清晰，观点明确。"));
            } else if (qType.contains("翻译")) {
                vo.setPassageTitle("翻译原文（" + firstNonEmpty(q.getTitle(), "CET真题", "CET真题") + "）");
                vo.setPassageContent(firstNonEmpty(q.getContent(),
                        firstNonEmpty(q.getTitle(), "（无）", "（无）"), "（无）"));
                vo.setQuestionStem(firstNonEmpty(q.getTitle(),
                        "请将上述中文段落翻译成英文。", "请将上述中文段落翻译成英文。"));
            } else {
                vo.setPassageTitle(firstNonEmpty(q.getTitle(), qType + " Passage", qType + " Passage"));
                vo.setPassageContent(firstNonEmpty(q.getContent(), "", ""));
                vo.setQuestionStem(firstNonEmpty(q.getTitle(), firstNonEmpty(q.getContent(), "", ""), ""));
            }
            List<String> opts = parseOptions(q.getOptions());
            if (!opts.isEmpty()) vo.setOptions(opts);
            else if (q.getContent() != null && q.getContent().contains("A. ") && q.getContent().contains("B. ")) {
                List<String> opts2 = new ArrayList<>();
                for (char ch = 'A'; ch <= 'D'; ch++) {
                    String regex = "(?s).*?\\b" + ch + "\\.\\s*(.+?)(?=\\s*(?:[A-D]\\.|\\Z))";
                    java.util.regex.Pattern p = java.util.regex.Pattern.compile(regex);
                    java.util.regex.Matcher m = p.matcher(q.getContent());
                    if (m.find()) opts2.add(ch + ". " + m.group(1).trim());
                }
                vo.setOptions(opts2);
            } else vo.setOptions(Collections.emptyList());
        } else {
            vo.setPassageTitle("（题目信息未找到）");
            vo.setPassageContent("题库中暂无该题内容，请检查 question_id 是否有效或是否已从题库删除。");
            vo.setQuestionStem(record != null && record.getQuestionId() != null
                    ? "Question #" + record.getQuestionId() : "");
            vo.setOptions(Collections.emptyList());
        }

        String userAns = record != null ? record.getUserAnswer() : null;
        String correctAns = (record != null && record.getCorrectAnswer() != null && !record.getCorrectAnswer().isEmpty())
                ? record.getCorrectAnswer()
                : (q != null ? q.getAnswer() : "");
        vo.setUserAnswer(firstNonEmpty(userAns, "(未作答)", "(未作答)"));
        vo.setCorrectAnswer(firstNonEmpty(correctAns, "(标准答案缺失)", "(标准答案缺失)"));

        AiChatService.MistakeDetailAnalysis analysis = aiChatService.analyzeMistake(q,
                userAns != null ? userAns : "",
                correctAns != null ? correctAns : "");
        vo.setErrorType(record != null && record.getErrorType() != null && !record.getErrorType().isEmpty()
                ? record.getErrorType() : analysis.getErrorType());
        vo.setErrorReason(analysis.getErrorReason());
        vo.setUserFocus(analysis.getUserFocus());
        vo.setPassageFocus(analysis.getPassageFocus());
        vo.setLongSentence(analysis.getLongSentence());
        vo.setLongSentenceAnalysis(analysis.getLongSentenceAnalysis());
        vo.setLongSentenceCore(analysis.getLongSentenceCore());
        vo.setVocabList(analysis.getVocabList());
        vo.setSuggestion(analysis.getSuggestion());
        vo.setAbilities(Collections.emptyList());
        return vo;
    }
}
