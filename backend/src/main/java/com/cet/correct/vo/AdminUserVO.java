package com.cet.correct.vo;

import lombok.Data;

@Data
public class AdminUserVO {
    private Long id;
    private String avatar;
    private String username;
    private String phone;
    private String examType;
    private Integer userTarget;
    private String examTime;
    private Long answerCount;
    private Long mistakeCount;
    private String lastActiveTime;
}
