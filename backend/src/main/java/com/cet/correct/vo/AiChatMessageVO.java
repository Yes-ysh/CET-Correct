package com.cet.correct.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** AI 聊天消息视图（兼容前端 role/content 格式） */
@Data
public class AiChatMessageVO {
    private Long id;
    private Long userId;
    private String role;
    private String content;
    private String messageType;
    private LocalDateTime createdAt;
}
