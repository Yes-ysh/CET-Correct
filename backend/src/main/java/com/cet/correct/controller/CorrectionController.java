package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.entity.Correction;
import com.cet.correct.service.CorrectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/correction")
@RequiredArgsConstructor
public class CorrectionController {
    private final CorrectionService correctionService;

    @PostMapping("/essay")
    public Result<Correction> correctEssay(@RequestBody Map<String, String> params) {
        String content = params.getOrDefault("content", "");
        String inputType = params.getOrDefault("inputType", "manual");
        return Result.success(correctionService.correctEssay(content, inputType));
    }

    @PostMapping("/translation")
    public Result<Correction> correctTranslation(@RequestBody Map<String, String> params) {
        String content = params.getOrDefault("content", "");
        String inputType = params.getOrDefault("inputType", "manual");
        return Result.success(correctionService.correctTranslation(content, inputType));
    }

    @PostMapping("/objective")
    public Result<Correction> correctObjective(@RequestBody Map<String, String> params) {
        String answers = params.getOrDefault("answers", "");
        String correctAnswers = params.getOrDefault("correctAnswers", "");
        return Result.success(correctionService.correctObjective(answers, correctAnswers));
    }

    @PostMapping("/upload/image")
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("fileUrl", "https://picsum.photos/600/800");
        data.put("recognizedText", "[OCR识别文本示例内容 - 已识别作文内容]");
        data.put("ocrSuccess", true);
        return Result.success("图片上传并识别成功", data);
    }

    @PostMapping("/upload/file")
    public Result<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("fileName", file.getOriginalFilename());
        data.put("fileSize", file.getSize());
        data.put("extractedText", "[文档提取文本内容]");
        return Result.success("文件上传并提取成功", data);
    }

    @GetMapping("/{id}")
    public Result<Correction> getById(@PathVariable Long id) {
        return Result.success(correctionService.getById(id));
    }

    @GetMapping("/list")
    public Result<List<Correction>> list(@RequestParam(required = false) String type) {
        return Result.success(correctionService.listByType(type));
    }

    @GetMapping("/latest")
    public Result<Correction> getLatest() {
        return Result.success(correctionService.getLatest());
    }
}
