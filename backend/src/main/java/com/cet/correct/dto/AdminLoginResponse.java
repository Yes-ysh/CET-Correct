package com.cet.correct.dto;

import lombok.Data;

@Data
public class AdminLoginResponse {
    private String token;
    private Long expireSeconds;
}
