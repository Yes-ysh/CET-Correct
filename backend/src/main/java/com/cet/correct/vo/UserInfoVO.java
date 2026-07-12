package com.cet.correct.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UserInfoVO implements Serializable {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private Integer examType;
    private Integer targetScore;
    private LocalDate examDate;
    private Integer dailyStudyTime;
    private Integer studyProgress;
    private Integer masteryLevel;
    private Integer daysRemaining;
}
