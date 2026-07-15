package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.service.AiChatService;
import com.cet.correct.vo.AiChatMessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai-chat")
@RequiredArgsConstructor
public class AiChatController {
    private final AiChatService aiChatService;

    @GetMapping("/history")
    public Result<List<AiChatMessageVO>> getHistory() {
        return Result.success(aiChatService.getHistory());
    }

    @PostMapping("/send")
    public Result<AiChatMessageVO> sendMessage(@RequestBody Map<String, String> params) {
        String content = params.getOrDefault("content", "");
        String messageType = params.getOrDefault("messageType", "text");
        return Result.success(aiChatService.sendMessage(content, messageType));
    }

    @PostMapping("/send-image")
    public Result<AiChatMessageVO> sendImage(@RequestParam("file") MultipartFile file) {
        return Result.success(aiChatService.sendMessage("[图片问题 - " + file.getOriginalFilename() + "]", "image"));
    }

    @DeleteMapping("/clear")
    public Result<Void> clearHistory() {
        aiChatService.clearHistory();
        return Result.success();
    }
}
