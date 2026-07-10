package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.AiChat;
import com.cet.correct.mapper.AiChatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiChatService {
    private final AiChatMapper aiChatMapper;

    public List<AiChat> getHistory() {
        LambdaQueryWrapper<AiChat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiChat::getUserId, 1L);
        wrapper.orderByAsc(AiChat::getCreatedAt);
        return aiChatMapper.selectList(wrapper);
    }

    public AiChat sendMessage(String content, String messageType) {
        AiChat userMsg = new AiChat();
        userMsg.setUserId(1L);
        userMsg.setRole("user");
        userMsg.setContent(content);
        userMsg.setMessageType(messageType != null ? messageType : "text");
        aiChatMapper.insert(userMsg);

        AiChat assistantMsg = new AiChat();
        assistantMsg.setUserId(1L);
        assistantMsg.setRole("ai");
        assistantMsg.setMessageType("text");
        assistantMsg.setContent(generateReply(content));
        aiChatMapper.insert(assistantMsg);

        return assistantMsg;
    }

    private String generateReply(String content) {
        if (content.contains("翻译") || content.contains("是什么意思")) {
            return "【题干翻译】\n\n这句话的中文意思是：\n\"数字化转型正在深刻地改变传统行业的运作模式。\"\n\n核心词汇：\n• digital transformation 数字化转型\n• profoundly 深刻地\n• traditional industries 传统行业\n• operation mode 运作模式";
        }
        if (content.contains("长难句") || content.contains("语法") || content.contains("拆解") || content.contains("结构")) {
            return "【长难句拆解】\n\n主句主干：主语 + 谓语 + 宾语从句\n\n1. 主语部分：The ongoing digital transformation\n   ongoing 和 digital 均为定语，修饰核心名词 transformation\n\n2. 谓语：has fundamentally reshaped\n   fundamentally 为副词作状语，修饰动词 reshaped\n\n3. 宾语从句：how higher education institutions deliver learning experiences\n   how 引导宾语从句\n\n参考翻译：持续的数字化转型从根本上改变了高等教育机构提供学习体验的方式。";
        }
        if (content.contains("作文") || content.contains("写作") || content.contains("句式")) {
            return "【作文句式优化建议】\n\n原句：It is very important.\n优化：\n1. It plays a pivotal role in...（在...中发挥关键作用）\n2. It is of paramount significance that...（...是至关重要的）\n3. Nothing could be more essential than...（没有什么比...更重要）\n\n常用高分句型：\n• 开头：Currently, there is a growing awareness that...\n• 转折：However, the reverse might be true.\n• 结尾：Taking all factors into account, we may reach the conclusion that...";
        }
        if (content.contains("单词") || content.contains("词")) {
            return "【单词详解】\n\n单词：fundamental\n词性：adj. / n.\n音标：/ˌfʌndəˈmentl/\n\n释义：\n1. adj. 基本的，根本的\n   例：There is a fundamental difference between the two approaches.\n\n2. n. 基本原理（常用复数 fundamentals）\n   例：the fundamentals of economics\n\n近义词：basic, essential, primary\n反义词：secondary, trivial";
        }
        if (content.contains("错题") || content.contains("解析")) {
            return "【错题深度解析】\n\n考点分析：本题考察细节理解能力\n\n解题思路：\n1. 通过题干关键词定位原文第2段第3行\n2. 分析选项时注意：\n   • A选项偷换概念（原文是decline，不是disappear）\n   • B选项以偏概全（只提到部分原因）\n   • C选项符合原文综合描述 ✓\n   • D选项无中生有\n\n考点延伸：建议复习阅读理解细节题常见干扰项设置方式。";
        }
        return "【AI助教回复】\n\n收到你的问题！以下是一些建议：\n\n1. 请尝试提供更具体的题目内容或句子，我可以为你做更精准的分析\n2. 你可以点击上方的快捷按钮：\n   • 题干翻译：获取中文释义\n   • 长难句拆解：分析语法结构\n   • 错题深度解析：详细解题思路\n   • 作文句式优化：写作提分建议\n   • 单词释义：词汇详解\n\n请问你需要什么具体帮助呢？";
    }

    public void clearHistory() {
        LambdaQueryWrapper<AiChat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiChat::getUserId, 1L);
        aiChatMapper.delete(wrapper);
    }
}
