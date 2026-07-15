package com.cet.correct.controller;

import com.cet.correct.common.PageResult;
import com.cet.correct.common.Result;
import com.cet.correct.service.BaiduOcrService;
import com.cet.correct.service.QuestionBankService;
import com.cet.correct.vo.MatchKnowledgeVO;
import com.cet.correct.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/question")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionBankService questionBankService;
    private final BaiduOcrService baiduOcrService;

    @GetMapping("/{id}")
    public Result<QuestionVO> getById(@PathVariable Long id) {
        return Result.success(questionBankService.getById(id));
    }

    @GetMapping("/page")
    public Result<PageResult<QuestionVO>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer examType,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(questionBankService.page(current, size, type, category, examType, difficulty, status, keyword));
    }

    @GetMapping("/list")
    public Result<List<QuestionVO>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer examType) {
        return Result.success(questionBankService.list(type, examType));
    }

    @PostMapping
    public Result<QuestionVO> save(@RequestBody QuestionVO vo) {
        return Result.success(questionBankService.save(vo));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionBankService.delete(id);
        return Result.success();
    }

    @GetMapping("/my-uploaded")
    public Result<List<QuestionVO>> getMyUploaded() {
        return Result.success(questionBankService.getMyUploaded(1L));
    }

    private List<QuestionVO> splitQToVO(BaiduOcrService.SplitPaperResult r) {
        List<QuestionVO> list = new ArrayList<>();
        if (r == null || r.getQuestions() == null) return list;
        int idx = 0;
        for (BaiduOcrService.SplitQ q : r.getQuestions()) {
            idx++;
            QuestionVO vo = new QuestionVO();

            String[] optsArray = q.getOptions();
            List<String> optsList = (optsArray != null) ? Arrays.asList(optsArray) : null;

            String category = (q.getCategory() != null && !q.getCategory().isEmpty())
                    ? q.getCategory()
                    : inferCategory(q.getStem(),optsList, idx);
            vo.setCategory(category);
            vo.setType(toTypeCode(category));
            String stem = firstLine(q.getStem(), 220);
            vo.setTitle(stem != null && !stem.isEmpty() ? stem : ("识别题目 " + idx));
            if (category.equals("翻译") || category.equals("作文")) {
                vo.setContent(q.getStem());
            } else {
                vo.setContent(q.getStem());
            }
            String[] opts = q.getOptions();
            if (opts != null && opts.length > 0) {
                vo.setOptions(String.join("|", opts));
            }

            if (q.getDetectedAnswer() != null && !q.getDetectedAnswer().isBlank()
                    && !"N".equalsIgnoreCase(q.getDetectedAnswer().trim())) {
                vo.setAnswer(q.getDetectedAnswer().trim().toUpperCase(Locale.ROOT));
            } else {
                vo.setAnswer(extractAnswerFromTail(q.getStem()));
            }
            vo.setScore(defaultScoreFor(category));
            vo.setDifficulty(2);
            vo.setSource("OCR导入");
            vo.setUserId(1L);
            vo.setExamType(2);
            vo.setStatus(1);
            list.add(vo);
        }
        return list;
    }

    private String firstLine(String s, int max) {
        if (s == null) return null;
        String t = s.trim();
        int nl = t.indexOf('\n');
        if (nl > 0) t = t.substring(0, nl);
        return t.length() <= max ? t : t.substring(0, max) + "...";
    }

    private String extractAnswerFromTail(String stem) {
        if (stem == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?i)(?:正确)?答案\\s*[:：]\\s*([A-HN])")
                .matcher(stem);
        if (m.find()) return m.group(1).toUpperCase(Locale.ROOT);
        return null;
    }

    private String inferCategory(String stem, List<String> opts, int idx) {
        if (stem == null) stem = "";
        String s = stem.toLowerCase(Locale.ROOT);
        if (s.contains("茶文化") || s.contains("翻译") || s.contains("中国的")
                || (opts == null || opts.isEmpty())
                && s.length() > 60 && !s.matches(".*[A-H]\\).*")) {
            if (s.contains("作文") || s.contains("write") || s.contains("essay")
                    || s.contains("online learning") && (opts == null || opts.size() < 2)) {
                return "作文";
            }
            if (s.length() > 40) return "翻译";
        }
        if (opts != null) {
            boolean lettered = opts.stream().allMatch(o -> o.matches("(?s)\\s*[A-H][\\)\\.、:：].*"));
            if (lettered) {
                if (opts.size() >= 5 && opts.size() <= 8) return "选词填空";
                if (opts.size() == 4) {
                    if (s.contains("what can we learn") || s.contains("main idea")
                            || s.contains("according to") || s.contains("passage")
                            || s.contains("paragraph") || s.contains("author")) {
                        return "仔细阅读";
                    }
                    return "信息匹配";
                }
                if (opts.size() == 10) return "信息匹配";
            }
        }
        if (s.contains("听力") || s.contains("conversation") || s.contains("news report")) return "听力";
        return idx % 2 == 0 ? "仔细阅读" : "信息匹配";
    }

    private String toTypeCode(String category) {
        if (category == null) return "reading";
        switch (category) {
            case "仔细阅读": return "reading";
            case "信息匹配": return "info_matching";
            case "选词填空": return "cloze";
            case "听力": return "listening";
            case "翻译": return "translation";
            case "作文": return "essay";
            default: return "reading";
        }
    }

    private BigDecimal defaultScoreFor(String category) {
        switch (category) {
            case "仔细阅读": return new BigDecimal("14.2");
            case "信息匹配": case "听力": return new BigDecimal("7.1");
            case "选词填空": return new BigDecimal("3.6");
            case "翻译": return new BigDecimal("106.5");
            case "作文": return new BigDecimal("15.0");
            default: return new BigDecimal("10");
        }
    }

    @PostMapping("/upload/image")
    public Result<Map<String, Object>> uploadByImage(@RequestParam("file") MultipartFile file) throws IOException {
        Map<String, Object> data = new HashMap<>();
        int n = 0;
        List<QuestionVO> saved = Collections.emptyList();
        String msg;
        BaiduOcrService.SplitPaperResult r = null;
        if (baiduOcrService.isConfigured()) {
            r = baiduOcrService.recognizePaperFull(file, null);
            List<QuestionVO> vos = splitQToVO(r);
            n = vos.size();
            if (!vos.isEmpty()) saved = questionBankService.saveOcrBatch(vos);
        }
        if (!baiduOcrService.isConfigured()) {
            msg = "上传成功（未配置百度OCR，已跳过识别与入库）";
        } else if (n == 0) {
            msg = "上传成功，但OCR未拆分出可入库的题目，请尝试更清晰的题目图片";
        } else {
            msg = "上传成功！百度OCR共识别 " + n + " 道题目，已自动入库到公共题库";
        }
        data.put("fileName", file.getOriginalFilename());
        data.put("fileUrl", null);
        data.put("message", msg);
        data.put("recognized", n > 0);
        data.put("questionCount", n);
        data.put("savedQuestions", saved);
        return Result.success(msg, data);
    }

    @PostMapping("/upload/file")
    public Result<Map<String, Object>> uploadByFile(@RequestParam("file") MultipartFile file) throws IOException {
        Map<String, Object> data = new HashMap<>();
        int n = 0;
        List<QuestionVO> saved = Collections.emptyList();
        String msg;
        if (baiduOcrService.isConfigured()) {
            BaiduOcrService.SplitPaperResult r = baiduOcrService.recognizePaperFull(file, null);
            List<QuestionVO> vos = splitQToVO(r);
            n = vos.size();
            if (!vos.isEmpty()) saved = questionBankService.saveOcrBatch(vos);
        }
        if (!baiduOcrService.isConfigured()) {
            msg = "文档上传成功（未配置百度OCR，已跳过识别与入库）";
        } else if (n == 0) {
            msg = "文档上传成功，但OCR未拆分出可入库的题目";
        } else {
            msg = "文档上传成功！百度OCR共解析出 " + n + " 道题目，已自动入库";
        }
        data.put("fileName", file.getOriginalFilename());
        data.put("fileSize", file.getSize());
        data.put("message", msg);
        data.put("parsed", n > 0);
        data.put("questionCount", n);
        data.put("savedQuestions", saved);
        return Result.success(msg, data);
    }

    @PostMapping("/save-batch")
    public Result<Map<String, Object>> saveBatch(@RequestBody List<QuestionVO> vos) {
        Map<String, Object> data = new HashMap<>();
        if (vos == null || vos.isEmpty()) {
            data.put("count", 0);
            data.put("savedQuestions", Collections.emptyList());
            return Result.success("没有要保存的题目", data);
        }
        List<QuestionVO> saved = questionBankService.saveOcrBatch(vos);
        data.put("count", saved.size());
        data.put("savedQuestions", saved);
        return Result.success("已批量保存 " + saved.size() + " 道题目", data);
    }

    @GetMapping("/compose-page")
    public Result<Map<String, Object>> composeQuestionPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer examType,
            @RequestParam(required = false) List<String> categories,
            @RequestParam(required = false) String difficultyLevel,
            @RequestParam(required = false) String knowledgeTag,
            @RequestParam(required = false) String keyword) {
        PageResult<QuestionVO> page = questionBankService.composeQuestionPage(
                current, size, examType, categories, difficultyLevel, knowledgeTag, keyword);
        Map<String, Object> data = new HashMap<>();
        data.put("page", page);
        data.put("totalCount", questionBankService.countTotal(examType));
        return Result.success(data);
    }

    @PostMapping("/match-knowledge/batch")
    public Result<Map<String, MatchKnowledgeVO>> matchKnowledgeBatch(@RequestBody List<String> stems) {
        return Result.success(questionBankService.matchKnowledgeBatch(stems));
    }

    @PostMapping("/match-knowledge")
    public Result<MatchKnowledgeVO> matchKnowledge(@RequestBody Map<String, String> body) {
        return Result.success(questionBankService.matchKnowledge(body.get("stem")));
    }
}
