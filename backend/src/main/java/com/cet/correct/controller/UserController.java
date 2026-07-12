package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.service.UserService;
import com.cet.correct.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/current")
    public Result<UserInfoVO> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    @GetMapping("/{id}")
    public Result<UserInfoVO> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @PutMapping
    public Result<UserInfoVO> update(@RequestBody UserInfoVO vo) {
        return Result.success(userService.update(vo));
    }

    @PutMapping("/goal")
    public Result<UserInfoVO> updateGoal(@RequestBody UserInfoVO vo) {
        return Result.success(userService.updateGoalConfig(vo));
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        UserInfoVO user = userService.getCurrentUser();
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("todayProgress", user.getStudyProgress());
        data.put("daysRemaining", user.getDaysRemaining());
        Map<String, Integer> c = new HashMap<>();
        c.put("score", 86);
        c.put("correctRate", 72);
        c.put("correct", 18);
        c.put("wrong", 3);
        data.put("latestCorrection", c);
        return Result.success(data);
    }
}
