package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.dto.LoginRequest;
import com.cet.correct.dto.LoginResponse;
import com.cet.correct.dto.RegisterRequest;
import com.cet.correct.service.UserService;
import com.cet.correct.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest req) {
        if (!StringUtils.hasText(req.getAccount()) || !StringUtils.hasText(req.getPassword())) {
            return Result.error(400, "请输入账号和密码");
        }
        LoginResponse resp = userService.login(req.getAccount(), req.getPassword());
        if (resp == null) {
            return Result.error(401, "账号或密码错误");
        }
        return Result.success("登录成功", resp);
    }

    @PostMapping("/register")
    public Result<UserInfoVO> register(@RequestBody RegisterRequest req) {
        if (!StringUtils.hasText(req.getPhone())) {
            return Result.error(400, "请输入手机号");
        }
        if (!StringUtils.hasText(req.getPassword())) {
            return Result.error(400, "请输入密码");
        }
        if (req.getPassword().length() < 6 || req.getPassword().length() > 20) {
            return Result.error(400, "密码长度应为6-20位");
        }
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            return Result.error(400, "两次输入的密码不一致");
        }
        if (req.getAgreed() == null || !req.getAgreed()) {
            return Result.error(400, "请先阅读并同意《用户服务协议》和《隐私政策》");
        }
        String phone = req.getPhone().trim();
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error(400, "请输入有效的手机号");
        }
        UserInfoVO vo = userService.register(req);
        if (vo == null) {
            return Result.error(409, "该用户名或手机号已被注册");
        }
        return Result.success("注册成功", vo);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
