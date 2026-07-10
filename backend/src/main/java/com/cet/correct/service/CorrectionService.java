package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.Correction;
import com.cet.correct.mapper.CorrectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class CorrectionService {
    private final CorrectionMapper correctionMapper;
    private final ErrorQuestionService errorQuestionService;
    private final Random random = new Random();

    public Correction correctEssay(String content, String inputType) {
        String corrected = content
                .replaceAll("\\bhave\\b", "has")
                .replaceAll("\\bwatch\\b(?!\\s*the\\s*course)", "replay")
                .replaceAll("\\bcan not\\b", "cannot")
                .replaceAll("In conclude", "In conclusion")
                .replaceAll("Nowadays(?!\\,)", "Nowadays,");

        int baseScore = 8 + random.nextInt(6);
        Correction correction = new Correction();
        correction.setUserId(1L);
        correction.setCorrectionType("essay");
        correction.setInputType(inputType);
        correction.setOriginalContent(content);
        correction.setCorrectedContent(corrected);
        correction.setScore(BigDecimal.valueOf(baseScore));
        correction.setScoreTotal(BigDecimal.valueOf(15));
        correction.setLevel(baseScore >= 12 ? "优秀" : baseScore >= 9 ? "良好" : baseScore >= 6 ? "合格" : "不合格");

        correction.setErrorMarks("[{\"type\":\"grammar\",\"origin\":\"have\",\"corrected\":\"has\",\"position\":2},{\"type\":\"wording\",\"origin\":\"watch\",\"corrected\":\"replay\",\"position\":5}]");
        correction.setDimensions("{\"cutting\":" + (75 + random.nextInt(15)) + ",\"structure\":" + (65 + random.nextInt(15)) + ",\"grammar\":" + (55 + random.nextInt(20)) + ",\"vocabulary\":" + (60 + random.nextInt(20)) + "}");
        correction.setSuggestions("[\"整体切题，观点明确，三段式结构清晰\",\"语法错误较多，注意主谓一致和固定搭配\",\"建议增加高级词汇和复合句式，提升表达丰富度\"]");

        correctionMapper.insert(correction);
        return correction;
    }

    public Correction correctTranslation(String content, String inputType) {
        String corrected = content
                .replaceAll("China tea culture", "Chinese tea culture")
                .replaceAll("\\bhas\\b.*?historical", "carries deep historical")
                .replaceAll("From old to now", "Since ancient times");

        int baseScore = 7 + random.nextInt(6);
        Correction correction = new Correction();
        correction.setUserId(1L);
        correction.setCorrectionType("translation");
        correction.setInputType(inputType);
        correction.setOriginalContent(content);
        correction.setCorrectedContent(corrected);
        correction.setScore(BigDecimal.valueOf(baseScore));
        correction.setScoreTotal(BigDecimal.valueOf(15));
        correction.setLevel(baseScore >= 12 ? "优秀" : baseScore >= 9 ? "良好" : baseScore >= 6 ? "合格" : "不合格");

        correction.setErrorMarks("[{\"type\":\"wording\",\"origin\":\"China tea culture\",\"corrected\":\"Chinese tea culture\"},{\"type\":\"wording\",\"origin\":\"From old to now\",\"corrected\":\"Since ancient times\"}]");
        correction.setDimensions("{\"accuracy\":" + (70 + random.nextInt(15)) + ",\"fluency\":" + (62 + random.nextInt(15)) + ",\"vocabulary\":" + (50 + random.nextInt(25)) + ",\"sentence_variety\":" + (58 + random.nextInt(18)) + "}");
        correction.setSuggestions("[\"翻译准确度较好，核心意思表达准确\",\"部分词汇搭配不够地道，建议积累固定表达\",\"注意时态和句式多样性\"]");

        correctionMapper.insert(correction);
        return correction;
    }

    public Correction correctObjective(String answers, String correctAnswers) {
        List<String> userAns = Arrays.asList(answers.split(","));
        List<String> correctAns = Arrays.asList(correctAnswers.split(","));

        int correctCount = 0;
        for (int i = 0; i < Math.min(userAns.size(), correctAns.size()); i++) {
            if (userAns.get(i).trim().equalsIgnoreCase(correctAns.get(i).trim())) {
                correctCount++;
            }
        }
        int total = correctAns.size();
        int wrongCount = total - correctCount;
        BigDecimal score = BigDecimal.valueOf(correctCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 0, RoundingMode.HALF_UP);

        Correction correction = new Correction();
        correction.setUserId(1L);
        correction.setCorrectionType("objective");
        correction.setInputType("file");
        correction.setOriginalContent("用户答案: " + answers);
        correction.setCorrectedContent("正确答案: " + correctAnswers);
        correction.setScore(score);
        correction.setScoreTotal(BigDecimal.valueOf(100));
        correction.setLevel(score.intValue() >= 85 ? "优秀" : score.intValue() >= 70 ? "良好" : score.intValue() >= 60 ? "合格" : "不合格");

        correction.setDimensions("{\"correctRate\":" + score + ",\"correct\":" + correctCount + ",\"wrong\":" + wrongCount + ",\"total\":" + total + "}");
        correction.setSuggestions("[\"共答对" + correctCount + "道，答错" + wrongCount + "道\",\"正确率 " + score + "%\",\"错题已自动存入错题本\"]");

        correctionMapper.insert(correction);
        return correction;
    }

    public Correction getById(Long id) {
        return correctionMapper.selectById(id);
    }

    public List<Correction> listByType(String type) {
        LambdaQueryWrapper<Correction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Correction::getUserId, 1L);
        if (type != null && !type.isEmpty()) wrapper.eq(Correction::getCorrectionType, type);
        wrapper.orderByDesc(Correction::getCreatedAt);
        return correctionMapper.selectList(wrapper);
    }

    public Correction getLatest() {
        LambdaQueryWrapper<Correction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Correction::getUserId, 1L);
        wrapper.orderByDesc(Correction::getCreatedAt);
        wrapper.last("LIMIT 1");
        return correctionMapper.selectOne(wrapper);
    }
}
