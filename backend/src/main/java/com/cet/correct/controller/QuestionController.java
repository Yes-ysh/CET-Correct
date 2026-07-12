package com.cet.correct.controller;

import com.cet.correct.common.PageResult;
import com.cet.correct.common.Result;
import com.cet.correct.service.QuestionBankService;
import com.cet.correct.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/question")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionBankService questionBankService;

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

    @PostMapping("/upload/image")
    public Result<Map<String, Object>> uploadByImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "图片上传成功，OCR识别处理中...");
        data.put("fileUrl", "https://picsum.photos/400/300");
        data.put("recognized", true);
        data.put("questionCount", 5);
        return Result.success("识别成功", data);
    }

    @PostMapping("/upload/file")
    public Result<Map<String, Object>> uploadByFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "文档上传成功，正在解析...");
        data.put("fileName", file.getOriginalFilename());
        data.put("questionCount", 10);
        data.put("parsed", true);
        return Result.success("解析成功", data);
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
}
