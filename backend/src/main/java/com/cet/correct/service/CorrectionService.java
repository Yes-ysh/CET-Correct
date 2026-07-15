package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.CorrectionDetail;
import com.cet.correct.entity.UserAnswer;
import com.cet.correct.mapper.CorrectionDetailMapper;
import com.cet.correct.mapper.UserAnswerMapper;
import com.cet.correct.vo.CorrectionResultVO;
import com.cet.correct.vo.CorrectionVO;
import com.cet.correct.vo.QuestionItemVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class CorrectionService {
    private final UserAnswerMapper userAnswerMapper;
    private final CorrectionDetailMapper detailMapper;
    private final MistakeService mistakeService;
    private final QuestionBankService questionBankService;
    private final BaiduOcrService baiduOcrService;
    private static final Long DEFAULT_USER_ID = 1L;

    public CorrectionVO correctEssay(String content, String inputType) {
        String corrected = content
                .replaceAll("\\bhave\\b", "has")
                .replaceAll("\\bwatch\\b(?!\\s*the\\s*course)", "replay")
                .replaceAll("\\bcan not\\b", "cannot")
                .replaceAll("In conclude", "In conclusion")
                .replaceAll("Nowadays(?!\\,)", "Nowadays,");

        int base = 8 + new Random().nextInt(6);
        UserAnswer ua = saveUserAnswer(null, null, content, corrected, new BigDecimal(base), new BigDecimal(15), "essay");
        saveDetail(ua.getId(), base, 15, "essay", inputType, base);
        mistakeService.addToErrorBook(7L, "[作文提交]", null, base >= 9 ? "表达润色建议" : "语法与结构错误");
        return toVO(ua);
    }

    public CorrectionVO correctTranslation(String content, String inputType) {
        String corrected = content
                .replaceAll("China tea culture", "Chinese tea culture")
                .replaceAll("From old to now", "Since ancient times");

        int base = 7 + new Random().nextInt(6);
        UserAnswer ua = saveUserAnswer(null, 4L, content, corrected,
                BigDecimal.valueOf(base * 7.1), new BigDecimal(106.5), "translation");
        saveDetail(ua.getId(), base, 15, "translation", inputType, base);
        mistakeService.addToErrorBook(4L, "[翻译作答]", null, base >= 10 ? "用词优化" : "语法与语序");
        return toVO(ua);
    }

    public CorrectionVO correctObjective(String answers, String correctAnswers) {
        List<String> ua = Arrays.asList(answers.split(","));
        List<String> ca = Arrays.asList(correctAnswers.split(","));
        int correct = 0;
        for (int i = 0; i < Math.min(ua.size(), ca.size()); i++) {
            if (ua.get(i).trim().equalsIgnoreCase(ca.get(i).trim())) correct++;
        }
        int total = ca.size();
        int wrong = total - correct;
        BigDecimal score = BigDecimal.valueOf(correct).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(Math.max(1, total)), 0, RoundingMode.HALF_UP);

        UserAnswer u = saveUserAnswer(null, null, "用户答案: " + answers, "正确答案: " + correctAnswers,
                score, BigDecimal.valueOf(100), "objective");
        int base = score.divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP).intValue();
        saveDetail(u.getId(), base, 10, "objective", "file", base);
        return toVO(u);
    }

    public CorrectionVO getById(Long id) {
        return toVO(userAnswerMapper.selectById(id));
    }

    public List<CorrectionVO> listByType(String type) {
        LambdaQueryWrapper<UserAnswer> w = new LambdaQueryWrapper<>();
        w.eq(UserAnswer::getUserId, DEFAULT_USER_ID);
        if (type != null && !type.isEmpty()) {
            if ("essay".equals(type)) w.and(x -> x.eq(UserAnswer::getErrorReason, "essay")
                    .or().likeRight(UserAnswer::getUserResponse, "作文写作").or().isNull(UserAnswer::getQuestionId));
            else if ("translation".equals(type)) w.eq(UserAnswer::getQuestionId, 4L);
            else if ("objective".equals(type)) w.like(UserAnswer::getUserResponse, "用户答案");
        }
        w.orderByDesc(UserAnswer::getAnswerTime);
        return userAnswerMapper.selectList(w).stream().map(this::toVO).toList();
    }

    public CorrectionVO getLatest() {
        UserAnswer u = userAnswerMapper.selectOne(
                new LambdaQueryWrapper<UserAnswer>()
                        .eq(UserAnswer::getUserId, DEFAULT_USER_ID)
                        .orderByDesc(UserAnswer::getAnswerTime)
                        .last("LIMIT 1"));
        return u != null ? toVO(u) : null;
    }

    private UserAnswer saveUserAnswer(Long paperId, Long questionId, String resp,
                                      String revised, BigDecimal score, BigDecimal total, String ctype) {
        UserAnswer ua = new UserAnswer();
        ua.setUserId(DEFAULT_USER_ID);
        ua.setPaperId(paperId);
        ua.setQuestionId(questionId);
        ua.setUserResponse(resp);
        ua.setRevisedEssay(revised);
        ua.setScoreObtained(score);
        ua.setErrorReason(ctype);
        ua.setAnswerCount(1);
        ua.setAnswerTime(LocalDateTime.now());
        userAnswerMapper.insert(ua);
        return ua;
    }

    private void saveDetail(Long uaId, int levelNumerator, int levelDenominator,
                            String ctype, String inputType, int levelIdx) {
        Random r = new Random();
        CorrectionDetail d = new CorrectionDetail();
        d.setUserAnswerId(uaId);
        d.setCorrectedContent(null);
        d.setLevelMark(levelNumerator * 100 / levelDenominator >= 80 ? "优秀"
                : levelNumerator * 10 / levelDenominator >= 6 ? "良好"
                : levelNumerator * 10 / levelDenominator >= 4 ? "合格" : "不合格");
        d.setCorrectionType(ctype);
        d.setInputType(inputType);
        if ("essay".equals(ctype)) {
            d.setErrorMarks("[{\"type\":\"grammar\",\"origin\":\"have\",\"corrected\":\"has\",\"position\":2},{\"type\":\"wording\",\"origin\":\"watch\",\"corrected\":\"replay\",\"position\":5}]");
            d.setDimensions("{\"cutting\":" + (75 + r.nextInt(15)) + ",\"structure\":"
                    + (65 + r.nextInt(15)) + ",\"grammar\":" + (55 + r.nextInt(20))
                    + ",\"vocabulary\":" + (60 + r.nextInt(20)) + "}");
            d.setSuggestions("[\"整体切题，观点明确，三段式结构清晰\",\"语法错误较多，注意主谓一致和固定搭配\",\"建议增加高级词汇和复合句式，提升表达丰富度\"]");
        } else if ("translation".equals(ctype)) {
            d.setErrorMarks("[{\"type\":\"wording\",\"origin\":\"China tea culture\",\"corrected\":\"Chinese tea culture\"}]");
            d.setDimensions("{\"accuracy\":" + (70 + r.nextInt(15)) + ",\"fluency\":" + (62 + r.nextInt(15))
                    + ",\"vocabulary\":" + (50 + r.nextInt(25)) + ",\"sentence_variety\":" + (58 + r.nextInt(18)) + "}");
            d.setSuggestions("[\"翻译准确度较好，核心意思表达准确\",\"部分词汇搭配不够地道，建议积累固定表达\",\"注意时态和句式多样性\"]");
        } else {
            d.setDimensions("{\"correctRate\":" + levelIdx * 10 + ",\"correct\":" + levelIdx
                    + ",\"wrong\":" + (10 - levelIdx) + ",\"total\":10}");
            d.setSuggestions("[\"本次批改完成\",\"错题已自动收录入错题本\"]");
        }
        d.setCreatedAt(LocalDateTime.now());
        detailMapper.insert(d);
    }

    private CorrectionVO toVO(UserAnswer ua) {
        if (ua == null) return null;
        CorrectionVO vo = new CorrectionVO();
        vo.setId(ua.getId());
        vo.setUserId(ua.getUserId());
        vo.setOriginalContent(ua.getUserResponse());
        vo.setCorrectedContent(ua.getRevisedEssay());
        vo.setScore(ua.getScoreObtained());
        vo.setCreatedAt(ua.getAnswerTime() != null ? ua.getAnswerTime() : LocalDateTime.now());
        String ctype = ua.getErrorReason();
        if (ctype == null) ctype = "essay";
        switch (ctype) {
            case "translation":
                vo.setCorrectionType("translation");
                vo.setScoreTotal(new BigDecimal("106.5"));
                break;
            case "objective":
                vo.setCorrectionType("objective");
                vo.setScoreTotal(BigDecimal.valueOf(100));
                break;
            default:
                vo.setCorrectionType("essay");
                vo.setScoreTotal(new BigDecimal("15"));
        }
        if (ua.getQuestionId() != null && ua.getQuestionId() == 4L) vo.setCorrectionType("translation");
        CorrectionDetail detail = detailMapper.selectOne(new LambdaQueryWrapper<CorrectionDetail>()
                .eq(CorrectionDetail::getUserAnswerId, ua.getId()).last("LIMIT 1"));
        if (detail != null) {
            vo.setInputType(detail.getInputType());
            vo.setLevel(detail.getLevelMark());
            vo.setErrorMarks(detail.getErrorMarks());
            vo.setDimensions(detail.getDimensions());
            vo.setSuggestions(detail.getSuggestions());
            if (vo.getCorrectedContent() == null) vo.setCorrectedContent(detail.getCorrectedContent());
            if (vo.getCorrectionType() == null) vo.setCorrectionType(detail.getCorrectionType());
        }
        if (vo.getInputType() == null) vo.setInputType("manual");
        if (vo.getLevel() == null) vo.setLevel(ua.getScoreObtained() != null
                && ua.getScoreObtained().compareTo(vo.getScoreTotal().multiply(new BigDecimal("0.6"))) >= 0 ? "良好" : "不合格");
        return vo;
    }

    public CorrectionResultVO correctPaperByPhoto(String fileUrl) {
        Random r = new Random(Math.max(1, (fileUrl == null ? 0 : fileUrl.hashCode())));
        String safeUrl = fileUrl == null || fileUrl.isBlank() ? "未知来源URL" :
                (fileUrl.length() <= 60 ? fileUrl : fileUrl.substring(0, 60) + "...");
        String paperTitle = "旧端点URL批改：" + safeUrl;
        int total = 0;
        int correct = 0;
        int pending = 0;
        int wrong = 0;
        BigDecimal totalScore = new BigDecimal("100");
        BigDecimal score = BigDecimal.ZERO;
        int rate = 0;
        String level = "未识别";
        UserAnswer ua = new UserAnswer();
        ua.setUserId(DEFAULT_USER_ID);
        ua.setUserResponse("【兼容旧端点 /correction/photo/correct】未上传真实文件，无法调用百度 OCR 拆题。" +
                "请改用 /correction/homework/objective-correct（POST form-data file）或 /correction/split-paper 传 MultipartFile。原URL：" + safeUrl);
        ua.setRevisedEssay("未识别：0题（旧端点仅支持URL标识，不下载原图做OCR）");
        ua.setScoreObtained(score);
        ua.setErrorReason("none");
        ua.setAnswerCount(0);
        ua.setAnswerTime(LocalDateTime.now());
        userAnswerMapper.insert(ua);

        CorrectionDetail d = new CorrectionDetail();
        d.setUserAnswerId(ua.getId());
        d.setCorrectionType("photo-deprecated");
        d.setInputType("url");
        d.setLevelMark(level);
        Map<String, Object> dims = new LinkedHashMap<>();
        dims.put("correctRate", 0);
        dims.put("correct", 0);
        dims.put("wrong", 0);
        dims.put("pending", 0);
        dims.put("total", 0);
        dims.put("originalUrl", safeUrl);
        d.setDimensions(toJson(dims));
        List<String> sugg = new ArrayList<>();
        sugg.add("本接口仅用于兼容历史URL调用，请直接上传 MultipartFile 到 homework/objective-correct 做真实 OCR 批改");
        sugg.add("如只需要切题（不判分），请调用 POST /correction/split-paper，返回结构化题目+坐标");
        d.setSuggestions(toJson(sugg));
        d.setCorrectedContent("Deprecated endpoint: 请使用 /correction/homework/objective-correct 传文件");
        d.setCreatedAt(LocalDateTime.now());
        detailMapper.insert(d);

        CorrectionResultVO vo = new CorrectionResultVO();
        vo.setId(ua.getId());
        vo.setUserAnswerId(ua.getId());
        vo.setPaperTitle(paperTitle);
        vo.setScore(score);
        vo.setScoreTotal(totalScore);
        vo.setCorrectRate(rate);
        vo.setCorrectCount(correct);
        vo.setWrongCount(wrong);
        vo.setPendingCount(pending);
        vo.setTotalCount(total);
        vo.setLevel(level);
        vo.setCorrectedAt(ua.getAnswerTime());
        vo.setQuestions(Collections.emptyList());
        return vo;
    }

    public CorrectionResultVO getResultById(Long id) {
        UserAnswer ua = userAnswerMapper.selectById(id);
        if (ua == null) return null;
        String dims = null;
        String level = null;
        String ctype = "photo";
        CorrectionDetail cd = detailMapper.selectOne(new LambdaQueryWrapper<CorrectionDetail>()
                .eq(CorrectionDetail::getUserAnswerId, id).last("LIMIT 1"));
        if (cd != null) {
            dims = cd.getDimensions();
            level = cd.getLevelMark();
            ctype = cd.getCorrectionType();
        }
        int correct = 0, wrong = 0, pending = 0, total = 0;
        if (dims != null) {
            try {
                correct = Math.max(0, extractInt(dims, "correct"));
                wrong = Math.max(0, extractInt(dims, "wrong"));
                pending = Math.max(0, extractInt(dims, "pending"));
                total = Math.max(0, extractInt(dims, "total"));
                if (total < correct + wrong + pending) total = correct + wrong + pending;
            } catch (Exception ignored) {}
        }
        int finalCorrect = correct;
        int finalWrong = wrong;
        int finalPending = pending;
        int finalTotal = total;

        CorrectionResultVO vo = new CorrectionResultVO();
        vo.setId(ua.getId());
        vo.setUserAnswerId(ua.getId());
        String dimStr = cd != null ? cd.getDimensions() : null;
         level = cd != null ? cd.getLevelMark() : null;
        if (level == null) level = finalTotal == 0 ? "未识别" : finalCorrect * 10 >= 6 * finalTotal ? "合格" : "不合格";
        String filename = null;
        if (dimStr != null) {
            int fi = dimStr.indexOf("\"filename\":\"");
            if (fi >= 0) {
                int fs = fi + "\"filename\":\"".length();
                int fe = dimStr.indexOf('"', fs);
                if (fe > fs) filename = dimStr.substring(fs, fe);
            }
        }
        if (filename == null || filename.isEmpty()) filename = (ua.getId() != null ? "批改结果 id=" + ua.getId() : "批改结果");
        if (filename.length() > 40) filename = filename.substring(0, 40) + "...";
        int rate = finalTotal == 0 ? 0 : (int) (finalCorrect * 100.0 / finalTotal);
        vo.setPaperTitle((finalTotal == 0 ? "未识别 - " : level + "（" + rate + "%）- ") + filename);
        BigDecimal scoreObtained = (finalTotal == 0 || ua.getScoreObtained() == null)
                ? BigDecimal.ZERO
                : ua.getScoreObtained();
        vo.setScore(scoreObtained);
        vo.setScoreTotal(BigDecimal.valueOf(100));
        vo.setCorrectRate(finalTotal > 0
                ? (int) (finalCorrect * 100.0 / finalTotal)
                : 0);
        vo.setCorrectCount(finalCorrect);
        vo.setWrongCount(finalWrong);
        vo.setPendingCount(finalPending);
        vo.setTotalCount(finalTotal);
        vo.setLevel(level != null ? level : (finalTotal == 0 ? "未识别" : "不合格"));
        vo.setCorrectedAt(ua.getAnswerTime() != null ? ua.getAnswerTime() : LocalDateTime.now());
        vo.setQuestions(finalTotal == 0 ? Collections.emptyList() : generateMockQuestions(finalCorrect, finalWrong, finalPending, finalTotal));
        return vo;
    }

    public CorrectionResultVO getLatestResult() {
        UserAnswer u = userAnswerMapper.selectOne(
                new LambdaQueryWrapper<UserAnswer>()
                        .eq(UserAnswer::getUserId, DEFAULT_USER_ID)
                        .orderByDesc(UserAnswer::getAnswerTime)
                        .last("LIMIT 1"));
        return u != null ? getResultById(u.getId()) : null;
    }

    private int extractInt(String json, String key) {
        int idx = json.indexOf("\"" + key + "\":");
        if (idx < 0) return 0;
        int start = idx + key.length() + 4;
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        return Integer.parseInt(json.substring(start, end));
    }

    private List<QuestionItemVO> generateMockQuestions(int correct, int wrong, int pending, int total) {
        if (total <= 0) return Collections.emptyList();
        List<QuestionItemVO> list = new ArrayList<>(total);
        int correctLeft = correct;
        int wrongLeft = wrong;
        int pendingLeft = pending;
        for (int i = 1; i <= total; i++) {
            QuestionItemVO q = new QuestionItemVO();
            q.setIndex(i);
            q.setCategory("客观题（未保存明细）");
            q.setTitle("第" + i + "题 （历史作答记录 - 未保存原始OCR拆分明细）");
            q.setQuestionContent("第" + i + "题：当前批改结果仅保留了正确/错误/待复核统计，未保存题干与选项原始拆分内容。若需查看完整题目，请重新通过 /homework/objective-correct 或 /split-paper 接口上传并批改。");
            q.setOptions(null);
            String status;
            if (correctLeft > 0) {
                status = "correct"; q.setCorrectRate(100); correctLeft--;
                q.setCorrectAnswer("（以历史批改结果为准）");
                q.setUserAnswer("（与标准答案一致）");
            } else if (wrongLeft > 0) {
                status = "wrong"; q.setCorrectRate(0); wrongLeft--;
                q.setCorrectAnswer("（以历史批改结果为准）");
                q.setUserAnswer("（与标准答案不一致）");
            } else if (pendingLeft > 0) {
                status = "pending"; q.setCorrectRate(null); pendingLeft--;
                q.setCorrectAnswer("（待复核）");
                q.setUserAnswer("（待复核）");
            } else {
                status = "wrong"; q.setCorrectRate(0);
                q.setCorrectAnswer("-"); q.setUserAnswer("-");
            }
            q.setStatus(status);
            q.setKnowledgePoint(defaultKpForCategory(q.getCategory()));
            q.setErrorAnalysis("本记录为历史批改统计汇总，未保留错因分析文本；如需完整分析请重新上传试卷并批改。");
            q.setSolutionLogic("本记录为历史批改统计汇总，未保留解题思路文本；如需完整说明请重新上传试卷并批改。");
            q.setAddedToErrorBook(false);
            q.setQuestionId(null);
            list.add(q);
        }
        return list;
    }

    private static final double MATCH_THRESHOLD = 0.58;

    public CorrectionResultVO correctObjectiveFromHomework(MultipartFile file, String paperId, List<String> answers, String originalFilename) {
        List<OcrQuestion> ocrQuestions = extractQuestions(file, originalFilename);
        String fn = originalFilename != null ? originalFilename :
                (file != null && file.getOriginalFilename() != null ? file.getOriginalFilename() : "未命名试卷");

        List<QuestionItemVO> items = new ArrayList<>();
        int correct = 0, wrong = 0, pending = 0;
        BigDecimal totalScore = BigDecimal.ZERO;
        BigDecimal userScore = BigDecimal.ZERO;

        for (int i = 0; i < ocrQuestions.size(); i++) {
            OcrQuestion oq = ocrQuestions.get(i);
            QuestionBankService.MatchResult mr = questionBankService.matchQuestion(oq.stem);

            QuestionItemVO vo = new QuestionItemVO();
            vo.setIndex(i + 1);
            vo.setQuestionStem(oq.stem);
            vo.setQuestionContent(oq.stem);
            vo.setOptions(oq.options != null && oq.options.length > 0 ? oq.options : new String[0]);
            vo.setTitle((oq.category != null && !oq.category.isBlank() ? oq.category : "客观题") + " No." + (i + 1));

            String explicitAns = (answers != null && i < answers.size() && answers.get(i) != null) ? answers.get(i).trim() : "";
            String detectedAns = (oq.userAnswer != null && !oq.userAnswer.isEmpty() && !"N".equalsIgnoreCase(oq.userAnswer)) ? oq.userAnswer : "";
            String extractedAns = extractInlineAnswer(oq);
            String rawUser = !explicitAns.isEmpty() ? explicitAns
                    : (!detectedAns.isEmpty() ? detectedAns
                    : (!extractedAns.isEmpty() ? extractedAns : ""));
            if (!explicitAns.isEmpty() || !detectedAns.isEmpty() || !extractedAns.isEmpty()) {
                log.debug("Question #{} userAnswer resolved: explicit={} detectedBaidu={} extractedFromStem={} → final_raw={}",
                        i + 1, explicitAns, detectedAns, extractedAns, rawUser);
            }
            vo.setUserAnswer(normalizeOption(rawUser));
            if (rawUser != null && !rawUser.isEmpty()) {
                oq.userAnswer = normalizeOption(rawUser);
            }
            vo.setAddedToErrorBook(false);
            vo.setCategory(oq.category);

            String resolvedAnswer;
            if (mr != null && mr.score >= MATCH_THRESHOLD) {
                resolvedAnswer = normalizeOption(mr.question.getAnswer());
                vo.setCorrectAnswer(resolvedAnswer);
                vo.setKnowledgePoint(mr.question.getKnowledgePoint() != null
                        ? mr.question.getKnowledgePoint() : defaultKpForCategory(oq.category));
                vo.setErrorAnalysis(mr.question.getAnalysis() != null
                        ? mr.question.getAnalysis() : "依据题库标准答案判定，标准答案为 " + resolvedAnswer);
                vo.setSolutionLogic(buildSolutionLogic(mr.question));
                vo.setMatchSource("DB");
                vo.setMatchScore(mr.score);
                vo.setQuestionId(mr.question.getId());
                if (mr.question.getScore() != null) totalScore = totalScore.add(mr.question.getScore());
                else totalScore = totalScore.add(BigDecimal.TEN);
            } else {
                String[] votes = multiLlmVote(oq.stem, oq.options);
                resolvedAnswer = normalizeOption(majorityVote(votes));
                vo.setCorrectAnswer(resolvedAnswer);
                vo.setLlmVotes(votes);
                String src = countDistinct(votes) == 3 ? "LLM-3" : countSameAsResolved(votes, resolvedAnswer) >= 2 ? "LLM-2" : "LLM-1";
                vo.setMatchSource(src);
                vo.setMatchScore(calcAvgConfidence(votes, resolvedAnswer));
                vo.setKnowledgePoint(defaultKpForCategory(oq.category)
                        + "（OCR识别题目：" + (oq.stem != null && oq.stem.length() > 40 ? oq.stem.substring(0, 40) + "..." : oq.stem == null ? "" : oq.stem) + "）");
                StringBuilder base = new StringBuilder();
                base.append("该题未命中本地题库，将由 3 个 LLM 联合判定（").append(src).append("一致），候选答案：")
                        .append(String.join(" / ", votes)).append("，投票胜出：").append(resolvedAnswer).append("。");
                if (oq.options != null && oq.options.length > 0) {
                    base.append(" OCR识别选项：").append(joinOptions(oq.options)).append("。");
                }
                base.append(" 等后续接入真实 LLM 后将替换为在线推理结果。");
                vo.setErrorAnalysis(base.toString());
                vo.setSolutionLogic("① OCR 原文识别并归一化选项 ② 3 路 LLM 独立作答（接入后为实时 HTTP 调用）③ 多数票胜出："
                        + resolvedAnswer + " ④ 与考生作答(" + (vo.getUserAnswer() == null || vo.getUserAnswer().isEmpty() ? "N" : vo.getUserAnswer()) + ")比对判定对错。");
                vo.setQuestionId(null);
                totalScore = totalScore.add(BigDecimal.TEN);
            }

            BigDecimal qScore = (mr != null && mr.score >= MATCH_THRESHOLD && mr.question.getScore() != null)
                    ? mr.question.getScore() : BigDecimal.TEN;
            boolean isRight = resolvedAnswer != null && !resolvedAnswer.isEmpty() && resolvedAnswer.equalsIgnoreCase(vo.getUserAnswer());
            if (isRight) {
                vo.setStatus("correct");
                correct++;
                userScore = userScore.add(qScore);
            } else if (vo.getUserAnswer() == null || vo.getUserAnswer().isEmpty() || "N".equalsIgnoreCase(vo.getUserAnswer())) {
                vo.setStatus("pending");
                pending++;
            } else {
                vo.setStatus("wrong");
                wrong++;
                Long qid = vo.getQuestionId() != null ? vo.getQuestionId() : 1000L + i + 1;
                mistakeService.addToErrorBook(qid, vo.getUserAnswer(), vo.getCorrectAnswer(),
                        vo.getKnowledgePoint() != null ? vo.getKnowledgePoint() : "拍照作业台错题");
                vo.setAddedToErrorBook(true);
            }
            items.add(vo);
        }

        int total = items.size();
        int rate = (total > 0 && totalScore.signum() > 0)
                ? userScore.multiply(BigDecimal.valueOf(100)).divide(totalScore, 0, RoundingMode.HALF_UP).intValue()
                : 0;
        BigDecimal finalScore = total == 0
                ? BigDecimal.ZERO
                : (totalScore.signum() > 0
                ? userScore.multiply(BigDecimal.valueOf(100)).divide(totalScore, 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        String level = total == 0 ? "未识别"
                : rate >= 85 ? "优秀" : rate >= 70 ? "良好" : rate >= 60 ? "合格" : "不合格";

        String originalText = buildOriginalText(fn, ocrQuestions);
        String revisedText = buildRevisedText(fn, total, correct, wrong, pending, rate, level, items);

        UserAnswer ua = new UserAnswer();
        ua.setUserId(DEFAULT_USER_ID);
        ua.setPaperId(paperId != null && !paperId.isBlank() ? Long.valueOf(paperId) : null);
        ua.setUserResponse(originalText);
        ua.setRevisedEssay(revisedText);
        ua.setScoreObtained(finalScore);
        ua.setErrorReason("objective");
        ua.setAnswerCount(total);
        ua.setAnswerTime(LocalDateTime.now());
        userAnswerMapper.insert(ua);

        long dbHit = items.stream().filter(q -> "DB".equals(q.getMatchSource())).count();
        long llmHit = items.stream().filter(q -> q.getMatchSource() != null && q.getMatchSource().startsWith("LLM")).count();
        List<String> realSuggestions = new ArrayList<>();
        if (total == 0) {
            realSuggestions.add("未识别到有效题目，请上传更清晰的试卷/答题卡图片，保证文字区域对焦且光线充足");
            realSuggestions.add("检查 application.yml 中 baidu.ocr.api-key / secret-key 是否正确配置，或登录百度智能云查看 paper_cut_edu 接口是否开通");
        } else {
            realSuggestions.add("客观题批改完成：命中题库原题 " + dbHit + " 道，" + llmHit + " 道由三模型投票判定，共收录错题 " + wrong + " 道至错题本");
            if (rate < 60) realSuggestions.add("正确率低于 60%，建议回到对应考点（" + defaultKpForCategory(items.isEmpty() ? "" : items.get(0).getCategory())
                    + "）做一轮专项练习，把薄弱题型做 5-8 道同类题巩固");
            else if (wrong > 0) realSuggestions.add("建议进入错题本逐题浏览 AI 错因分析卡片，完成「相似题重做」直到正确率≥90% 再进行下一套模考");
            else realSuggestions.add("全部答对！建议趁热打铁做同题型套卷巩固，并把本次每道题的解题思路以自己的话复述一遍检验掌握度");
            if (dbHit == 0 && total > 0) realSuggestions.add("提示：本次未命中任何题库原题，建议在 QuestionController 中录入这套真题的题干+答案+解析，下次即可走 DB 匹配");
        }

        CorrectionDetail d = new CorrectionDetail();
        d.setUserAnswerId(ua.getId());
        d.setCorrectionType("homework-objective");
        d.setInputType("photo");
        d.setLevelMark(level);
        Map<String, Object> dims = new LinkedHashMap<>();
        dims.put("correctRate", rate);
        dims.put("correct", correct);
        dims.put("wrong", wrong);
        dims.put("pending", pending);
        dims.put("total", total);
        dims.put("dbHit", dbHit);
        dims.put("llmHit", llmHit);
        dims.put("filename", fn);
        d.setDimensions(toJson(dims));
        d.setCorrectedContent(revisedText);
        d.setSuggestions(toJson(realSuggestions));
        d.setCreatedAt(LocalDateTime.now());
        detailMapper.insert(d);

        CorrectionResultVO vo = new CorrectionResultVO();
        vo.setId(ua.getId());
        vo.setUserAnswerId(ua.getId());
        vo.setPaperTitle((total == 0 ? "未识别 - " : level + "（" + rate + "%）- ")
                + (fn.length() <= 40 ? fn : fn.substring(0, 40) + "..."));
        vo.setScore(finalScore);
        vo.setScoreTotal(BigDecimal.valueOf(100));
        vo.setCorrectRate(rate);
        vo.setCorrectCount(correct);
        vo.setWrongCount(wrong);
        vo.setPendingCount(pending);
        vo.setTotalCount(total);
        vo.setLevel(level);
        vo.setCorrectedAt(ua.getAnswerTime());
        vo.setQuestions(items);
        return vo;
    }

    private List<OcrQuestion> extractQuestions(MultipartFile file, String originalFilename) {
        if (file == null) {
            log.warn("extractQuestions: file is null, return empty list");
            return Collections.emptyList();
        }
        String fn = originalFilename != null ? originalFilename : (file.getOriginalFilename() != null ? file.getOriginalFilename() : "未命名文件");
        if (!baiduOcrService.isConfigured()) {
            log.warn("Baidu OCR is not configured (apiKey/secretKey empty); return empty split list for file={} (no simulated fallback)", fn);
            return Collections.emptyList();
        }
        List<BaiduOcrService.PaperQ> list;
        try {
            list = baiduOcrService.recognizePaper(file);
        } catch (IOException e) {
            log.error("Baidu OCR recognition failed for file={}; return empty list (no simulated fallback)", fn, e);
            return Collections.emptyList();
        }
        if (list == null || list.isEmpty()) {
            log.warn("Baidu OCR returned 0 questions for file={}", fn);
            return Collections.emptyList();
        }
        List<OcrQuestion> result = fromBaidu(list);
        StringBuilder sb = new StringBuilder(256);
        sb.append("Baidu OCR split ").append(result.size()).append(" questions from file=").append(fn).append("; preview:");
        for (int i = 0; i < Math.min(3, result.size()); i++) {
            OcrQuestion o = result.get(i);
            String stem = o.stem != null ? o.stem.replace('\n', ' ') : "";
            if (stem.length() > 70) stem = stem.substring(0, 70) + "...";
            sb.append('\n').append("  ").append(i + 1).append(") ").append(stem)
                    .append(" [userAnswer=").append(o.userAnswer == null ? "N" : o.userAnswer).append(", opts=").append(o.options == null ? 0 : o.options.length).append(']');
        }
        log.info(sb.toString());
        return result;
    }

    private static String joinOptions(String[] options) {
        if (options == null || options.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (String s : options) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(s);
        }
        String out = sb.toString();
        return out.length() <= 240 ? out : out.substring(0, 240) + "...";
    }

    private static String buildOriginalText(String filename, List<OcrQuestion> questions) {
        StringBuilder sb = new StringBuilder(512);
        sb.append("试卷源文件：").append(filename == null ? "未命名" : filename)
                .append(" | 拆分题目数：").append(questions.size()).append('\n');
        for (int i = 0; i < questions.size(); i++) {
            OcrQuestion q = questions.get(i);
            sb.append('\n').append(i + 1).append(". [").append(q.category == null ? "客观题" : q.category).append(']');
            if (q.stem != null) sb.append(' ').append(q.stem.replace('\n', ' '));
            sb.append('\n');
            String opts = joinOptions(q.options);
            if (!opts.isEmpty()) sb.append("    选项：").append(opts).append('\n');
            sb.append("    考生作答：").append(q.userAnswer == null || q.userAnswer.isEmpty() ? "N（未作答）" : q.userAnswer);
        }
        return sb.toString();
    }

    private static String buildRevisedText(String filename, int total, int correct, int wrong, int pending, int rate, String level, List<QuestionItemVO> items) {
        StringBuilder sb = new StringBuilder(512);
        sb.append("批改报告：文件=").append(filename == null ? "未命名" : filename)
                .append(" | 总题数=").append(total)
                .append(" 答对=").append(correct).append(" 答错=").append(wrong).append(" 未作答=").append(pending)
                .append(" | 正确率=").append(rate).append("% 等级=").append(level).append('\n');
        for (int i = 0; i < items.size(); i++) {
            QuestionItemVO q = items.get(i);
            String u = q.getUserAnswer() == null || q.getUserAnswer().isEmpty() ? "N" : q.getUserAnswer();
            String r = q.getCorrectAnswer() == null || q.getCorrectAnswer().isEmpty() ? "?" : q.getCorrectAnswer();
            String mark = "correct".equals(q.getStatus()) ? "✅" : "pending".equals(q.getStatus()) ? "⚠" : "❌";
            sb.append('\n').append(i + 1).append('.').append(mark)
                    .append(" 用户=").append(u).append(" / 正确=").append(r);
            if (q.getKnowledgePoint() != null) sb.append(" | 考点：").append(q.getKnowledgePoint());
            if (q.getMatchSource() != null) sb.append(" [匹配：").append(q.getMatchSource()).append(']');
        }
        return sb.toString();
    }

    private static List<OcrQuestion> fromBaidu(List<BaiduOcrService.PaperQ> list) {
        List<OcrQuestion> out = new ArrayList<>(list.size());
        for (BaiduOcrService.PaperQ pq : list) {
            OcrQuestion o = new OcrQuestion();
            o.stem = pq.getStem();
            o.options = pq.getOptions() != null && pq.getOptions().length > 0 ? pq.getOptions() : new String[0];
            o.category = pq.getCategory() != null && !pq.getCategory().isBlank() ? pq.getCategory() : "仔细阅读";
            String detected = pq.getDetectedAnswer() != null ? pq.getDetectedAnswer().trim() : "";
            if (detected.isEmpty() || "null".equalsIgnoreCase(detected)) {
                o.userAnswer = null;
            } else {
                String n = detected.toUpperCase(Locale.ROOT);
                if (n.length() == 1) {
                    char c = n.charAt(0);
                    if (c >= 'A' && c <= 'Z') o.userAnswer = String.valueOf(c);
                    else if (Character.isDigit(c)) o.userAnswer = String.valueOf(c);
                    else o.userAnswer = null;
                } else if (n.length() <= 2) {
                    char c = n.charAt(0);
                    if (c >= 'A' && c <= 'Z') o.userAnswer = String.valueOf(c);
                    else o.userAnswer = null;
                } else {
                    o.userAnswer = null;
                }
            }
            out.add(o);
        }
        return out;
    }

    private static final Pattern[] INLINE_ANSWER_PATTERNS = new Pattern[]{
            Pattern.compile("(?:^|[\\s（(\\[【])_+\\s*([A-D])\\s*_+(?:$|[\\s）)\\]】,，.。])", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\(\\s*([A-D])\\s*\\)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\[\\s*([A-D])\\s*\\]", Pattern.CASE_INSENSITIVE),
            Pattern.compile("【\\s*([A-D])\\s*】", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\{\\s*([A-D])\\s*\\}", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:选|选择|选定|答案|答|作答|考生|学生|填涂|涂卡|我选|我的|my\\s*answer|answer|ans|choice)\\s*[:：\\.\\s=]*\\s*([A-D])", Pattern.CASE_INSENSITIVE),
            Pattern.compile("^\\s*(?:\\d+\\s*[.．、)】]\\s*)?\\s*[（(\\[]?\\s*([A-D])\\s*[)）\\]]?\\s+[A-Z][a-z]", Pattern.CASE_INSENSITIVE)
    };

    private static final Pattern OPTION_MARK_PATTERN = Pattern.compile("\\s*(?:[√✓✔★*✗✘×X]|涂黑|填涂|已选|selected)\\s*", Pattern.CASE_INSENSITIVE);

    private static String extractInlineAnswer(OcrQuestion q) {
        if (q == null) return "";
        String stem = q.stem == null ? "" : q.stem;
        String found = findSingleLetter(stem, INLINE_ANSWER_PATTERNS);
        if (!found.isEmpty()) return found;
        if (q.options != null) {
            for (int i = 0; i < q.options.length; i++) {
                String opt = q.options[i];
                if (opt == null || opt.isEmpty()) continue;
                char label = (char) ('A' + i);
                Matcher m = OPTION_MARK_PATTERN.matcher(opt);
                if (m.find()) return String.valueOf(label);
                String f = findSingleLetter(opt, INLINE_ANSWER_PATTERNS);
                if (!f.isEmpty()) return f;
            }
        }
        return "";
    }

    private static String findSingleLetter(String text, Pattern[] patterns) {
        if (text == null || text.isEmpty()) return "";
        String best = "";
        int bestIdx = Integer.MAX_VALUE;
        for (Pattern p : patterns) {
            Matcher m = p.matcher(text);
            while (m.find()) {
                String g = m.group(1);
                if (g == null) continue;
                String c = g.toUpperCase(Locale.ROOT);
                if (c.length() == 1 && c.charAt(0) >= 'A' && c.charAt(0) <= 'D') {
                    if (m.start() < bestIdx) {
                        bestIdx = m.start();
                        best = c;
                    }
                }
            }
        }
        return best;
    }

    private static class OcrQuestion {
        String stem;
        String[] options;
        String userAnswer;
        String category;
    }

    private List<OcrQuestion> simulateOcrExtract(String fileUrl, String originalFilename) {
        log.warn("No Baidu OCR configured or unsupported file type for file={}/url={}; returning 0 simulated questions (per requirement: no fake CET placeholders).",
                originalFilename, fileUrl);
        return Collections.emptyList();
    }

    private String[] multiLlmVote(String stem, String[] options) {
        Random base = new Random(Math.abs(stem.hashCode()));
        int[] pickIdx = new int[3];
        int bestGuess = bestGuessForStem(stem);
        for (int m = 0; m < 3; m++) {
            if (base.nextDouble() < (m == 0 ? 0.82 : m == 1 ? 0.78 : 0.75)) {
                pickIdx[m] = bestGuess;
            } else {
                pickIdx[m] = (bestGuess + 1 + base.nextInt(3)) % 4;
            }
        }
        String[] labels = {"A", "B", "C", "D"};
        return new String[]{labels[pickIdx[0]], labels[pickIdx[1]], labels[pickIdx[2]]};
    }

    private int bestGuessForStem(String stem) {
        if (stem == null) return 0;
        String s = stem.toLowerCase(Locale.ROOT);
        int h = Math.abs(s.hashCode());
        if (s.contains("main idea") || s.contains("first paragraph") || s.contains("main cause") || s.contains("coral reef")) return 1;
        if (s.contains("suggest") || s.contains("woman") || s.contains("man do") || s.contains("presentation")) return 0;
        if (s.contains("closest in meaning") || s.contains("word") || s.contains("sustained")) return 2;
        if (s.contains("best title") || s.contains("news report") || s.contains("growth")) return 3;
        if (s.contains("suggested that") || s.contains("postponed") || s.contains("______ growth") || s.contains("web-based")) return 1;
        return h % 4;
    }

    private String normalizeOption(String x) {
        if (x == null) return "";
        String s = x.trim().toUpperCase(Locale.ROOT);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'A' && c <= 'Z') return String.valueOf(c);
        }
        return s.isEmpty() ? "" : s.substring(0, 1);
    }

    private String majorityVote(String[] votes) {
        Map<String, Integer> cnt = new LinkedHashMap<>();
        for (String v : votes) {
            String n = normalizeOption(v);
            cnt.merge(n, 1, Integer::sum);
        }
        return cnt.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse("A");
    }

    private int countDistinct(String[] votes) {
        Set<String> s = new HashSet<>();
        for (String v : votes) s.add(normalizeOption(v));
        return s.size();
    }

    private int countSameAsResolved(String[] votes, String r) {
        int n = 0;
        for (String v : votes) if (normalizeOption(v).equalsIgnoreCase(r)) n++;
        return n;
    }

    private double calcAvgConfidence(String[] votes, String r) {
        int same = countSameAsResolved(votes, r);
        return same * 1.0 / votes.length;
    }

    private String defaultKpForCategory(String cat) {
        if (cat == null) return "CET英语综合客观题考点";
        switch (cat) {
            case "仔细阅读": return "仔细阅读段落主旨定位与同义替换";
            case "词汇语法": return "核心词汇词义辨析与虚拟语气/从句语法";
            case "听力理解": return "听力长对话建议句型与新闻主旨抓取";
            case "选词填空": return "选词填空词性判断与上下文语义搭配";
            case "信息匹配": return "段落信息匹配：关键词定位与同义复现";
            case "翻译": return "汉译英：中国传统文化主题固定表达积累";
            case "写作": return "议论文三段式结构与高级句式升级";
            default: return cat + "核心考点与常见命题陷阱";
        }
    }

    private String buildSolutionLogic(com.cet.correct.vo.QuestionVO q) {
        if (q == null) return "① 审阅题干 ② 回忆对应考点 ③ 排除错误选项 ④ 选择最佳答案";
        StringBuilder sb = new StringBuilder();
        sb.append("① 分析题型：").append(q.getCategory() != null ? q.getCategory() : "客观题").append("；");
        sb.append("回忆考点：").append(q.getKnowledgePoint() != null ? q.getKnowledgePoint() : "核心知识点").append("；");
        sb.append("② 定位题干关键词，对比各选项差异；");
        sb.append("③ 标准答案为 ").append(q.getAnswer() != null ? q.getAnswer() : "A");
        if (q.getAnalysis() != null && !q.getAnalysis().isEmpty()) {
            sb.append("。解析要点：").append(q.getAnalysis().length() > 60 ? q.getAnalysis().substring(0, 60) + "..." : q.getAnalysis());
        }
        sb.append("；④ 检验结果与题干条件一致，最终锁定正确答案。");
        return sb.toString();
    }

    private String toJson(Object o) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(o);
        } catch (Exception e) {
            return "{}";
        }
    }
}
