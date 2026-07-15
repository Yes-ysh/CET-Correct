package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cet.correct.common.PageResult;
import com.cet.correct.entity.*;
import com.cet.correct.mapper.*;
import com.cet.correct.vo.MatchKnowledgeVO;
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
    private final QuestionCarefulReadingMapper carefulReadingMapper;
    private final QuestionParagraphMatchingMapper paragraphMatchingMapper;
    private final QuestionBankedClozeMapper bankedClozeMapper;
    private final ClozeOptionGroupMapper clozeOptionGroupMapper;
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
        saveOrUpdateDetail(q.getQuestionType(), q.getId(), vo);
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
        wrapper.orderByDesc(ExamQuestion::getId);
        Page<ExamQuestion> page = examQuestionMapper.selectPage(Page.of(current, size), wrapper);
        List<QuestionVO> vos = page.getRecords().stream().map(this::buildVO).collect(Collectors.toList());
        return PageResult.of(vos, page.getTotal(), current, size);
    }

    public List<QuestionVO> list(String type, Integer examType) {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) wrapper.apply("question_type IN ({0})", typeInClause(type));
        wrapper.orderByDesc(ExamQuestion::getId);
        return examQuestionMapper.selectList(wrapper).stream().map(this::buildVO).collect(Collectors.toList());
    }

    public List<QuestionVO> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return examQuestionMapper.selectBatchIds(ids).stream().map(this::buildVO).collect(Collectors.toList());
    }

    public List<QuestionVO> getMyUploaded(Long userId) {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ExamQuestion::getId);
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
        wrapper.orderByDesc(ExamQuestion::getId);
        Page<ExamQuestion> page = examQuestionMapper.selectPage(Page.of(current, size), wrapper);
        List<QuestionVO> vos = page.getRecords().stream().map(this::buildVO).collect(Collectors.toList());
        return PageResult.of(vos, page.getTotal(), current, size);
    }

    public long countTotal(Integer examType) {
        return examQuestionMapper.selectCount(new LambdaQueryWrapper<>());
    }

    public List<QuestionVO> saveOcrBatch(List<QuestionVO> vos) {
        if (vos == null || vos.isEmpty()) return Collections.emptyList();
        List<QuestionVO> result = new ArrayList<>(vos.size());
        for (QuestionVO vo : vos) {
            try {
                result.add(saveOneRecognized(vo));
            } catch (Exception e) {
                System.err.println("saveOcrBatch 单条保存失败: " + e.getMessage());
                result.add(vo);
            }
        }
        return result;
    }

    private QuestionVO saveOneRecognized(QuestionVO vo) {
        ExamQuestion q;
        boolean isUpdate = vo.getId() != null && examQuestionMapper.selectById(vo.getId()) != null;
        if (isUpdate) {
            q = examQuestionMapper.selectById(vo.getId());
        } else {
            q = new ExamQuestion();
        }
        String category = vo.getCategory() != null ? vo.getCategory() : vo.getType();
        if (category == null) category = "仔细阅读";
        q.setQuestionType(category);
        BigDecimal score = vo.getScore();
        if (score == null) {
            switch (category) {
                case "仔细阅读": score = new BigDecimal("14.2"); break;
                case "信息匹配": case "听力": score = new BigDecimal("7.1"); break;
                case "选词填空": score = new BigDecimal("3.6"); break;
                case "翻译": score = new BigDecimal("106.5"); break;
                case "作文": score = new BigDecimal("15.0"); break;
                default: score = new BigDecimal("10.0");
            }
        }
        q.setFullScore(score);
        Integer diffLvl = vo.getDifficulty();
        BigDecimal diffCoef;
        if (diffLvl != null) {
            diffCoef = BigDecimal.valueOf(diffLvl).divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
        } else {
            diffCoef = new BigDecimal("0.50");
        }
        q.setDifficultyCoef(diffCoef);
        q.setAnalysisText(vo.getAnalysis());
        q.setStandardAnswer(vo.getAnswer());
        q.setIsPublic(1);
        if (isUpdate) {
            examQuestionMapper.updateById(q);
        } else {
            examQuestionMapper.insert(q);
            vo.setId(q.getId());
        }
        saveOrUpdateDetail(category, q.getId(), vo);
        return buildVO(q);
    }

    private void saveOrUpdateDetail(String category, Long qid, QuestionVO vo) {
        if (category == null) category = "";
        if ("信息匹配".equals(category)) category = "段落匹配";
        String cleanStem = clean(vo.getTitle() != null ? vo.getTitle() : vo.getContent());
        String cleanContent = clean(vo.getContent());
        String opts = vo.getOptions();
        if (opts != null && !opts.startsWith("[")) {
            opts = toJsonArray(opts);
        }
        Long materialId = resolveMaterialId(vo);
        switch (category) {
            case "仔细阅读": {
                QuestionCarefulReading cr = carefulReadingMapper.selectById(qid);
                if (cr == null) cr = new QuestionCarefulReading();
                cr.setQuestionId(qid);
                cr.setStem(cleanStem != null ? cleanStem : "阅读题干");
                cr.setOptions(opts != null ? opts : "[]");
                if (materialId != null) cr.setMaterialId(materialId);
                if (vo.getKnowledgePoint() != null) cr.setTestPoint(vo.getKnowledgePoint());
                if (carefulReadingMapper.selectById(qid) == null) carefulReadingMapper.insert(cr);
                else carefulReadingMapper.updateById(cr);
                break;
            }
            case "段落匹配":
            case "信息匹配": {
                QuestionParagraphMatching pm = paragraphMatchingMapper.selectById(qid);
                if (pm == null) pm = new QuestionParagraphMatching();
                pm.setQuestionId(qid);
                pm.setStem(cleanStem != null ? cleanStem : "段落匹配题干");
                if (materialId != null) pm.setMaterialId(materialId);
                if (vo.getKnowledgePoint() != null) pm.setTestPoint(vo.getKnowledgePoint());
                if (paragraphMatchingMapper.selectById(qid) == null) paragraphMatchingMapper.insert(pm);
                else paragraphMatchingMapper.updateById(pm);
                break;
            }
            case "选词填空": {
                QuestionBankedCloze bc = bankedClozeMapper.selectById(qid);
                if (bc == null) bc = new QuestionBankedCloze();
                bc.setQuestionId(qid);
                bc.setQuestionNumber(vo.getQuestionNumber() != null ? vo.getQuestionNumber() : 26);
                if (materialId != null) bc.setMaterialId(materialId);
                Long groupId = resolveOptionGroupId(vo);
                if (groupId != null) bc.setOptionGroupId(groupId);
                if (bankedClozeMapper.selectById(qid) == null) bankedClozeMapper.insert(bc);
                else bankedClozeMapper.updateById(bc);
                break;
            }
            case "听力":
            case "听力理解": {
                QuestionListening l = listeningMapper.selectById(qid);
                if (l == null) l = new QuestionListening();
                l.setQuestionId(qid);
                l.setStem(cleanStem);
                l.setOptions(opts != null && !opts.isBlank() ? opts : "[]");
                if (vo.getKnowledgePoint() != null) l.setPoints(vo.getKnowledgePoint());
                if (listeningMapper.selectById(qid) == null) listeningMapper.insert(l);
                else listeningMapper.updateById(l);
                break;
            }
            case "翻译": {
                QuestionTranslation t = translationMapper.selectById(qid);
                if (t == null) t = new QuestionTranslation();
                t.setQuestionId(qid);
                t.setStem(cleanContent != null && !cleanContent.isEmpty() ? cleanContent : cleanStem);
                if (vo.getSource() != null) t.setTheme(vo.getSource());
                else if (vo.getKnowledgePoint() != null) t.setTheme(vo.getKnowledgePoint());
                if (translationMapper.selectById(qid) == null) translationMapper.insert(t);
                else translationMapper.updateById(t);
                break;
            }
            case "作文": {
                QuestionEssay e = essayMapper.selectById(qid);
                if (e == null) e = new QuestionEssay();
                e.setQuestionId(qid);
                e.setStem(cleanContent != null && !cleanContent.isEmpty() ? cleanContent : cleanStem);
                if (vo.getSource() != null) e.setTheme(vo.getSource());
                else if (vo.getKnowledgePoint() != null) e.setTheme(vo.getKnowledgePoint());
                if (vo.getAnswer() != null) e.setStandard(vo.getAnswer());
                if (vo.getAnalysis() != null) e.setAiAnalysis(vo.getAnalysis());
                if (essayMapper.selectById(qid) == null) essayMapper.insert(e);
                else essayMapper.updateById(e);
                break;
            }
            default: {
                QuestionCarefulReading cr = carefulReadingMapper.selectById(qid);
                if (cr == null) {
                    cr = new QuestionCarefulReading();
                    cr.setQuestionId(qid);
                    cr.setStem(cleanStem);
                    cr.setOptions(opts != null ? opts : "[]");
                    if (vo.getKnowledgePoint() != null) cr.setTestPoint(vo.getKnowledgePoint());
                    carefulReadingMapper.insert(cr);
                }
            }
        }
    }

    private Long resolveMaterialId(QuestionVO vo) {
        if (vo.getMaterialId() != null) return vo.getMaterialId();
        if (vo.getContent() == null || vo.getContent().isBlank()) return 1L;
        ReadingMaterial m = new ReadingMaterial();
        m.setContent(vo.getContent().trim());
        materialMapper.insert(m);
        vo.setMaterialId(m.getId());
        return m.getId();
    }

    private Long resolveOptionGroupId(QuestionVO vo) {
        if (vo.getOptionGroupId() != null) return vo.getOptionGroupId();
        if (vo.getOptions() == null || vo.getOptions().isBlank()) return 1L;
        ClozeOptionGroup g = new ClozeOptionGroup();
        String opts = vo.getOptions();
        if (!opts.startsWith("[")) opts = toJsonArray(opts);
        g.setOptions(opts != null ? opts : "[]");
        clozeOptionGroupMapper.insert(g);
        vo.setOptionGroupId(g.getId());
        return g.getId();
    }

    private String clean(String s) {
        if (s == null) return null;
        String x = s.trim();
        return x.isEmpty() ? null : x;
    }

    private String toJsonArray(String optsLine) {
        if (optsLine == null || optsLine.isBlank()) return null;
        try {
            String[] split = optsLine.split("\\|");
            List<String> arr = new ArrayList<>();
            for (String s : split) {
                String x = s.trim();
                if (!x.isEmpty()) arr.add(x);
            }
            if (arr.isEmpty()) return null;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < arr.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(arr.get(i).replace("\\", "\\\\").replace("\"", "\\\"")).append("\"");
            }
            sb.append("]");
            return sb.toString();
        } catch (Exception e) {
            return optsLine;
        }
    }


    private void copyFromVO(QuestionVO vo, ExamQuestion q) {
        String cat = vo.getCategory() != null ? vo.getCategory() : vo.getType();
        if ("信息匹配".equals(cat)) cat = "段落匹配";
        q.setQuestionType(cat);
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
        map.put("reading", Arrays.asList("仔细阅读", "段落匹配", "信息匹配", "选词填空"));
        map.put("listening", Collections.singletonList("听力"));
        map.put("translation", Collections.singletonList("翻译"));
        map.put("essay", Collections.singletonList("作文"));
        map.put("info_matching", Arrays.asList("段落匹配", "信息匹配"));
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
                fillCarefulReading(vo, q.getId());
                break;
            case "信息匹配":
                vo.setType("info_matching");
                vo.setCategory("段落匹配");
                fillParagraphMatching(vo, q.getId());
                break;
            case "段落匹配":
                vo.setType("info_matching");
                vo.setCategory("段落匹配");
                fillParagraphMatching(vo, q.getId());
                break;
            case "选词填空":
                vo.setType("cloze");
                vo.setCategory("选词填空");
                fillBankedCloze(vo, q.getId());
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

    private void fillCarefulReading(QuestionVO vo, Long qid) {
        QuestionCarefulReading r = carefulReadingMapper.selectById(qid);
        if (r != null) {
            vo.setTitle(r.getStem() != null ? r.getStem() : "阅读题目");
            vo.setOptions(r.getOptions());
            if (r.getMaterialId() != null) {
                ReadingMaterial m = materialMapper.selectById(r.getMaterialId());
                if (m != null) vo.setContent(m.getContent());
            }
        }
    }

    private void fillParagraphMatching(QuestionVO vo, Long qid) {
        QuestionParagraphMatching r = paragraphMatchingMapper.selectById(qid);
        if (r != null) {
            vo.setTitle(r.getStem() != null ? r.getStem() : "段落匹配题目");
            if (r.getMaterialId() != null) {
                ReadingMaterial m = materialMapper.selectById(r.getMaterialId());
                if (m != null) vo.setContent(m.getContent());
            }
        }
    }

    private void fillBankedCloze(QuestionVO vo, Long qid) {
        QuestionBankedCloze r = bankedClozeMapper.selectById(qid);
        if (r != null) {
            vo.setTitle("选词填空第" + (r.getQuestionNumber() != null ? r.getQuestionNumber() : "") + "题");
            if (r.getMaterialId() != null) {
                ReadingMaterial m = materialMapper.selectById(r.getMaterialId());
                if (m != null) vo.setContent(m.getContent());
            }
            if (r.getOptionGroupId() != null) {
                ClozeOptionGroup g = clozeOptionGroupMapper.selectById(r.getOptionGroupId());
                if (g != null) vo.setOptions(g.getOptions());
            }
        }
    }

    public static final class MatchResult {
        public final QuestionVO question;
        public final double score;
        public MatchResult(QuestionVO q, double s) { this.question = q; this.score = s; }
    }

    public MatchResult matchQuestion(String ocrText) {
        if (ocrText == null || ocrText.trim().isEmpty()) return null;
        String target = normalize(ocrText);
        List<ExamQuestion> questions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getIsPublic, 1));
        MatchResult best = null;
        for (ExamQuestion eq : questions) {
            QuestionVO vo = buildVO(eq);
            String bank = normalize((vo.getTitle() == null ? "" : vo.getTitle())
                    + " " + (vo.getContent() == null ? "" : vo.getContent())
                    + " " + (vo.getAnalysis() == null ? "" : vo.getAnalysis()));
            if (bank.isEmpty()) continue;
            double j = jaccard(target, bank);
            double l = commonSubRatio(target, bank);
            double score = 0.55 * j + 0.45 * l;
            if (best == null || score > best.score) best = new MatchResult(vo, score);
        }
        return best;
    }

    public List<MatchResult> matchQuestionList(String ocrText, int topN, double threshold) {
        if (ocrText == null || ocrText.trim().isEmpty()) return Collections.emptyList();
        String target = normalize(ocrText);
        List<ExamQuestion> questions = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getIsPublic, 1));
        List<MatchResult> list = new ArrayList<>();
        for (ExamQuestion eq : questions) {
            QuestionVO vo = buildVO(eq);
            String bank = normalize((vo.getTitle() == null ? "" : vo.getTitle())
                    + " " + (vo.getContent() == null ? "" : vo.getContent())
                    + " " + (vo.getAnalysis() == null ? "" : vo.getAnalysis()));
            if (bank.isEmpty()) continue;
            double j = jaccard(target, bank);
            double l = commonSubRatio(target, bank);
            double score = 0.55 * j + 0.45 * l;
            if (score >= threshold) list.add(new MatchResult(vo, score));
        }
        list.sort((a, b) -> Double.compare(b.score, a.score));
        return list.size() > topN ? list.subList(0, topN) : list;
    }

    private String normalize(String s) {
        if (s == null) return "";
        return s.toLowerCase(Locale.ROOT)
                .replaceAll("[\\p{Punct}\\s\\u3000\\uff0c\\u3001\\uff1b\\uff1a\\u201c\\u201d\\u300a\\u300b\\u2018\\u2019]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private double jaccard(String a, String b) {
        Set<String> sa = toNgrams(a, 2);
        Set<String> sb = toNgrams(b, 2);
        if (sa.isEmpty() || sb.isEmpty()) return 0;
        int inter = 0;
        for (String x : sa) if (sb.contains(x)) inter++;
        return (double) inter / (sa.size() + sb.size() - inter);
    }

    private Set<String> toNgrams(String s, int n) {
        Set<String> set = new HashSet<>();
        if (s == null || s.length() < n) {
            if (s != null && !s.isEmpty()) set.add(s);
            return set;
        }
        for (int i = 0; i <= s.length() - n; i++) set.add(s.substring(i, i + n));
        return set;
    }

    private double commonSubRatio(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        int len = a.length(), totalCommon = 0;
        Set<String> used = new HashSet<>();
        String longer = a.length() >= b.length() ? a : b;
        String shorter = a.length() >= b.length() ? b : a;
        int n = Math.min(shorter.length(), 5);
        for (int i = 0; i <= shorter.length() - n; ) {
            String sub = shorter.substring(i, i + n);
            if (!used.contains(sub) && longer.contains(sub)) {
                totalCommon += n;
                used.add(sub);
                i += n;
            } else i++;
        }
        return Math.min(1.0, (double) totalCommon * 2 / (a.length() + b.length()));
    }

    private static final double KNOWLEDGE_THRESHOLD = 0.90;

    public MatchKnowledgeVO matchKnowledge(String stem) {
        MatchKnowledgeVO vo = new MatchKnowledgeVO();
        vo.setMatched(false);
        vo.setScore(0.0);
        if (stem == null || stem.trim().isEmpty()) return vo;
        MatchResult mr = matchQuestion(stem);
        if (mr != null && mr.score >= KNOWLEDGE_THRESHOLD) {
            vo.setMatched(true);
            vo.setScore(mr.score);
            vo.setQuestionId(mr.question.getId());
            vo.setKnowledgePoint(mr.question.getKnowledgePoint() != null
                    ? mr.question.getKnowledgePoint()
                    : fallbackKnowledge(mr.question));
            vo.setAnswer(mr.question.getAnswer());
            vo.setAnalysis(mr.question.getAnalysis());
            vo.setErrorAnalysis(buildErrorAnalysis(mr.question));
            vo.setSolutionLogic(buildKnowledgeSolution(mr.question));
        }
        return vo;
    }

    public Map<String, MatchKnowledgeVO> matchKnowledgeBatch(List<String> stems) {
        Map<String, MatchKnowledgeVO> map = new LinkedHashMap<>();
        if (stems == null || stems.isEmpty()) return map;
        List<ExamQuestion> examBank = examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getIsPublic, 1));
        List<MatchResult> cache = new ArrayList<>();
        for (ExamQuestion eq : examBank) {
            QuestionVO qvo = buildVO(eq);
            cache.add(new MatchResult(qvo, 0));
        }
        for (String stem : stems) {
            if (map.containsKey(stem)) continue;
            String target = normalize(stem);
            MatchResult best = null;
            if (!target.isEmpty()) {
                for (MatchResult mr0 : cache) {
                    String bankText = normalize((mr0.question.getTitle() == null ? "" : mr0.question.getTitle())
                            + " " + (mr0.question.getContent() == null ? "" : mr0.question.getContent())
                            + " " + (mr0.question.getAnalysis() == null ? "" : mr0.question.getAnalysis()));
                    if (bankText.isEmpty()) continue;
                    double j = jaccard(target, bankText);
                    double l = commonSubRatio(target, bankText);
                    double s = 0.55 * j + 0.45 * l;
                    if (best == null || s > best.score) best = new MatchResult(mr0.question, s);
                }
            }
            MatchKnowledgeVO vo = new MatchKnowledgeVO();
            vo.setMatched(best != null && best.score >= KNOWLEDGE_THRESHOLD);
            vo.setScore(best == null ? 0.0 : best.score);
            if (best != null && best.score >= KNOWLEDGE_THRESHOLD) {
                vo.setQuestionId(best.question.getId());
                vo.setKnowledgePoint(best.question.getKnowledgePoint() != null
                        ? best.question.getKnowledgePoint()
                        : fallbackKnowledge(best.question));
                vo.setAnswer(best.question.getAnswer());
                vo.setAnalysis(best.question.getAnalysis());
                vo.setErrorAnalysis(buildErrorAnalysis(best.question));
                vo.setSolutionLogic(buildKnowledgeSolution(best.question));
            }
            map.put(stem, vo);
        }
        return map;
    }

    private String fallbackKnowledge(QuestionVO q) {
        if (q == null) return "综合考点";
        String base = q.getCategory() != null ? q.getCategory() : "";
        if (!base.isEmpty()) return base + "核心考点与题型套路";
        String content = q.getContent() != null ? q.getContent() : "";
        String title = q.getTitle() != null ? q.getTitle() : "";
        String t = (title + content).toLowerCase(Locale.ROOT);
        if (t.contains("x²") || t.contains("一元二次")) return "一元二次方程的求解与图像性质";
        if (t.contains("数列") || t.contains("等差") || t.contains("等比")) return "数列通项公式与前n项和";
        if (t.contains("函数") || t.contains("f(x)")) return "函数定义域、值域与最值";
        if (t.contains("概率") || t.contains("随机")) return "古典概型与条件概率";
        if (t.contains("双曲线") || t.contains("椭圆") || t.contains("抛物线")) return "圆锥曲线定义与几何性质";
        if (t.contains("导数") || t.contains("切线")) return "导数的几何意义与单调区间";
        if (t.contains("向量")) return "向量的数量积与坐标运算";
        return "综合客观题高频考点";
    }

    private String buildErrorAnalysis(QuestionVO q) {
        if (q == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("本题易错点集中在以下环节：");
        if (q.getAnalysis() != null && !q.getAnalysis().isEmpty()) {
            sb.append("① ");
            String a = q.getAnalysis().length() > 80 ? q.getAnalysis().substring(0, 80) + "..." : q.getAnalysis();
            sb.append(a).append("；");
        }
        sb.append("② 极易混淆概念、审题不清导致漏看限定条件；");
        sb.append("③ 计算过程中符号、系数、下标容易抄错；");
        sb.append("④ 做完后通常缺少回代检验环节，使可避免的错误残留。");
        String kp = q.getKnowledgePoint() != null ? q.getKnowledgePoint() : fallbackKnowledge(q);
        sb.append(" 请强化对【").append(kp).append("】的系统性回顾与针对练习。");
        return sb.toString();
    }

    private String buildKnowledgeSolution(QuestionVO q) {
        if (q == null) return "① 审题定位 ② 回忆考点 ③ 选项排除 ④ 正确回代 ⑤ 最终确认";
        StringBuilder sb = new StringBuilder();
        sb.append("① 快速定位题型：").append(q.getCategory() != null ? q.getCategory() : "客观题")
                .append("，核心考点：").append(q.getKnowledgePoint() != null ? q.getKnowledgePoint() : fallbackKnowledge(q)).append("；");
        sb.append("② 回顾对应知识点的标准解题套路与二级结论；");
        sb.append("③ 代入选项/特值，排除明显错误分支；");
        if (q.getAnswer() != null) {
            sb.append("④ 标准答案为 ").append(q.getAnswer()).append("，将其回代题干条件验证成立；");
        }
        if (q.getAnalysis() != null && !q.getAnalysis().isEmpty()) {
            sb.append("⑤ 精析要点：").append(q.getAnalysis().length() > 60 ? q.getAnalysis().substring(0, 60) + "..." : q.getAnalysis()).append("。");
        } else {
            sb.append("⑤ 整体逻辑自洽，结果唯一。");
        }
        return sb.toString();
    }
}
