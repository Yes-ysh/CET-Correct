package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.config.JwtTokenUtil;
import com.cet.correct.dto.LoginResponse;
import com.cet.correct.dto.RegisterRequest;
import com.cet.correct.entity.PrepPlan;
import com.cet.correct.entity.User;
import com.cet.correct.mapper.PrepPlanMapper;
import com.cet.correct.mapper.UserMapper;
import com.cet.correct.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final PrepPlanMapper prepPlanMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    private static final Long DEFAULT_USER_ID = 1L;

    public UserInfoVO getCurrentUser() {
        return getUserInfoVO(DEFAULT_USER_ID);
    }

    public UserInfoVO getById(Long id) {
        return getUserInfoVO(id);
    }

    public User findByAccount(String account) {
        if (account == null || account.isEmpty()) return null;
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(User::getUsername, account).or().eq(User::getPhone, account));
        wrapper.last("LIMIT 1");
        return userMapper.selectOne(wrapper);
    }

    public LoginResponse login(String account, String rawPassword) {
        User u = findByAccount(account);
        if (u == null) return null;
        if (!passwordEncoder.matches(rawPassword, u.getPassword())) return null;
        String token = jwtTokenUtil.generateToken(u.getId());
        UserInfoVO vo = getUserInfoVO(u.getId());
        return new LoginResponse(token, jwtTokenUtil.getExpireSeconds(), vo);
    }

    public UserInfoVO register(RegisterRequest req) {
        String username = (req.getUsername() != null && !req.getUsername().isEmpty())
                ? req.getUsername()
                : ("user_" + System.currentTimeMillis() % 1000000);
        LambdaQueryWrapper<User> uniq = new LambdaQueryWrapper<>();
        uniq.and(w -> w.eq(User::getUsername, username).or().eq(User::getPhone, req.getPhone()));
        uniq.last("LIMIT 1");
        if (userMapper.selectCount(uniq) > 0) {
            return null;
        }
        User u = new User();
        u.setUsername(username);
        u.setPhone(req.getPhone());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setAvatar("https://picsum.photos/seed/" + username + "/200/200");
        userMapper.insert(u);

        PrepPlan plan = new PrepPlan();
        plan.setUserId(u.getId());
        plan.setExamType("六级");
        plan.setUserTarget(580);
        plan.setExamTime(LocalDate.now().plusMonths(5));
        prepPlanMapper.insert(plan);
        return getUserInfoVO(u.getId());
    }

    private UserInfoVO getUserInfoVO(Long userId) {
        User user = userMapper.selectById(userId);
        PrepPlan plan = prepPlanMapper.selectOne(
                new LambdaQueryWrapper<PrepPlan>().eq(PrepPlan::getUserId, userId));

        UserInfoVO vo = new UserInfoVO();
        if (user != null) {
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname("同学" + user.getUsername());
            vo.setAvatar(user.getAvatar());
            vo.setPhone(user.getPhone());
            vo.setEmail(user.getUsername() + "@example.com");
        } else {
            vo.setId(userId);
            vo.setUsername("student0" + userId);
            vo.setNickname("同学小王");
            vo.setAvatar("https://picsum.photos/id/64/100/100");
        }

        Integer examTypeNum = 2;
        if (plan != null) {
            vo.setTargetScore(plan.getUserTarget());
            vo.setExamDate(plan.getExamTime());
            if (plan.getExamType() != null) {
                if (plan.getExamType().contains("四")) examTypeNum = 1;
                vo.setExamType(examTypeNum);
            } else {
                vo.setExamType(examTypeNum);
            }
        } else {
            vo.setExamType(examTypeNum);
            vo.setTargetScore(580);
            vo.setExamDate(LocalDate.now().plusMonths(5));
        }

        vo.setDailyStudyTime(120);
        vo.setStudyProgress(72);
        vo.setMasteryLevel(68);
        long days = ChronoUnit.DAYS.between(LocalDate.now(),
                vo.getExamDate() != null ? vo.getExamDate() : LocalDate.now().plusDays(45));
        vo.setDaysRemaining((int) Math.max(0, days));

        return vo;
    }

    public UserInfoVO updateGoalConfig(UserInfoVO vo) {
        Long uid = DEFAULT_USER_ID;
        PrepPlan exist = prepPlanMapper.selectOne(
                new LambdaQueryWrapper<PrepPlan>().eq(PrepPlan::getUserId, uid));
        PrepPlan plan = exist != null ? exist : new PrepPlan();
        plan.setUserId(uid);
        if (vo.getExamType() != null) {
            plan.setExamType(vo.getExamType() == 1 ? "四级" : "六级");
        }
        if (vo.getTargetScore() != null) plan.setUserTarget(vo.getTargetScore());
        if (vo.getExamDate() != null) plan.setExamTime(vo.getExamDate());
        if (exist == null) prepPlanMapper.insert(plan);
        else prepPlanMapper.updateById(plan);
        return getCurrentUser();
    }

    public UserInfoVO update(UserInfoVO vo) {
        if (vo.getId() == null) vo.setId(DEFAULT_USER_ID);
        User u = userMapper.selectById(vo.getId());
        if (u == null) u = new User();
        if (vo.getUsername() != null) u.setUsername(vo.getUsername());
        if (vo.getPhone() != null) u.setPhone(vo.getPhone());
        if (vo.getAvatar() != null) u.setAvatar(vo.getAvatar());
        userMapper.updateById(u);
        if (vo.getExamType() != null || vo.getTargetScore() != null || vo.getExamDate() != null) {
            updateGoalConfig(vo);
        }
        return getUserInfoVO(vo.getId());
    }
}
