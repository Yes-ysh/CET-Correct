package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.entity.User;
import com.cet.correct.service.UserService;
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
    public Result<User> getCurrentUser() {
        return Result.success(userService.getCurrentUser());
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @PutMapping
    public Result<User> update(@RequestBody User user) {
        return Result.success(userService.update(user));
    }

    @PutMapping("/goal")
    public Result<User> updateGoal(@RequestBody User user) {
        return Result.success(userService.updateGoalConfig(user));
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        User user = userService.getCurrentUser();
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("todayProgress", user.getStudyProgress());
        data.put("daysRemaining", user.getDaysRemaining());
        Map<String, Integer> correction = new HashMap<>();
        correction.put("score", 86);
        correction.put("correctRate", 72);
        correction.put("correct", 18);
        correction.put("wrong", 3);
        data.put("latestCorrection", correction);
        return Result.success(data);
    }
}
