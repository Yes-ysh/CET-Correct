package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.service.CorrectionService;
import com.cet.correct.service.MistakeService;
import com.cet.correct.vo.CorrectionResultVO;
import com.cet.correct.vo.CorrectionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/correction")
@RequiredArgsConstructor
public class CorrectionController {
    private final CorrectionService correctionService;
    private final MistakeService mistakeService;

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

    @PostMapping("/upload/image")
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> data = new HashMap<>();
        data.put("fileUrl", "https://picsum.photos/600/800");
        data.put("recognizedText", "[OCR识别文本示例内容 - 已识别作文内容]");
        data.put("ocrSuccess", true);
        return Result.success("图片上传并识别成功", data);
    }

    @PostMapping("/photo/correct")
    public Result<CorrectionResultVO> correctByPhoto(@RequestParam("file") MultipartFile file) {
        String fileUrl = "https://picsum.photos/600/800";
        return Result.success("拍照批改完成", correctionService.correctPaperByPhoto(fileUrl));
    }

    @PostMapping("/photo/correctByUrl")
    public Result<CorrectionResultVO> correctByPhotoUrl(@RequestBody Map<String, String> params) {
        String fileUrl = params.getOrDefault("fileUrl", "");
        return Result.success("拍照批改完成", correctionService.correctPaperByPhoto(fileUrl));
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
    public Result<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> data = new HashMap<>();
        data.put("fileName", file.getOriginalFilename());
        data.put("fileSize", file.getSize());
        data.put("extractedText", "[文档提取文本内容]");
        return Result.success("文件上传并提取成功", data);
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
}
