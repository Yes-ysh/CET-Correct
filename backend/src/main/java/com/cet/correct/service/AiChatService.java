package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.AiChatHistory;
import com.cet.correct.mapper.AiChatHistoryMapper;
import com.cet.correct.vo.AiChatMessageVO;
import com.cet.correct.vo.MistakeDetailVO;
import com.cet.correct.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AiChatService {
    private final AiChatHistoryMapper aiChatHistoryMapper;
    private static final Long DEFAULT_USER_ID = 1L;

    public List<AiChatMessageVO> getHistory() {
        List<AiChatHistory> rows = aiChatHistoryMapper.selectList(new LambdaQueryWrapper<AiChatHistory>()
                .eq(AiChatHistory::getUserId, DEFAULT_USER_ID).orderByAsc(AiChatHistory::getChatTime));
        List<AiChatMessageVO> result = new ArrayList<>();
        for (AiChatHistory row : rows) {
            AiChatMessageVO user = new AiChatMessageVO();
            user.setId(row.getId());
            user.setUserId(row.getUserId());
            user.setRole("user");
            user.setContent(row.getUserQuestion());
            user.setMessageType("text");
            user.setCreatedAt(row.getChatTime());
            result.add(user);
            AiChatMessageVO ai = new AiChatMessageVO();
            ai.setId(row.getId());
            ai.setUserId(row.getUserId());
            ai.setRole("ai");
            ai.setContent(row.getAiResponse());
            ai.setMessageType("text");
            ai.setCreatedAt(row.getChatTime());
            result.add(ai);
        }
        return result;
    }

    public AiChatMessageVO sendMessage(String content, String messageType) {
        String reply = generateReply(content);
        AiChatHistory row = new AiChatHistory();
        row.setUserId(DEFAULT_USER_ID);
        row.setUserQuestion(content);
        row.setAiResponse(reply);
        row.setChatTime(LocalDateTime.now());
        aiChatHistoryMapper.insert(row);

        AiChatMessageVO ai = new AiChatMessageVO();
        ai.setId(row.getId());
        ai.setUserId(DEFAULT_USER_ID);
        ai.setRole("ai");
        ai.setContent(reply);
        ai.setMessageType(messageType != null ? messageType : "text");
        ai.setCreatedAt(row.getChatTime());
        return ai;
    }

    public void clearHistory() {
        aiChatHistoryMapper.delete(new LambdaQueryWrapper<AiChatHistory>().eq(AiChatHistory::getUserId, DEFAULT_USER_ID));
    }

    public MistakeDetailAnalysis analyzeMistake(QuestionVO q, String userAnswer, String correctAnswer) {
        MistakeDetailAnalysis out = new MistakeDetailAnalysis();
        out.errorType = inferErrorType(q, userAnswer, correctAnswer);
        out.suggestion = buildSuggestion(q);
        out.errorReason = "作答与标准答案不一致，建议结合解析复盘错因。";
        out.userFocus = userAnswer != null && !userAnswer.isBlank() ? userAnswer : "(未作答)";
        out.passageFocus = q != null && q.getContent() != null ? q.getContent() : "";
        out.longSentence = q != null && q.getTitle() != null ? q.getTitle() : "";
        out.longSentenceAnalysis = q != null && q.getAnalysis() != null ? q.getAnalysis() : "暂无深度解析";
        out.longSentenceCore = q != null && q.getAnswer() != null ? "正确答案：" + q.getAnswer() : "";
        out.vocabList = Collections.emptyList();
        return out;
    }

    private String inferErrorType(QuestionVO q, String userAnswer, String correctAnswer) {
        if (userAnswer == null || userAnswer.isBlank()) return "未作答";
        if (correctAnswer != null && userAnswer.trim().equalsIgnoreCase(correctAnswer.trim())) return "作答正确";
        String cat = q != null && q.getCategory() != null ? q.getCategory() : "";
        if (cat.contains("作文")) return "立意/结构/语法综合偏差";
        if (cat.contains("翻译")) return "术语误译或语序不当";
        if (cat.contains("听力")) return "听力细节捕捉失误";
        if (cat.contains("阅读") || cat.contains("匹配") || cat.contains("选词")) return "主旨理解偏差+选项干扰项误判";
        return "概念混淆或计算失误";
    }

    private String buildSuggestion(QuestionVO q) {
        if (q == null) return "建议回顾该题型标准解题步骤并专项练习。";
        String cat = q.getCategory() != null ? q.getCategory() : "";
        if (cat.contains("作文")) return "建议积累高级表达，练习三段式结构，注意主谓一致与时态统一。";
        if (cat.contains("翻译")) return "建议建立主题词库，练习中文无主句补主语与定语后置。";
        if (cat.contains("听力")) return "建议精听+跟读，标记连读弱读位置，总结常见场景词汇。";
        if (cat.contains("选词填空")) return "建议先标词性，再根据上下文语义和固定搭配回代。";
        if (cat.contains("阅读") || cat.contains("仔细阅读")) return "建议先读题干定位，再回原文精读，总结干扰项类型。";
        if (cat.contains("匹配") || cat.contains("段落")) return "建议用关键词同义替换定位段落，注意首尾句。";
        return "建议针对该考点做 3-5 道同类题巩固。";
    }

    private String generateReply(String content) {
        if (content == null || content.isBlank()) return "你好！我是你的四六级 AI 助教，有任何学习问题都可以问我。";
        String lower = content.toLowerCase(Locale.ROOT);
        if (lower.contains("作文") || lower.contains("essay")) {
            return "针对作文，建议采用「引言-正反论证-个人观点」三段式结构。注意：\n1. 切题性：紧扣题干关键词\n2. 逻辑衔接：使用 however, furthermore 等连接词\n3. 语言提升：替换简单词汇为高级表达\n需要我帮你批改一段作文吗？";
        }
        if (lower.contains("翻译") || lower.contains("translation")) {
            return "翻译题技巧：\n1. 先找主干，再处理修饰成分\n2. 中文无主句要补主语（it/people 等）\n3. 专有名词和固定搭配要准确\n4. 写完后通读检查时态和语态\n可以把你的译文发给我看看。";
        }
        if (lower.contains("听力") || lower.contains("listening")) {
            return "听力提升建议：\n1. 预读选项，预测对话场景\n2. 关注转折词 but, however 后的关键信息\n3. 新闻题抓住导语第一句\n4. 每天精听 15 分钟，跟读模仿语调";
        }
        if (lower.contains("阅读") || lower.contains("reading")) {
            return "阅读理解策略：\n1. 先题后文，带着问题定位\n2. 同义替换是解题关键\n3. 排除绝对化选项（all, never, only）\n4. 时间不够时先做仔细阅读，再做匹配和选词填空";
        }
        if (lower.contains("词汇") || lower.contains("单词") || lower.contains("vocabulary")) {
            return "词汇记忆建议用「语境+词根词缀」法：\n1. 在真题句子中记单词\n2. 每天复习前一天的词\n3. 重点积累真题高频词和固定搭配\n需要我出几道词汇练习吗？";
        }
        if (lower.contains("计划") || lower.contains("备考") || lower.contains("plan")) {
            return "备考计划参考：\n- 周一三五：听力 30min + 阅读 40min\n- 周二四：翻译/作文各 1 篇\n- 周末：完整模拟卷 1 套 + 错题回顾\n根据你的目标分数可以进一步细化。";
        }
        Matcher m = Pattern.compile("[\\u4e00-\\u9fa5a-zA-Z]{2,}").matcher(content);
        String keyword = m.find() ? m.group() : "四六级";
        return "关于「" + keyword + "」的问题，我的建议是：\n1. 先明确该知识点的考查形式（选择/填空/写作）\n2. 回顾相关语法或解题技巧\n3. 做 2-3 道同类真题巩固\n4. 把错题加入错题本定期复习\n如需更详细的解析，请提供具体题目内容。";
    }

    public static class MistakeDetailAnalysis {
        public String errorType;
        public String errorReason;
        public String userFocus;
        public String passageFocus;
        public String longSentence;
        public String longSentenceAnalysis;
        public String longSentenceCore;
        public List<MistakeDetailVO.VocabItem> vocabList;
        public String suggestion;

        public String getErrorType() { return errorType; }
        public String getErrorReason() { return errorReason; }
        public String getUserFocus() { return userFocus; }
        public String getPassageFocus() { return passageFocus; }
        public String getLongSentence() { return longSentence; }
        public String getLongSentenceAnalysis() { return longSentenceAnalysis; }
        public String getLongSentenceCore() { return longSentenceCore; }
        public List<MistakeDetailVO.VocabItem> getVocabList() { return vocabList; }
        public String getSuggestion() { return suggestion; }
    }
}
