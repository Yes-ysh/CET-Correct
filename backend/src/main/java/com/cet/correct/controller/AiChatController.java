package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.entity.AiChat;
import com.cet.correct.service.AiChatService;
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
    public Result<List<AiChat>> getHistory() {
        return Result.success(aiChatService.getHistory());
    }

    @PostMapping("/send")
    public Result<AiChat> sendMessage(@RequestBody Map<String, String> params) {
        String content = params.getOrDefault("content", "");
        String messageType = params.getOrDefault("messageType", "text");
        return Result.success(aiChatService.sendMessage(content, messageType));
    }

    @PostMapping("/send-image")
    public Result<AiChat> sendImage(@RequestParam("file") MultipartFile file) {
        AiChat reply = aiChatService.sendMessage("[图片问题 - " + file.getOriginalFilename() + "]", "image");
        return Result.success(reply);
    }

    @DeleteMapping("/clear")
    public Result<Void> clearHistory() {
        aiChatService.clearHistory();
        return Result.success();
    }
}
