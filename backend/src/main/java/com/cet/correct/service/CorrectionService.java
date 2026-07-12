package com.cet.correct.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet.correct.entity.CorrectionDetail;
import com.cet.correct.entity.UserAnswer;
import com.cet.correct.mapper.CorrectionDetailMapper;
import com.cet.correct.mapper.UserAnswerMapper;
import com.cet.correct.vo.CorrectionResultVO;
import com.cet.correct.vo.CorrectionVO;
import com.cet.correct.vo.QuestionItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CorrectionService {
    private final UserAnswerMapper userAnswerMapper;
    private final CorrectionDetailMapper detailMapper;
    private final MistakeService mistakeService;
    private static final Long DEFAULT_USER_ID = 1L;

    public CorrectionVO correctEssay(String content, String inputType) {
        String corrected = content
                .replaceAll("\\bhave\\b", "has")
                .replaceAll("\\bwatch\\b(?!\\s*the\\s*course)", "replay")
                .replaceAll("\\bcan not\\b", "cannot")
                .replaceAll("In conclude", "In conclusion")
                .replaceAll("Nowadays(?!\\,)", "Nowadays,");

        int base = 8 + new Random().nextInt(6);
        UserAnswer ua = saveUserAnswer(null, null, content, corrected, new BigDecimal(base), new BigDecimal(15), "essay");
        saveDetail(ua.getId(), base, 15, "essay", inputType, base);
        mistakeService.addToErrorBook(7L, "[作文提交]", null, base >= 9 ? "表达润色建议" : "语法与结构错误");
        return toVO(ua);
    }

    public CorrectionVO correctTranslation(String content, String inputType) {
        String corrected = content
                .replaceAll("China tea culture", "Chinese tea culture")
                .replaceAll("From old to now", "Since ancient times");

        int base = 7 + new Random().nextInt(6);
        UserAnswer ua = saveUserAnswer(null, 4L, content, corrected,
                BigDecimal.valueOf(base * 7.1), new BigDecimal(106.5), "translation");
        saveDetail(ua.getId(), base, 15, "translation", inputType, base);
        mistakeService.addToErrorBook(4L, "[翻译作答]", null, base >= 10 ? "用词优化" : "语法与语序");
        return toVO(ua);
    }

    public CorrectionVO correctObjective(String answers, String correctAnswers) {
        List<String> ua = Arrays.asList(answers.split(","));
        List<String> ca = Arrays.asList(correctAnswers.split(","));
        int correct = 0;
        for (int i = 0; i < Math.min(ua.size(), ca.size()); i++) {
            if (ua.get(i).trim().equalsIgnoreCase(ca.get(i).trim())) correct++;
        }
        int total = ca.size();
        int wrong = total - correct;
        BigDecimal score = BigDecimal.valueOf(correct).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(Math.max(1, total)), 0, RoundingMode.HALF_UP);

        UserAnswer u = saveUserAnswer(null, null, "用户答案: " + answers, "正确答案: " + correctAnswers,
                score, BigDecimal.valueOf(100), "objective");
        int base = score.divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP).intValue();
        saveDetail(u.getId(), base, 10, "objective", "file", base);
        return toVO(u);
    }

    public CorrectionVO getById(Long id) {
        return toVO(userAnswerMapper.selectById(id));
    }

    public List<CorrectionVO> listByType(String type) {
        LambdaQueryWrapper<UserAnswer> w = new LambdaQueryWrapper<>();
        w.eq(UserAnswer::getUserId, DEFAULT_USER_ID);
        if (type != null && !type.isEmpty()) {
            if ("essay".equals(type)) w.and(x -> x.eq(UserAnswer::getErrorReason, "essay")
                    .or().likeRight(UserAnswer::getUserResponse, "作文写作").or().isNull(UserAnswer::getQuestionId));
            else if ("translation".equals(type)) w.eq(UserAnswer::getQuestionId, 4L);
            else if ("objective".equals(type)) w.like(UserAnswer::getUserResponse, "用户答案");
        }
        w.orderByDesc(UserAnswer::getAnswerTime);
        return userAnswerMapper.selectList(w).stream().map(this::toVO).toList();
    }

    public CorrectionVO getLatest() {
        UserAnswer u = userAnswerMapper.selectOne(
                new LambdaQueryWrapper<UserAnswer>()
                        .eq(UserAnswer::getUserId, DEFAULT_USER_ID)
                        .orderByDesc(UserAnswer::getAnswerTime)
                        .last("LIMIT 1"));
        return u != null ? toVO(u) : null;
    }

    private UserAnswer saveUserAnswer(Long paperId, Long questionId, String resp,
                                      String revised, BigDecimal score, BigDecimal total, String ctype) {
        UserAnswer ua = new UserAnswer();
        ua.setUserId(DEFAULT_USER_ID);
        ua.setPaperId(paperId);
        ua.setQuestionId(questionId);
        ua.setUserResponse(resp);
        ua.setRevisedEssay(revised);
        ua.setScoreObtained(score);
        ua.setErrorReason(ctype);
        ua.setAnswerCount(1);
        ua.setAnswerTime(LocalDateTime.now());
        userAnswerMapper.insert(ua);
        return ua;
    }

    private void saveDetail(Long uaId, int levelNumerator, int levelDenominator,
                            String ctype, String inputType, int levelIdx) {
        Random r = new Random();
        CorrectionDetail d = new CorrectionDetail();
        d.setUserAnswerId(uaId);
        d.setCorrectedContent(null);
        d.setLevelMark(levelNumerator * 100 / levelDenominator >= 80 ? "优秀"
                : levelNumerator * 10 / levelDenominator >= 6 ? "良好"
                : levelNumerator * 10 / levelDenominator >= 4 ? "合格" : "不合格");
        d.setCorrectionType(ctype);
        d.setInputType(inputType);
        if ("essay".equals(ctype)) {
            d.setErrorMarks("[{\"type\":\"grammar\",\"origin\":\"have\",\"corrected\":\"has\",\"position\":2},{\"type\":\"wording\",\"origin\":\"watch\",\"corrected\":\"replay\",\"position\":5}]");
            d.setDimensions("{\"cutting\":" + (75 + r.nextInt(15)) + ",\"structure\":"
                    + (65 + r.nextInt(15)) + ",\"grammar\":" + (55 + r.nextInt(20))
                    + ",\"vocabulary\":" + (60 + r.nextInt(20)) + "}");
            d.setSuggestions("[\"整体切题，观点明确，三段式结构清晰\",\"语法错误较多，注意主谓一致和固定搭配\",\"建议增加高级词汇和复合句式，提升表达丰富度\"]");
        } else if ("translation".equals(ctype)) {
            d.setErrorMarks("[{\"type\":\"wording\",\"origin\":\"China tea culture\",\"corrected\":\"Chinese tea culture\"}]");
            d.setDimensions("{\"accuracy\":" + (70 + r.nextInt(15)) + ",\"fluency\":" + (62 + r.nextInt(15))
                    + ",\"vocabulary\":" + (50 + r.nextInt(25)) + ",\"sentence_variety\":" + (58 + r.nextInt(18)) + "}");
            d.setSuggestions("[\"翻译准确度较好，核心意思表达准确\",\"部分词汇搭配不够地道，建议积累固定表达\",\"注意时态和句式多样性\"]");
        } else {
            d.setDimensions("{\"correctRate\":" + levelIdx * 10 + ",\"correct\":" + levelIdx
                    + ",\"wrong\":" + (10 - levelIdx) + ",\"total\":10}");
            d.setSuggestions("[\"本次批改完成\",\"错题已自动收录入错题本\"]");
        }
        d.setCreatedAt(LocalDateTime.now());
        detailMapper.insert(d);
    }

    private CorrectionVO toVO(UserAnswer ua) {
        if (ua == null) return null;
        CorrectionVO vo = new CorrectionVO();
        vo.setId(ua.getId());
        vo.setUserId(ua.getUserId());
        vo.setOriginalContent(ua.getUserResponse());
        vo.setCorrectedContent(ua.getRevisedEssay());
        vo.setScore(ua.getScoreObtained());
        vo.setCreatedAt(ua.getAnswerTime() != null ? ua.getAnswerTime() : LocalDateTime.now());
        String ctype = ua.getErrorReason();
        if (ctype == null) ctype = "essay";
        switch (ctype) {
            case "translation":
                vo.setCorrectionType("translation");
                vo.setScoreTotal(new BigDecimal("106.5"));
                break;
            case "objective":
                vo.setCorrectionType("objective");
                vo.setScoreTotal(BigDecimal.valueOf(100));
                break;
            default:
                vo.setCorrectionType("essay");
                vo.setScoreTotal(new BigDecimal("15"));
        }
        if (ua.getQuestionId() != null && ua.getQuestionId() == 4L) vo.setCorrectionType("translation");
        CorrectionDetail detail = detailMapper.selectOne(new LambdaQueryWrapper<CorrectionDetail>()
                .eq(CorrectionDetail::getUserAnswerId, ua.getId()).last("LIMIT 1"));
        if (detail != null) {
            vo.setInputType(detail.getInputType());
            vo.setLevel(detail.getLevelMark());
            vo.setErrorMarks(detail.getErrorMarks());
            vo.setDimensions(detail.getDimensions());
            vo.setSuggestions(detail.getSuggestions());
            if (vo.getCorrectedContent() == null) vo.setCorrectedContent(detail.getCorrectedContent());
            if (vo.getCorrectionType() == null) vo.setCorrectionType(detail.getCorrectionType());
        }
        if (vo.getInputType() == null) vo.setInputType("manual");
        if (vo.getLevel() == null) vo.setLevel(ua.getScoreObtained() != null
                && ua.getScoreObtained().compareTo(vo.getScoreTotal().multiply(new BigDecimal("0.6"))) >= 0 ? "良好" : "不合格");
        return vo;
    }

    public CorrectionResultVO correctPaperByPhoto(String fileUrl) {
        Random r = new Random();
        String paperTitle = "CET模拟试卷 - 第" + (1 + r.nextInt(5)) + "次批改";
        int total = 25;
        int correct = 18 + r.nextInt(3);
        int wrong = total - correct - 2;
        int pending = 2;

        BigDecimal totalScore = new BigDecimal("100");
        BigDecimal score = BigDecimal.valueOf(correct * 100L).divide(BigDecimal.valueOf(total), 0, java.math.RoundingMode.HALF_UP);
        int rate = score.multiply(BigDecimal.valueOf(100)).divide(totalScore, 0, java.math.RoundingMode.HALF_UP).intValue();

        UserAnswer ua = new UserAnswer();
        ua.setUserId(DEFAULT_USER_ID);
        ua.setUserResponse("[OCR拍照识别] " + paperTitle);
        ua.setRevisedEssay("[批改结果] 答对" + correct + "道，答错" + wrong + "道");
        ua.setScoreObtained(score);
        ua.setErrorReason("objective");
        ua.setAnswerCount(1);
        ua.setAnswerTime(LocalDateTime.now());
        userAnswerMapper.insert(ua);

        CorrectionDetail d = new CorrectionDetail();
        d.setUserAnswerId(ua.getId());
        d.setCorrectionType("photo");
        d.setInputType("photo");
        d.setLevelMark(rate >= 85 ? "优秀" : rate >= 70 ? "良好" : rate >= 60 ? "合格" : "不合格");
        d.setDimensions("{\"correctRate\":" + rate + ",\"correct\":" + correct + ",\"wrong\":" + wrong + ",\"total\":" + total + ",\"pending\":" + pending + "}");
        d.setSuggestions("[\"拍照批改完成\",\"错题已自动标记，请逐题查看解析\"]");
        d.setCreatedAt(LocalDateTime.now());
        detailMapper.insert(d);

        CorrectionResultVO vo = new CorrectionResultVO();
        vo.setId(ua.getId());
        vo.setUserAnswerId(ua.getId());
        vo.setPaperTitle(paperTitle);
        vo.setScore(score);
        vo.setScoreTotal(totalScore);
        vo.setCorrectRate(rate);
        vo.setTimeUsedMinutes(40 + r.nextInt(20));
        vo.setCorrectCount(correct);
        vo.setWrongCount(wrong);
        vo.setPendingCount(pending);
        vo.setTotalCount(total);
        vo.setLevel(d.getLevelMark());
        vo.setCorrectedAt(ua.getAnswerTime());
        vo.setQuestions(generateMockQuestions(correct, wrong, pending, total));

        for (QuestionItemVO q : vo.getQuestions()) {
            if ("wrong".equals(q.getStatus())) {
                mistakeService.addToErrorBook(
                        q.getQuestionId() != null ? q.getQuestionId() : 100L + q.getIndex(),
                        q.getUserAnswer(), q.getCorrectAnswer(),
                        q.getKnowledgePoint() != null ? q.getKnowledgePoint() : "拍照批改错题"
                );
                q.setAddedToErrorBook(true);
            }
        }
        return vo;
    }

    public CorrectionResultVO getResultById(Long id) {
        UserAnswer ua = userAnswerMapper.selectById(id);
        if (ua == null) return null;
        Random r = new Random();
        String dims = null;
        String level = null;
        String ctype = "photo";
        CorrectionDetail cd = detailMapper.selectOne(new LambdaQueryWrapper<CorrectionDetail>()
                .eq(CorrectionDetail::getUserAnswerId, id).last("LIMIT 1"));
        if (cd != null) {
            dims = cd.getDimensions();
            level = cd.getLevelMark();
            ctype = cd.getCorrectionType();
        }
        int correct = 18, wrong = 3, pending = 2, total = 25;
        if (dims != null) {
            try {
                correct = extractInt(dims, "correct");
                wrong = extractInt(dims, "wrong");
                pending = extractInt(dims, "pending");
                total = extractInt(dims, "total");
                if (total <= 0) total = correct + wrong + pending;
            } catch (Exception ignored) {}
        }
        int finalCorrect = correct;
        int finalWrong = wrong;
        int finalPending = pending;
        int finalTotal = total;

        CorrectionResultVO vo = new CorrectionResultVO();
        vo.setId(ua.getId());
        vo.setUserAnswerId(ua.getId());
        vo.setPaperTitle("CET模拟试卷 - 批改结果");
        vo.setScore(ua.getScoreObtained() != null ? ua.getScoreObtained() : BigDecimal.valueOf(86));
        vo.setScoreTotal(BigDecimal.valueOf(100));
        vo.setCorrectRate((int) (finalCorrect * 100.0 / Math.max(1, finalTotal)));
        vo.setTimeUsedMinutes(45);
        vo.setCorrectCount(finalCorrect);
        vo.setWrongCount(finalWrong);
        vo.setPendingCount(finalPending);
        vo.setTotalCount(finalTotal);
        vo.setLevel(level != null ? level : "良好");
        vo.setCorrectedAt(ua.getAnswerTime() != null ? ua.getAnswerTime() : LocalDateTime.now());
        vo.setQuestions(generateMockQuestions(finalCorrect, finalWrong, finalPending, finalTotal));
        return vo;
    }

    public CorrectionResultVO getLatestResult() {
        UserAnswer u = userAnswerMapper.selectOne(
                new LambdaQueryWrapper<UserAnswer>()
                        .eq(UserAnswer::getUserId, DEFAULT_USER_ID)
                        .orderByDesc(UserAnswer::getAnswerTime)
                        .last("LIMIT 1"));
        return u != null ? getResultById(u.getId()) : null;
    }

    private int extractInt(String json, String key) {
        int idx = json.indexOf("\"" + key + "\":");
        if (idx < 0) return 0;
        int start = idx + key.length() + 4;
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        return Integer.parseInt(json.substring(start, end));
    }

    private List<QuestionItemVO> generateMockQuestions(int correct, int wrong, int pending, int total) {
        List<QuestionItemVO> list = new ArrayList<>();
        String[][] pool = {
                {"一元二次方程的解法", "一元二次方程概念",
                        "已知一元二次方程 x²-5x+6=0，求方程的两个解。",
                        "掌握一元二次方程求根公式与因式分解法。熟记判别式 Δ=b²-4ac 与根的关系。",
                        "容易混淆公式中的符号，尤其 -b 项容易漏掉负号；因式分解时十字相乘配对错误。",
                        "① 整理为标准形式 ② 尝试因式分解 ③ 不行用求根公式 ④ 检验答案"},
                {"二次函数图像判断", "二次函数性质",
                        "已知二次函数 y=ax²+bx+c，判断函数图像性质。",
                        "二次函数图像与性质。掌握开口方向、顶点坐标以及对称轴判断。",
                        "忽略了开口方向对a符号的影响；顶点横坐标 -b/(2a) 符号判断错误。",
                        "① 判断开口方向 ② 分析对称轴 ③ 根据条件求参数 ④ 得出最终答案"},
                {"整式的加减运算", "整式运算",
                        "化简：(3a²-2a+1)-(a²+3a-4)。",
                        "整式去括号与合并同类项法则；括号前负号各项变号。",
                        "去括号时漏乘系数；负号漏变号；合并同类项指数处理错误。",
                        "① 逐项去括号 ② 标记同类项 ③ 合并系数 ④ 整理结果"},
                {"因式分解", "因式分解方法",
                        "将多项式 x²-5x+6 进行因式分解。",
                        "因式分解四种方法：提公因式、公式、十字相乘、分组。",
                        "只分解一步不到底；平方差与完全平方公式混淆。",
                        "① 先提公因式 ② 观察项数 ③ 尝试十字相乘 ④ 检查是否可继续分解"},
                {"不等式组解集", "不等式性质",
                        "求解不等式组 {2x-1>3, x+4≤8} 的解集。",
                        "不等式三条基本性质；同大取大同小取小口诀。",
                        "两边乘负忘记变号；数轴空心实心判断失误。",
                        "① 分别解每个不等式 ② 画数轴 ③ 找公共部分 ④ 写出解集"},
                {"分式方程求解", "分式方程",
                        "解方程：2/(x-1) = 3/(x+1)。",
                        "分式方程去分母步骤；必须验根排除增根。",
                        "漏乘常数项；忘记检验增根；分母为零判断错。",
                        "① 找最简公分母 ② 两边同乘去分母 ③ 解整式方程 ④ 验根"},
                {"概率计算", "概率统计",
                        "袋中有3红2白球，不放回取两次，求两红概率。",
                        "古典概率定义；分步乘法与分类加法原理。",
                        "有放回无放回混淆；分步计数算错情况数。",
                        "① 确定等可能总数 ② 数目标事件数 ③ 相除得概率 ④ 检查合理性"},
                {"三角函数值", "三角函数",
                        "求 sin30°+cos60°-tan45° 的值。",
                        "特殊角30°/45°/60°的三角数值记忆表。",
                        "正弦余弦对应边混淆；tan45°误记为0。",
                        "① 逐项查特殊值表 ② 代入原式 ③ 计算结果 ④ 复查单位"},
                {"向量加减运算", "平面向量",
                        "已知向量 a=(2,3), b=(1,-1)，求 2a-b。",
                        "向量数乘、加减的坐标运算法则。",
                        "数乘时漏乘分量；减法负号用错位置。",
                        "① 数乘各分量 ② 对应分量相减 ③ 写出结果向量 ④ 验算几何意义"},
                {"立体几何体积", "空间几何体",
                        "底面半径3高4的圆锥，求体积。",
                        "圆锥体积公式 V=1/3πr²h；与圆柱区别。",
                        "忘记1/3系数；面积体积公式混淆。",
                        "① 写出已知 r,h ② 选对公式 ③ 代入计算 ④ 单位确认"},
                {"直线方程求解", "解析几何",
                        "过 (1,2) 且斜率为 3 的直线方程。",
                        "点斜式、斜截式、一般式互化。",
                        "点斜式符号代错；截距与距离概念混淆。",
                        "① 选点斜式 ② 代入点与斜率 ③ 整理为标准式 ④ 验证已知点"},
                {"数列通项公式", "数列",
                        "等差数列首项1公差3，求第10项。",
                        "等差等比通项公式与前n项和公式。",
                        "第n项下标差一；公差公比记错类型。",
                        "① 确认等差/等比 ② 选通项公式 ③ 代入 n=10 ④ 手算前几项校验"},
                {"集合交并运算", "集合与逻辑",
                        "A={1,2,3,4}, B={2,4,6}，求 A∩B。",
                        "交集并集补集定义；韦恩图示意。",
                        "交集并集符号弄反；列举时漏元素。",
                        "① 写出集合元素 ② 按定义筛选公共元素 ③ 用大括号写出 ④ 韦恩图验证"},
                {"导数切线方程", "导数应用",
                        "曲线 y=x² 在 (1,1) 处的切线方程。",
                        "导数几何意义；点斜式求切线。",
                        "求导公式记错；切点代入斜率算错。",
                        "① 求导 y'=2x ② 代入 x=1 得斜率 ③ 点斜式写方程 ④ 代入切点检验"},
                {"复数乘除运算", "复数",
                        "(1+2i)(3-4i) 的结果。",
                        "i²=-1；共轭复数；乘除展开。",
                        "忘记 i²=-1；虚部实部分类错误。",
                        "① FOIL展开 ② 合并同类项 ③ i²换-1 ④ 整理 a+bi"},
                {"双曲线渐近线", "圆锥曲线",
                        "x²/9 - y²/16 = 1 的渐近线方程。",
                        "椭圆双曲线 abc 关系与渐近线公式。",
                        "椭圆双曲线 abc 关系混淆；焦点轴判断错。",
                        "① 确认 x² 项正即横轴 ② 令右为0 ③ 开方得斜率 ④ 写出两条直线"},
                {"排列组合应用", "计数原理",
                        "5人排成一排，甲乙不相邻排法数。",
                        "捆绑法与插空法适用场景；A(n,k) 与 C(n,k)。",
                        "相邻不相邻方法搞反；排列组合公式混淆。",
                        "① 先排其他人 ② 算空位 ③ 插入甲乙 ④ 两数相乘"},
                {"绝对值不等式", "不等式",
                        "解不等式 |2x-1| ≤ 3。",
                        "|x|≤a 等价 -a≤x≤a；几何意义距离。",
                        "忘记中间并区间；去绝对值变号遗漏。",
                        "① 套公式拆复合不等式 ② 分别求解 ③ 取交集 ④ 数轴验证"},
                {"函数定义域", "函数概念",
                        "函数 y=√(x-2)+1/(x-3) 的定义域。",
                        "根号≥0、分母≠0、对数真>0 的综合。",
                        "等号遗漏；多种约束交集并集弄错。",
                        "① 列所有约束不等式 ② 逐一解 ③ 取交集 ④ 写出区间形式"},
                {"二项式定理系数", "二项式定理",
                        "(x+1)⁵ 展开式中 x³ 的系数。",
                        "通项公式 T_{r+1}=C(n,r)a^{n-r}b^r。",
                        "项数与r关系差一；组合数计算错误。",
                        "① 对应指数求 r ② 代通项公式 ③ 算 C(5,2) ④ 给出系数"},
                {"极坐标转化", "极坐标",
                        "极坐标 (2, π/3) 化为直角坐标。",
                        "x=ρcosθ, y=ρsinθ；弧度制。",
                        "角度与弧度混用；sin/cos对应xy反了。",
                        "① 写出ρ与θ ② 分别算 cos sin ③ 得到 x,y ④ 画示意图校验"},
                {"命题逻辑判断", "常用逻辑用语",
                        "\"若 x>2 则 x>3\" 的逆否命题。",
                        "四种命题关系；逆否同真假。",
                        "逆与否命题构造混淆；条件结论搞反。",
                        "① 识别原命题条件结论 ② 既逆又否 ③ 写出逆否 ④ 判断真假等价"}
        };

        int correctIdx = 0, wrongIdx = 0, pendingIdx = 0;
        String[] options = {"A", "B", "C", "D"};
        Random rnd = new Random();
        for (int i = 0; i < total && i < pool.length; i++) {
            String[] row = pool[i];
            QuestionItemVO q = new QuestionItemVO();
            q.setIndex(i + 1);
            q.setTitle(row[0]);
            q.setCategory(row[1]);
            q.setQuestionContent(row[2]);
            q.setKnowledgePoint(row[3]);
            q.setErrorAnalysis(row[4]);
            q.setSolutionLogic(row[5]);
            q.setAddedToErrorBook(false);
            q.setQuestionId(100L + i + 1);
            String ans = options[i % options.length];
            q.setCorrectAnswer(ans);

            String status;
            if (correctIdx < correct) {
                status = "correct";
                q.setUserAnswer(ans);
                correctIdx++;
            } else if (wrongIdx < wrong) {
                status = "wrong";
                String ua = options[(i + 1) % options.length];
                q.setUserAnswer(ua);
                wrongIdx++;
            } else {
                status = "pending";
                q.setUserAnswer(options[(i + 2) % options.length]);
                pendingIdx++;
            }
            q.setStatus(status);
            list.add(q);
        }
        return list;
    }
}
