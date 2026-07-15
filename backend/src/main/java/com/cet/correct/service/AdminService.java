package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.config.AdminTokenUtil;
import com.cet.correct.dto.AdminLoginResponse;
import com.cet.correct.entity.*;
import com.cet.correct.mapper.*;
import com.cet.correct.vo.AdminDashboardVO;
import com.cet.correct.vo.AdminPaperVO;
import com.cet.correct.vo.AdminUserVO;
import com.cet.correct.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminTokenUtil adminTokenUtil;
    private final UserMapper userMapper;
    private final PrepPlanMapper prepPlanMapper;
    private final UserAnswerMapper userAnswerMapper;
    private final MistakeRecordMapper mistakeRecordMapper;
    private final ExamPaperMapper examPaperMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionBankService questionBankService;

    @Value("${admin.password:admin123}")
    private String adminPassword;

    /** 四六级试卷题型录入顺序 */
    public static final List<String> CET_TYPE_ORDER = List.of(
            "作文", "听力", "选词填空", "段落匹配", "仔细阅读", "翻译"
    );

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AdminLoginResponse login(String password) {
        if (!adminPassword.equals(password)) return null;
        AdminLoginResponse resp = new AdminLoginResponse();
        resp.setToken(adminTokenUtil.generateToken());
        resp.setExpireSeconds(adminTokenUtil.getExpireSeconds());
        return resp;
    }

    public AdminDashboardVO getDashboard() {
        AdminDashboardVO vo = new AdminDashboardVO();
        vo.setUserCount(userMapper.selectCount(null));
        vo.setPaperCount(examPaperMapper.selectCount(null));
        vo.setTotalCorrectionCount(userAnswerMapper.selectCount(null));
        List<ExamQuestion> questions = examQuestionMapper.selectList(null);
        Map<String, Long> typeCounts = new LinkedHashMap<>();
        for (String type : CET_TYPE_ORDER) typeCounts.put(type, 0L);
        for (ExamQuestion q : questions) {
            String t = normalizeType(q.getQuestionType());
            typeCounts.merge(t, 1L, Long::sum);
        }
        vo.setQuestionTypeCounts(typeCounts);
        return vo;
    }

    public List<AdminUserVO> listUsers() {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().orderByAsc(User::getId));
        return users.stream().map(this::toAdminUser).collect(Collectors.toList());
    }

    public boolean updateAvatar(Long id, String avatar) {
        User u = userMapper.selectById(id);
        if (u == null) return false;
        u.setAvatar(avatar);
        return userMapper.updateById(u) > 0;
    }

    public boolean updateUsername(Long id, String username) {
        if (!StringUtils.hasText(username)) return false;
        User u = userMapper.selectById(id);
        if (u == null) return false;
        u.setUsername(username.trim());
        return userMapper.updateById(u) > 0;
    }

    @Transactional
    public boolean deleteUser(Long id) {
        return userMapper.deleteById(id) > 0;
    }

    public List<AdminPaperVO> listPapers() {
        List<ExamPaper> papers = examPaperMapper.selectList(
                new LambdaQueryWrapper<ExamPaper>().orderByDesc(ExamPaper::getId));
        return papers.stream().map(this::toAdminPaper).collect(Collectors.toList());
    }

    public AdminPaperVO createPaper(String title, String paperType, Integer isCet4) {
        ExamPaper p = new ExamPaper();
        p.setTitle(title);
        p.setPaperType(paperType != null ? paperType : "系统卷");
        p.setIsCet4(isCet4 != null ? isCet4 : 0);
        examPaperMapper.insert(p);
        return toAdminPaper(p);
    }

    @Transactional
    public boolean deletePaper(Long id) {
        paperQuestionMapper.deleteByPaperId(id);
        return examPaperMapper.deleteById(id) > 0;
    }

    public List<QuestionVO> getPaperQuestions(Long paperId) {
        List<Long> qids = paperQuestionMapper.listQuestionIdsByPaperId(paperId);
        if (qids.isEmpty()) return Collections.emptyList();
        Map<Long, QuestionVO> map = questionBankService.listByIds(qids).stream()
                .collect(Collectors.toMap(QuestionVO::getId, q -> q, (a, b) -> a));
        List<QuestionVO> ordered = new ArrayList<>();
        for (Long qid : qids) {
            QuestionVO q = map.get(qid);
            if (q != null) ordered.add(q);
        }
        return ordered;
    }

    @Transactional
    public QuestionVO addQuestionToPaper(Long paperId, QuestionVO vo) {
        QuestionVO saved = questionBankService.save(vo);
        int nextOrder = paperQuestionMapper.listQuestionIdsByPaperId(paperId).size() + 1;
        paperQuestionMapper.insertRel(paperId, saved.getId(), nextOrder);
        return saved;
    }

    public QuestionVO updateQuestion(QuestionVO vo) {
        return questionBankService.save(vo);
    }

    @Transactional
    public boolean removeQuestionFromPaper(Long paperId, Long questionId) {
        return paperQuestionMapper.deleteRel(paperId, questionId) > 0;
    }

    private AdminUserVO toAdminUser(User u) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(u.getId());
        vo.setAvatar(u.getAvatar());
        vo.setUsername(u.getUsername());
        vo.setPhone(u.getPhone());
        PrepPlan plan = prepPlanMapper.selectOne(
                new LambdaQueryWrapper<PrepPlan>().eq(PrepPlan::getUserId, u.getId()));
        if (plan != null) {
            vo.setExamType(plan.getExamType());
            vo.setUserTarget(plan.getUserTarget());
            if (plan.getExamTime() != null) vo.setExamTime(plan.getExamTime().toString());
        }
        vo.setAnswerCount(userAnswerMapper.selectCount(
                new LambdaQueryWrapper<UserAnswer>().eq(UserAnswer::getUserId, u.getId())));
        vo.setMistakeCount(mistakeRecordMapper.selectCount(
                new LambdaQueryWrapper<MistakeRecord>().eq(MistakeRecord::getUserId, u.getId())));
        UserAnswer last = userAnswerMapper.selectOne(
                new LambdaQueryWrapper<UserAnswer>().eq(UserAnswer::getUserId, u.getId())
                        .orderByDesc(UserAnswer::getAnswerTime).last("LIMIT 1"));
        if (last != null && last.getAnswerTime() != null) {
            vo.setLastActiveTime(last.getAnswerTime().format(DT_FMT));
        }
        return vo;
    }

    private AdminPaperVO toAdminPaper(ExamPaper p) {
        AdminPaperVO vo = new AdminPaperVO();
        vo.setId(p.getId());
        vo.setTitle(p.getTitle());
        vo.setPaperType(p.getPaperType());
        vo.setIsCet4(p.getIsCet4());
        List<Long> qids = paperQuestionMapper.listQuestionIdsByPaperId(p.getId());
        vo.setQuestionCount(qids.size());
        Map<String, Long> summary = new LinkedHashMap<>();
        if (!qids.isEmpty()) {
            List<ExamQuestion> qs = examQuestionMapper.selectBatchIds(qids);
            for (ExamQuestion q : qs) {
                String t = normalizeType(q.getQuestionType());
                summary.merge(t, 1L, Long::sum);
            }
        }
        vo.setTypeSummary(summary);
        return vo;
    }

    private String normalizeType(String type) {
        if (type == null) return "其他";
        if ("信息匹配".equals(type)) return "段落匹配";
        if (type.contains("听力")) return "听力";
        return type;
    }
}
