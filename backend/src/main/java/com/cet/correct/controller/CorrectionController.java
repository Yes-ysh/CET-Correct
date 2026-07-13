package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.service.BaiduOcrService;
import com.cet.correct.service.CorrectionService;
import com.cet.correct.service.MistakeService;
import com.cet.correct.vo.CorrectionResultVO;
import com.cet.correct.vo.CorrectionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/correction")
@RequiredArgsConstructor
public class CorrectionController {
    private final CorrectionService correctionService;
    private final MistakeService mistakeService;
    private final BaiduOcrService baiduOcrService;

    @PostMapping("/essay")
    public Result<CorrectionVO> correctEssay(@RequestBody Map<String, String> params) {
        String content = params.getOrDefault("content", "");
        String inputType = params.getOrDefault("inputType", "manual");
        return Result.success(correctionService.correctEssay(content, inputType));
    }

    @PostMapping("/translation")
    public Result<CorrectionVO> correctTranslation(@RequestBody Map<String, String> params) {
        String content = params.getOrDefault("content", "");
        String inputType = params.getOrDefault("inputType", "manual");
        return Result.success(correctionService.correctTranslation(content, inputType));
    }

    @PostMapping("/objective")
    public Result<CorrectionVO> correctObjective(@RequestBody Map<String, String> params) {
        String answers = params.getOrDefault("answers", "");
        String correctAnswers = params.getOrDefault("correctAnswers", "");
        return Result.success(correctionService.correctObjective(answers, correctAnswers));
    }

    // ========== 作文拍照批改：手写OCR→自动批改 ==========
    @PostMapping("/essay/photo")
    public Result<Map<String, Object>> correctEssayByPhoto(@RequestParam("file") MultipartFile file) throws IOException {
        String fn = file != null && file.getOriginalFilename() != null ? file.getOriginalFilename() : "essay-photo";
        BaiduOcrService.HandwritingResult hw = baiduOcrService.recognizeHandwriting(file, "essay");
        String text = hw != null ? hw.fullText() : "";
        CorrectionVO vo = correctionService.correctEssay(text != null ? text : "", "photo");
        if (vo != null && vo.getOriginalContent() == null) vo.setOriginalContent(text);
        Map<String, Object> data = new HashMap<>();
        data.put("correction", vo);
        data.put("handwriting", hw);
        data.put("fileName", fn);
        data.put("fileSize", file != null ? file.getSize() : 0);
        String msg;
        if (hw == null || hw.wordsResultNum() <= 0) {
            msg = "作文图片上传成功，但手写识别未提取出可批改文本，请换更清晰的手写图片";
        } else {
            msg = "作文手写识别并批改完成：共识别 " + hw.wordsResultNum() + " 行文本";
        }
        return Result.success(msg, data);
    }

    // ========== 翻译拍照批改：手写OCR→自动批改 ==========
    @PostMapping("/translation/photo")
    public Result<Map<String, Object>> correctTranslationByPhoto(@RequestParam("file") MultipartFile file) throws IOException {
        String fn = file != null && file.getOriginalFilename() != null ? file.getOriginalFilename() : "translation-photo";
        BaiduOcrService.HandwritingResult hw = baiduOcrService.recognizeHandwriting(file, "translation");
        String text = hw != null ? hw.fullText() : "";
        CorrectionVO vo = correctionService.correctTranslation(text != null ? text : "", "photo");
        if (vo != null && vo.getOriginalContent() == null) vo.setOriginalContent(text);
        Map<String, Object> data = new HashMap<>();
        data.put("correction", vo);
        data.put("handwriting", hw);
        data.put("fileName", fn);
        data.put("fileSize", file != null ? file.getSize() : 0);
        String msg;
        if (hw == null || hw.wordsResultNum() <= 0) {
            msg = "翻译图片上传成功，但手写识别未提取出可批改文本，请换更清晰的手写图片";
        } else {
            msg = "翻译手写识别并批改完成：共识别 " + hw.wordsResultNum() + " 行文本";
        }
        return Result.success(msg, data);
    }

    // ========== 拍照上传（识别预览）：支持 scene 参数选择 handwriting ==========
    @PostMapping("/upload/image")
    public Result<Map<String, Object>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "scene", required = false) String scene) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("fileName", file.getOriginalFilename());
        data.put("fileSize", file.getSize());
        data.put("fileUrl", null);
        String recognized = "";
        boolean ocrOk = false;
        BaiduOcrService.HandwritingResult hw = null;
        if (baiduOcrService.isConfigured()) {
            if ("essay".equalsIgnoreCase(scene) || "translation".equalsIgnoreCase(scene)) {
                // 作文/翻译手写场景 → handwriting 接口
                hw = baiduOcrService.recognizeHandwriting(file, scene);
                recognized = hw != null && hw.fullText() != null ? hw.fullText() : "";
                ocrOk = hw != null && hw.wordsResultNum() > 0;
                data.put("handwriting", hw);
                data.put("ocrEngine", "handwriting");
                data.put("scene", scene);
            } else {
                // 原有试卷/客观题 → paper_cut_edu
                BaiduOcrService.SplitPaperResult r = baiduOcrService.recognizePaperFull(file, null);
                StringBuilder sb = new StringBuilder();
                if (r.questions() != null) {
                    for (BaiduOcrService.SplitQ q : r.questions()) {
                        if (sb.length() > 0) sb.append('\n');
                        if (q.stem() != null) sb.append(q.stem());
                        if (q.options() != null) for (String o : q.options()) sb.append('\n').append(o);
                        if (q.detectedAnswer() != null && !q.detectedAnswer().isEmpty()) sb.append("\n[答案] ").append(q.detectedAnswer());
                    }
                }
                recognized = sb.toString();
                ocrOk = r.qusResultNum() > 0;
                data.put("ocrEngine", "paper_cut_edu");
            }
        }
        data.put("recognizedText", recognized);
        data.put("ocrSuccess", ocrOk || (recognized != null && !recognized.isEmpty()));
        return Result.success((data.containsKey("ocrSuccess") && Boolean.TRUE.equals(data.get("ocrSuccess")))
                ? "图片上传成功，OCR识别" + (ocrOk ? ocrOk : "") + "题"
                : "图片上传成功（未配置百度OCR密钥或未识别到文本）", data);
    }

    @PostMapping("/photo/correct")
    public Result<CorrectionResultVO> correctByPhoto(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "answers", required = false) List<String> answers) {
        String name = file != null ? file.getOriginalFilename() : "未命名试卷";
        return Result.success("拍照批改完成", correctionService.correctObjectiveFromHomework(file, null, answers, name));
    }

    @PostMapping("/photo/correctByUrl")
    public Result<CorrectionResultVO> correctByPhotoUrl(@RequestBody Map<String, String> params) {
        String fileUrl = params.getOrDefault("fileUrl", "");
        return Result.success("（兼容旧端点）URL批改已返回空结果；请改用 /homework/objective-correct 或 /split-paper 传文件",
                correctionService.correctPaperByPhoto(fileUrl));
    }

    @GetMapping("/result/{id}")
    public Result<CorrectionResultVO> getResultById(@PathVariable Long id) {
        return Result.success(correctionService.getResultById(id));
    }

    @GetMapping("/result/latest")
    public Result<CorrectionResultVO> getLatestResult() {
        return Result.success(correctionService.getLatestResult());
    }

    @PostMapping("/result/addMistake")
    public Result<Map<String, Object>> addQuestionToMistake(@RequestBody Map<String, Object> params) {
        Long questionId = params.get("questionId") != null ? Long.valueOf(params.get("questionId").toString()) : null;
        String userAnswer = params.get("userAnswer") != null ? params.get("userAnswer").toString() : "";
        String correctAnswer = params.get("correctAnswer") != null ? params.get("correctAnswer").toString() : "";
        String errorType = params.get("errorType") != null ? params.get("errorType").toString() : "拍照批改错题";
        mistakeService.addToErrorBook(questionId != null ? questionId : 999L, userAnswer, correctAnswer, errorType);
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        return Result.success("已加入错题本", res);
    }

    @PostMapping("/upload/file")
    public Result<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        Map<String, Object> data = new HashMap<>();
        data.put("fileName", file.getOriginalFilename());
        data.put("fileSize", file.getSize());
        String extracted = "";
        if (baiduOcrService.isConfigured()) {
            BaiduOcrService.SplitPaperResult r = baiduOcrService.recognizePaperFull(file, null);
            StringBuilder sb = new StringBuilder();
            if (r.questions() != null) {
                for (BaiduOcrService.SplitQ q : r.questions()) {
                    if (sb.length() > 0) sb.append("\n\n");
                    if (q.stem() != null) sb.append(q.stem());
                    if (q.options() != null) for (String o : q.options()) sb.append('\n').append(o);
                    if (q.detectedAnswer() != null && !q.detectedAnswer().isEmpty()) sb.append("\n[识别作答] ").append(q.detectedAnswer());
                }
            }
            extracted = sb.toString();
        }
        data.put("extractedText", extracted);
        return Result.success((extracted == null || extracted.isEmpty())
                ? "文件上传成功（未配置OCR或未识别到可拆分题目）"
                : "文件上传成功，OCR已拆分出文档题目文本", data);
    }

    @GetMapping("/{id}")
    public Result<CorrectionVO> getById(@PathVariable Long id) {
        return Result.success(correctionService.getById(id));
    }

    @GetMapping("/list")
    public Result<List<CorrectionVO>> list(@RequestParam(required = false) String type) {
        return Result.success(correctionService.listByType(type));
    }

    @GetMapping("/latest")
    public Result<CorrectionVO> getLatest() {
        return Result.success(correctionService.getLatest());
    }

    @PostMapping("/homework/objective-correct")
    public Result<CorrectionResultVO> homeworkObjectiveCorrect(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "paperId", required = false) String paperId,
            @RequestParam(value = "answers", required = false) List<String> answers) {
        String name = file != null ? file.getOriginalFilename() : "未命名试卷";
        return Result.success("拍照作业台批改完成", correctionService.correctObjectiveFromHomework(file, paperId, answers, name));
    }

    @PostMapping("/split-paper")
    public Result<BaiduOcrService.SplitPaperResult> splitPaper(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "pdfPageNum", required = false) Integer pdfPageNum) throws IOException {
        BaiduOcrService.SplitPaperResult r = baiduOcrService.recognizePaperFull(file, pdfPageNum);
        return Result.success("试卷切题完成", r);
    }
}
