package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.AiChat;
import com.cet.correct.mapper.AiChatMapper;
import com.cet.correct.vo.MistakeDetailVO;
import com.cet.correct.vo.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AiChatService {
    private final AiChatMapper aiChatMapper;
    private static final Long DEFAULT_USER_ID = 1L;

    public List<AiChat> getHistory() {
        return aiChatMapper.selectList(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId, DEFAULT_USER_ID).orderByAsc(AiChat::getCreatedAt));
    }

    public AiChat sendMessage(String content, String messageType) {
        AiChat user = new AiChat();
        user.setUserId(DEFAULT_USER_ID);
        user.setRole("user");
        user.setMessageType(messageType != null ? messageType : "text");
        user.setContent(content);
        user.setCreatedAt(LocalDateTime.now());
        aiChatMapper.insert(user);

        AiChat ai = new AiChat();
        ai.setUserId(DEFAULT_USER_ID);
        ai.setRole("ai");
        ai.setMessageType("text");
        ai.setCreatedAt(LocalDateTime.now());
        ai.setContent(generateReply(content));
        aiChatMapper.insert(ai);
        return ai;
    }

    public void clearHistory() {
        aiChatMapper.delete(new LambdaQueryWrapper<AiChat>().eq(AiChat::getUserId, DEFAULT_USER_ID));
    }

    public MistakeDetailAnalysis analyzeMistake(QuestionVO q, String userAnswer, String correctAnswer) {
        StringBuilder prompt = new StringBuilder("【错题深度解析】\n");
        if (q != null) {
            prompt.append("题型：").append(q.getCategory() != null ? q.getCategory() : q.getType()).append("\n");
            if (q.getTitle() != null) prompt.append("题目：").append(q.getTitle()).append("\n");
            if (q.getContent() != null) prompt.append("材料：").append(q.getContent()).append("\n");
            if (q.getAnswer() != null) prompt.append("标准答案：").append(q.getAnswer()).append("\n");
            if (q.getAnalysis() != null) prompt.append("参考解析：").append(q.getAnalysis()).append("\n");
        }
        prompt.append("学生作答：").append(userAnswer == null ? "(未作答)" : userAnswer).append("\n");
        prompt.append("正确答案：").append(correctAnswer == null ? "(无)" : correctAnswer).append("\n");
        prompt.append("请给出结构化解析。");
        String aiText = generateReply(prompt.toString());

        MistakeDetailAnalysis out = new MistakeDetailAnalysis();
        String cat = q != null && q.getCategory() != null ? q.getCategory() : "";
        String ua = userAnswer == null ? "" : userAnswer.trim().toLowerCase(Locale.ROOT);
        String ca = correctAnswer == null ? "" : correctAnswer.trim().toLowerCase(Locale.ROOT);
        String analysis = q != null && q.getAnalysis() != null ? q.getAnalysis() : "";
        String content = q != null && q.getContent() != null ? q.getContent() : "";

        String type = "综合错题";
        if (cat.contains("翻译")) type = "翻译术语搭配/表达流畅度问题";
        else if (cat.contains("作文")) type = ua.length() < 80 ? "字数不足+结构问题" : "语法错误+句式单一问题";
        else if (cat.contains("听力")) type = "听力主旨/细节捕捉偏差";
        else if (cat.contains("阅读") || cat.contains("信息匹配") || cat.contains("选词填空")) type = "主旨理解偏差+选项干扰项误判";
        if (ua.isEmpty()) type = "未作答/时间不足导致的空题";
        else if (ua.equals(ca)) type = "偶发涂卡/录入失误（作答正确却被判错）";
        out.setErrorType(type);

        StringBuilder reason = new StringBuilder();
        reason.append("错误类型：").append(type).append("。\n");
        if (!ua.equals(ca) && !ua.isEmpty()) {
            reason.append("你的答案「").append(userAnswer).append("」与标准答案「").append(correctAnswer).append("」存在差异。\n");
        }
        if (analysis.length() > 20) {
            reason.append("核心原因：").append(analysis, 0, Math.min(analysis.length(), 120)).append("…\n");
        } else {
            String[] hardCoded = generateReply("错题 解析 " + cat + " " + prompt).split("\n");
            reason.append("AI 综合判断：");
            for (String s : hardCoded) {
                if (s.length() > 4) { reason.append(s.replaceFirst("^[•①②③④⑤、\\s]+", "")); break; }
            }
            reason.append("\n");
        }
        String focusA = ua.isEmpty() ? "（空题/漏答）" :
                (ua.length() <= 60 ? ua : ua.substring(0, 60));
        String focusB = ca.isEmpty() ? "(无)" :
                (ca.length() <= 60 ? ca : ca.substring(0, 60));
        out.setUserFocus(focusA);
        out.setPassageFocus(focusB);
        out.setErrorReason(reason.toString());

        String longS = pickLongSentence(content);
        out.setLongSentence(longS);
        out.setLongSentenceAnalysis(analyzeSentenceRelation(longS));
        out.setLongSentenceCore(extractCore(longS));

        List<MistakeDetailVO.VocabItem> vocabs = extractVocab(content + " " + (q != null ? q.getTitle() != null ? q.getTitle() : "" : "") + " " + analysis);
        if (vocabs.isEmpty()) {
            vocabs.add(makeVocab("efficiency", "n.", "效率"));
            vocabs.add(makeVocab("fundamental", "adj.", "根本的，基本的"));
        }
        out.setVocabList(vocabs);
        out.setAiText(aiText);
        out.setSuggestion(buildSuggestion(type, q));
        return out;
    }

    private String buildSuggestion(String type, QuestionVO q) {
        String cat = q != null && q.getCategory() != null ? q.getCategory() : "";
        if (cat.contains("翻译")) return "建议每周做 2 篇翻译精练（政治/经济/传统文化类题材），积累中国特色固定表达（如 tea culture / spiritual civilization / modernization）。";
        if (cat.contains("作文")) return "建议背诵 1 篇同主题范文的三段式框架，并积累 8-10 个高级词汇/复合句替换模板。";
        if (cat.contains("听力")) return "建议使用「预读选项→预判场景→首句重点→信号词记录」四步训练法，同类题连续做 5 组复盘。";
        if (cat.contains("信息匹配")) return "建议训练关键词同义替换（名词、态度词），先看题干再扫读文章，控制每题耗时≤60s。";
        if (cat.contains("选词填空")) return "建议先标词性（名/动/形/副），再根据上下文语义和固定搭配回代，易错词做个人词本累计。";
        if (cat.contains("阅读") || cat.contains("仔细阅读")) return "建议先读题干定位，再回原文精读，总结 6 种干扰项类型（偷换概念/以偏概全/无中生有…）。";
        return "建议整理同类错题 10 题做专题训练，记录自己的错因分布，2-3 天后复盘重做。";
    }

    @lombok.Data
    public static class MistakeDetailAnalysis {
        private String errorType;
        private String errorReason;
        private String userFocus;
        private String passageFocus;
        private String longSentence;
        private String longSentenceAnalysis;
        private String longSentenceCore;
        private List<MistakeDetailVO.VocabItem> vocabList;
        private String suggestion;
        private String aiText;
    }

    private String pickLongSentence(String text) {
        if (text == null || text.trim().isEmpty()) return "Although artificial intelligence has developed rapidly, it still cannot replace human creativity.";
        String[] parts = text.split("[.!?。！？]");
        String longest = "";
        for (String p : parts) {
            String s = p.trim();
            if (s.length() > longest.length() && s.length() < 260) longest = s;
        }
        if (longest.isEmpty()) longest = text.trim().substring(0, Math.min(text.length(), 120));
        return longest;
    }

    private String analyzeSentenceRelation(String s) {
        if (s == null) return "";
        String low = s.toLowerCase(Locale.ROOT);
        if (low.contains("although") || low.contains("though"))
            return "although / though 引导让步状语从句，先翻从句再翻主句，强调转折关系。";
        if (low.contains("because") || low.contains("since") || low.contains(" as "))
            return "because / since / as 引导原因状语从句，重点信息通常在主句结论。";
        if (low.contains("if") || low.contains("unless"))
            return "if / unless 条件状语从句，注意主将从现时态，主句是出题点。";
        if (low.contains("that") &&
                (low.contains("believe") || low.contains("think") || low.contains("show") || low.contains("argue")))
            return "宾语从句/同位语从句：that 不做成分，可直接跳过，核心为主句主语加观点动词加从句内容。";
        if (low.contains("which") || low.contains("who") || low.contains("whose"))
            return "定语从句：which / who / whose 就近修饰前一名词，先翻定语再翻被修饰词。";
        if (low.contains("and") || low.contains("but") || low.contains("yet") || low.contains("however"))
            return "并列/转折复合句：but / however 后是命题高频答案区，前后对比注意区分。";
        return "句子结构：主谓宾基本句型，先锁定主语名词，再找谓语动词，最后补状语定语。";
    }

    private String extractCore(String s) {
        if (s == null || s.trim().isEmpty()) return "";
        Pattern p = Pattern.compile("([A-Za-z][A-Za-z0-9_ ,'-]+)\\s+(has|have|had|is|are|was|were|can|could|may|might|must|will|would|should|shows|show|proves|prove|makes|make|gives|give|plays|play|requires|require|improves|improve|changes|change)\\s+([A-Za-z0-9 ,'-]+)");
        Matcher m = p.matcher(s);
        if (m.find()) {
            String subj = m.group(1).trim();
            String verb = m.group(2);
            String obj = m.group(3).trim();
            String core = subj.length() > 40 ? subj.substring(subj.lastIndexOf(' ') + 1) : subj;
            return (core + " " + verb + " " + (obj.length() > 30 ? obj.substring(0, 30) + "…" : obj)).trim();
        }
        return s.length() < 40 ? s.trim() : s.trim().substring(0, 40) + "…";
    }

    private List<MistakeDetailVO.VocabItem> extractVocab(String text) {
        List<MistakeDetailVO.VocabItem> list = new ArrayList<>();
        if (text == null) return list;
        String[] seeds = {
                "efficiency", "n.", "效率",
                "fundamental", "adj.", "根本的，基本的",
                "significant", "adj.", "重要的，显著的",
                "phenomenon", "n.", "现象",
                "vital", "adj.", "至关重要的",
                "transformation", "n.", "转变，改造",
                "dramatically", "adv.", "显著地，戏剧性地",
                "inevitable", "adj.", "不可避免的",
                "consequence", "n.", "结果，后果",
                "demonstrate", "v.", "展示，证明",
                "strategy", "n.", "策略",
                "traditional", "adj.", "传统的",
                "approach", "n./v.", "方法，途径；靠近",
                "perspective", "n.", "视角，观点"
        };
        String low = text.toLowerCase(Locale.ROOT);
        List<String> words = new ArrayList<>();
        Matcher m = Pattern.compile("[A-Za-z]{6,}").matcher(low);
        while (m.find()) words.add(m.group());
        int added = 0;
        for (String w : words) {
            for (int i = 0; i < seeds.length; i += 3) {
                if (seeds[i].toLowerCase(Locale.ROOT).contains(w) || w.contains(seeds[i].toLowerCase(Locale.ROOT))) {
                    MistakeDetailVO.VocabItem v = makeVocab(seeds[i], seeds[i + 1], seeds[i + 2]);
                    if (list.stream().noneMatch(x -> x.getWord().equals(v.getWord()))) { list.add(v); added++; }
                    break;
                }
            }
            if (added >= 3) break;
        }
        for (int i = 0; i < seeds.length && list.size() < 3; i += 3) {
            int idx = i;
            MistakeDetailVO.VocabItem v = makeVocab(seeds[idx], seeds[idx + 1], seeds[idx + 2]);
            if (list.stream().noneMatch(x -> x.getWord().equals(v.getWord()))) list.add(v);
        }
        return list;
    }

    private MistakeDetailVO.VocabItem makeVocab(String w, String p, String m) {
        MistakeDetailVO.VocabItem v = new MistakeDetailVO.VocabItem();
        v.setWord(w); v.setPos(p); v.setMeaning(m);
        return v;
    }

    private String generateReply(String c) {
        if (c.contains("翻译") || c.contains("是什么意思")) {
            return "【题干翻译】\n\n这句话的中文意思是：\n\"数字化转型正在深刻地改变传统行业的运作模式。\"\n\n核心词汇：\n• digital transformation 数字化转型\n• profoundly 深刻地\n• traditional industries 传统行业\n• operation mode 运作模式";
        }
        if (c.contains("长难句") || c.contains("语法") || c.contains("拆解") || c.contains("结构")) {
            return "【长难句拆解】\n\n主句主干：主语 + 谓语 + 宾语从句\n\n1. 主语部分：The ongoing digital transformation\n   ongoing 和 digital 均为定语，修饰核心名词 transformation\n\n2. 谓语：has fundamentally reshaped\n   fundamentally 为副词作状语，修饰动词 reshaped\n\n3. 宾语从句：how higher education institutions deliver learning experiences\n   how 引导宾语从句\n\n参考翻译：持续的数字化转型从根本上改变了高等教育机构提供学习体验的方式。";
        }
        if (c.contains("作文") || c.contains("写作") || c.contains("句式")) {
            return "【作文句式优化建议】\n\n原句：It is very important.\n优化：\n1. It plays a pivotal role in...（在...中发挥关键作用）\n2. It is of paramount significance that...（...是至关重要的）\n3. Nothing could be more essential than...（没有什么比...更重要）\n\n常用高分句型：\n• 开头：Currently, there is a growing awareness that...\n• 转折：However, the reverse might be true.\n• 结尾：Taking all factors into account, we may reach the conclusion that...";
        }
        if (c.contains("单词") || c.contains("词")) {
            return "【单词详解】\n\n单词：fundamental\n词性：adj. / n.\n音标：/ˌfʌndəˈmentl/\n\n释义：\n1. adj. 基本的，根本的\n   例：There is a fundamental difference between the two approaches.\n\n2. n. 基本原理（常用复数 fundamentals）\n   例：the fundamentals of economics\n\n近义词：basic, essential, primary\n反义词：secondary, trivial";
        }
        if (c.contains("错题") || c.contains("解析")) {
            return "【错题深度解析】\n\n考点分析：本题考察细节理解能力\n\n解题思路：\n1. 通过题干关键词定位原文第2段第3行\n2. 分析选项时注意：\n   • A选项偷换概念（原文是decline，不是disappear）\n   • B选项以偏概全（只提到部分原因）\n   • C选项符合原文综合描述 ✓\n   • D选项无中生有\n\n考点延伸：建议复习阅读理解细节题常见干扰项设置方式。";
        }
        return "【AI助教回复】\n\n收到你的问题！以下是一些建议：\n\n1. 请尝试提供更具体的题目内容或句子，我可以为你做更精准的分析\n2. 你可以点击上方的快捷按钮：\n   • 题干翻译：获取中文释义\n   • 长难句拆解：分析语法结构\n   • 错题深度解析：详细解题思路\n   • 作文句式优化：写作提分建议\n   • 单词释义：词汇详解\n\n请问你需要什么具体帮助呢？";
    }
}
