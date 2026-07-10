package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.User;
import com.cet.correct.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;

    public User getCurrentUser() {
        return userMapper.selectById(1L);
    }

    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    public List<User> list() {
        return userMapper.selectList(null);
    }

    public User update(User user) {
        userMapper.updateById(user);
        return user;
    }

    public User updateGoalConfig(User user) {
        User existing = getCurrentUser();
        if (user.getExamType() != null) existing.setExamType(user.getExamType());
        if (user.getTargetScore() != null) existing.setTargetScore(user.getTargetScore());
        if (user.getExamDate() != null) existing.setExamDate(user.getExamDate());
        if (user.getDailyStudyTime() != null) existing.setDailyStudyTime(user.getDailyStudyTime());
        userMapper.updateById(existing);
        return existing;
    }
}
