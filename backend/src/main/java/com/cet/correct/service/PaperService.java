package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.ExamPaper;
import com.cet.correct.entity.PaperQuestion;
import com.cet.correct.mapper.ExamPaperMapper;
import com.cet.correct.mapper.PaperQuestionMapper;
import com.cet.correct.vo.PaperVO;
import com.cet.correct.vo.QuestionVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaperService {
    private final ExamPaperMapper examPaperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionBankService questionBankService;
    private static final Long DEFAULT_USER_ID = 1L;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public List<PaperVO> list() {
        List<ExamPaper> list = examPaperMapper.selectList(
                new LambdaQueryWrapper<ExamPaper>().orderByDesc(ExamPaper::getCreatedAt));
        return list.stream().map(this::toVO).toList();
    }

    public PaperVO getById(Long id) {
        ExamPaper p = examPaperMapper.selectById(id);
        return p != null ? toVO(p) : null;
    }

    public PaperVO save(PaperVO vo) {
        ExamPaper p = vo.getId() == null ? new ExamPaper() : examPaperMapper.selectById(vo.getId());
        if (p == null) p = new ExamPaper();
        copyFromVO(vo, p);
        if (vo.getId() == null) examPaperMapper.insert(p);
        else examPaperMapper.updateById(p);
        if (vo.getQuestionIds() != null) {
            paperQuestionMapper.deleteByPaperId(p.getId());
            saveRels(p.getId(), vo.getQuestionIds());
        }
        vo.setId(p.getId());
        vo.setUserId(DEFAULT_USER_ID);
        return vo;
    }

    public void delete(Long id) {
        examPaperMapper.deleteById(id);
        paperQuestionMapper.deleteByPaperId(id);
    }

    public List<QuestionVO> getPaperQuestions(Long paperId) {
        List<Long> qids = paperQuestionMapper.listQuestionIdsByPaperId(paperId);
        return questionBankService.listByIds(qids);
    }

    public PaperVO composePaper(PaperVO config) {
        PaperVO vo = new PaperVO();
        vo.setName(config.getName() != null ? config.getName() : "智能组卷 - " + System.currentTimeMillis());
        vo.setExamType(config.getExamType() != null ? config.getExamType() : 2);
        vo.setDifficulty(config.getDifficulty() != null ? config.getDifficulty() : 2);
        vo.setTotalScore(config.getTotalScore() != null ? config.getTotalScore() : new BigDecimal("710"));
        vo.setDuration(config.getDuration() != null ? config.getDuration() : 130);
        vo.setMode(config.getMode() != null ? config.getMode() : "auto");
        vo.setUserId(DEFAULT_USER_ID);
        vo.setConfig(toJson(new int[]{25, 10, 10, 10, 1, 1}));
        vo.setQuestionIds("[1,2,3,4,5,6]");
        return save(vo);
    }

    public PaperVO composeManualPaper(String title, Integer examType, List<Long> questionIds) {
        PaperVO vo = new PaperVO();
        vo.setName(title != null && !title.trim().isEmpty() ? title : "手动组卷 - " + System.currentTimeMillis());
        vo.setExamType(examType != null ? examType : 2);
        vo.setDifficulty(2);
        vo.setPaperType("手动组卷");
        vo.setMode("manual");
        vo.setUserId(DEFAULT_USER_ID);
        if (questionIds != null && !questionIds.isEmpty()) {
            try {
                vo.setQuestionIds(MAPPER.writeValueAsString(questionIds));
                BigDecimal total = questionIds.stream()
                        .map(qid -> {
                            QuestionVO q = questionBankService.getById(qid);
                            return q != null && q.getScore() != null ? q.getScore() : BigDecimal.TEN;
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                vo.setTotalScore(total);
            } catch (JsonProcessingException ignored) {
                vo.setQuestionIds("[]");
            }
        }
        return save(vo);
    }

    private PaperVO toVO(ExamPaper p) {
        PaperVO vo = new PaperVO();
        vo.setId(p.getId());
        vo.setName(p.getTitle());
        vo.setExamType(p.getIsCet4() != null && p.getIsCet4() == 1 ? 1 : 2);
        vo.setPaperType(p.getPaperType());
        vo.setUserId(DEFAULT_USER_ID);
        vo.setDifficulty(2);
        vo.setTotalScore(new BigDecimal("710"));
        vo.setDuration(130);
        vo.setMode(p.getPaperType() != null && p.getPaperType().contains("组") ? "auto" : "manual");
        List<Long> ids = paperQuestionMapper.listQuestionIdsByPaperId(p.getId());
        try {
            vo.setQuestionIds(MAPPER.writeValueAsString(ids));
        } catch (JsonProcessingException ignored) {
            vo.setQuestionIds("[]");
        }
        return vo;
    }

    private void copyFromVO(PaperVO vo, ExamPaper p) {
        p.setTitle(vo.getName());
        p.setIsCet4(vo.getExamType() != null && vo.getExamType() == 1 ? 1 : 0);
        p.setPaperType(vo.getPaperType() != null ? vo.getPaperType() : "组卷");
    }

    private void saveRels(Long paperId, String qidsJson) {
        try {
            Long[] ids = MAPPER.readValue(qidsJson, Long[].class);
            for (int i = 0; i < ids.length; i++) {
                paperQuestionMapper.insertRel(paperId, ids[i], i + 1);
            }
        } catch (Exception ignored) {
        }
    }

    private String toJson(Object obj) {
        try { return MAPPER.writeValueAsString(obj); }
        catch (JsonProcessingException e) { return "{}"; }
    }
}
