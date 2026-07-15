package com.cet.correct.controller;

import com.cet.correct.common.Result;
import com.cet.correct.dto.AdminLoginRequest;
import com.cet.correct.dto.AdminLoginResponse;
import com.cet.correct.service.AdminService;
import com.cet.correct.vo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/auth/login")
    public Result<AdminLoginResponse> login(@RequestBody AdminLoginRequest req) {
        if (!StringUtils.hasText(req.getPassword())) {
            return Result.error(400, "请输入管理端密码");
        }
        AdminLoginResponse resp = adminService.login(req.getPassword());
        if (resp == null) return Result.error(401, "管理端密码错误");
        return Result.success("验证成功", resp);
    }

    @PostMapping("/auth/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    @GetMapping("/dashboard/stats")
    public Result<AdminDashboardVO> dashboard() {
        return Result.success(adminService.getDashboard());
    }

    @GetMapping("/users")
    public Result<List<AdminUserVO>> users() {
        return Result.success(adminService.listUsers());
    }

    @PutMapping("/users/{id}/avatar")
    public Result<Void> updateAvatar(@PathVariable Long id, @RequestBody Map<String, String> body) {
        if (!adminService.updateAvatar(id, body.get("avatar"))) {
            return Result.error(404, "用户不存在");
        }
        return Result.success("头像已更新", null);
    }

    @PutMapping("/users/{id}/username")
    public Result<Void> updateUsername(@PathVariable Long id, @RequestBody Map<String, String> body) {
        if (!adminService.updateUsername(id, body.get("username"))) {
            return Result.error(400, "更新失败，请检查用户名是否有效");
        }
        return Result.success("昵称已更新", null);
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        if (!adminService.deleteUser(id)) {
            return Result.error(404, "用户不存在");
        }
        return Result.success("用户已注销", null);
    }

    @GetMapping("/papers")
    public Result<List<AdminPaperVO>> papers() {
        return Result.success(adminService.listPapers());
    }

    @PostMapping("/papers")
    public Result<AdminPaperVO> createPaper(@RequestBody Map<String, Object> body) {
        String title = body.get("title") != null ? body.get("title").toString() : null;
        if (!StringUtils.hasText(title)) return Result.error(400, "请输入试卷名称");
        String paperType = body.get("paperType") != null ? body.get("paperType").toString() : "系统卷";
        Integer isCet4 = body.get("isCet4") != null ? Integer.valueOf(body.get("isCet4").toString()) : 0;
        return Result.success(adminService.createPaper(title, paperType, isCet4));
    }

    @DeleteMapping("/papers/{id}")
    public Result<Void> deletePaper(@PathVariable Long id) {
        if (!adminService.deletePaper(id)) return Result.error(404, "试卷不存在");
        return Result.success("试卷已删除", null);
    }

    @GetMapping("/papers/{id}/questions")
    public Result<List<QuestionVO>> paperQuestions(@PathVariable Long id) {
        return Result.success(adminService.getPaperQuestions(id));
    }

    @PostMapping("/papers/{id}/questions")
    public Result<QuestionVO> addQuestion(@PathVariable Long id, @RequestBody QuestionVO vo) {
        return Result.success(adminService.addQuestionToPaper(id, vo));
    }

    @PutMapping("/questions/{id}")
    public Result<QuestionVO> updateQuestion(@PathVariable Long id, @RequestBody QuestionVO vo) {
        vo.setId(id);
        return Result.success(adminService.updateQuestion(vo));
    }

    @DeleteMapping("/papers/{paperId}/questions/{questionId}")
    public Result<Void> removeQuestion(@PathVariable Long paperId, @PathVariable Long questionId) {
        if (!adminService.removeQuestionFromPaper(paperId, questionId)) {
            return Result.error(404, "题目不存在");
        }
        return Result.success("已从试卷移除", null);
    }

    @GetMapping("/meta/cet-types")
    public Result<List<String>> cetTypes() {
        return Result.success(AdminService.CET_TYPE_ORDER);
    }
}
