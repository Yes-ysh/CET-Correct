package com.cet.correct.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class RegisterRequest implements Serializable {
    private String nickname;
    private String phone;
    private String username;
    private String password;
    private String confirmPassword;
    private Boolean agreed;
}
