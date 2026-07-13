-- ============================================================
-- 四六级备考平台 - 初始化样例数据
-- 严格对应新设计的 11 + 3 张数据表
-- ============================================================

-- ==================== 1. 用户与备考模块 ====================

-- 用户：密码使用 BCrypt 加密的 "123456"
INSERT INTO user (username, password, phone, avatar) VALUES
('test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
 '13800138001', 'https://picsum.photos/id/64/100/100');

-- 备考计划（1:1 关联用户1）
INSERT INTO prep_plan (user_id, exam_type, user_target, exam_time) VALUES
(1, '六级', 580, '2025-12-20');

-- ==================== 2. 试题与试卷模块 ====================

-- 阅读材料（供仔细阅读题共享）
INSERT INTO reading_material (content) VALUES
('The ongoing digital transformation has fundamentally reshaped how higher education institutions deliver learning experiences. Over the past decade, online course enrollment has grown by more than 200%, with millions of students now accessing lectures, assignments, and assessments entirely through web-based platforms.'),

('Coral reefs around the world are facing unprecedented threats from climate change, ocean acidification, and pollution. Scientists estimate that more than 50% of the world''s coral reefs have been lost in the past three decades, and the trend is accelerating.');

-- 试题主表 (8道题)
INSERT INTO exam_question (question_type, full_score, difficulty_coef, analysis_text, standard_answer, is_public) VALUES
('仔细阅读',  14.2, 0.65, '第一段主旨在说明数字化转型从根本上改变了高等教育的授课方式，在线课程注册率增长了200%以上。',                                                                                                                                                                                          'B', 1),
('仔细阅读',  14.2, 0.60, '根据文章第二段，珊瑚礁减少的主要原因包括气候变化、海洋酸化和污染。选项B最全面。',                                                                                                                                                                                                            'B', 1),
('听力',       7.1, 0.55, '女士建议男士多在镜子前练习，可以通过录制自己的演讲并回看找出问题。',                                                                                                                                                                                                            'A', 1),
('翻译',     106.5, 0.50, '关键表达：茶文化 tea culture；承载 carry；不可或缺的角色 indispensable role。注意语序调整和中文无主语句补主语技巧。',                                                                                                                                                            'Chinese tea culture has a long history and is an important part of Chinese traditional culture. Tea is not only a healthy drink, but also carries deep historical and humanistic spirit. Since ancient times, tea has played an indispensable role in Chinese people''s daily life.', 1),
('信息匹配',   7.1, 0.60, '根据关键词 "online assessment" 在原文 G 段落出现同义替换词 "web-based evaluation"，故选 G。',                                                                                               'G', 1),
('选词填空',   3.55, 0.55, '空格位于冠词 a(n) 之后名词之前，需要形容词。根据上下文语义 "_____ growth" 应选 "sustained"（持续的）。',                                                                                   'H', 1),
('作文',      15.0, 0.50, '切题：围绕在线学习的利与弊展开论述；结构：三段式（引言-主体-结论）；语言：注意主谓一致、固定搭配和高级表达。',                                                                                  NULL, 1),
('听力',       7.1, 0.68, '新闻主旨题，答案通常在导语部分。文中第一句提到 "New research shows that coral reefs..."，概括得出主题。',                                                                                                                                                  'C', 1);

-- 作文子表（第7题）
INSERT INTO question_essay (question_id, standard, stem, essay_restrions, ai_analysis, theme) VALUES
(7,
 '1. 切题性（40%）：是否围绕 "Online learning" 论述利弊；2. 结构（25%）：三段式清晰，衔接自然；3. 语法（20%）：基本语法错误少；4. 语言（15%）：高级词汇、复合句式',
 'Directions: For this part, you are allowed 30 minutes to write an essay on the topic "The Advantages and Disadvantages of Online Learning". You should write at least 150 words but no more than 200 words.',
 '字数150-200词，议论文文体，使用三段式结构（开头+主体正反对比+结尾个人观点）',
 '请从以下维度批改：切题性/结构逻辑性/语法准确性/词汇多样性。评分按15分满分，最后给出具体可落地的改进建议。',
 '教育科技');

-- 翻译子表（第4题）
INSERT INTO question_translation (question_id, stem, theme, scoring_standard) VALUES
(4,
 '中国的茶文化源远流长，是中华民族传统文化的重要组成部分。茶叶不仅是一种健康饮品，更承载着深厚的历史底蕴与人文精神。从古至今，茶在中国人的日常生活中都扮演着不可或缺的角色。',
 '传统文化/茶文化',
 '给分点：1. 关键术语准确（茶文化tea culture、历史底蕴historical heritage等）- 60分；2. 句子流畅，语序地道 - 20分；3. 语态/时态正确 - 10分；4. 无拼写错误 - 10分。扣分：大错每处-3分，小错每处-1分');

-- 听力子表（第3、8题）
INSERT INTO question_listening (question_id, stem, options, points) VALUES
(3,
 'What does the woman suggest the man do to improve his presentation skills?',
 '{"A":"Practice more in front of a mirror","B":"Watch more professional presentations online","C":"Take a public speaking course","D":"Join the university debate club"}',
 '长对话细节建议题'),
(8,
 'What is the main idea of the news report?',
 '{"A":"A new species of coral was discovered in the Pacific","B":"Scientists have found a way to restore coral reefs","C":"New research reveals the alarming decline of global coral reefs","D":"Ocean tourism is affecting marine ecosystems"}',
 '新闻主旨题');

-- 阅读子表（第1、2、5、6题）
INSERT INTO question_reading (question_id, material_id, stem, options, points) VALUES
(1, 1,
 '46. What is the main idea of the first paragraph?',
 '{"A":"Traditional classrooms have been completely replaced by online learning.","B":"Digital transformation has greatly changed higher education delivery.","C":"Online courses are more expensive than traditional education.","D":"Most students prefer face-to-face learning environments."}',
 '段落主旨大意题'),
(2, 2,
 '56. What is the main reason for the decline of the world''s coral reefs according to the passage?',
 '{"A":"Overfishing and illegal harvesting","B":"Climate change, ocean acidification and pollution","C":"Cargo ship oil spills and pollution","D":"Diving tourism and human activities"}',
 '细节理解题（原因类）'),
(5, 1,
 '57. Which paragraph contains the information about web-based student assessment methods?',
 '{"A":"Universities remain cautious about investing heavily in remote teaching infrastructure.","B":"Many schools have started to issue digital certificates for students who complete MOOCs.","C":"Students in rural areas generally have limited access to stable internet connections.","D":"Professors report that cheating rates have increased significantly in online-only exams.","E":"Tech companies now offer AI-powered proctoring solutions for live online assessments.","F":"Most Ivy League universities still require on-campus attendance for core courses.","G":"Over 70% of institutions now deliver at least part of their quizzes and evaluations through web-based platforms.","H":"Student retention rates are generally lower for fully asynchronous online courses."}',
 '段落信息匹配题（8选1）'),
(6, 2,
 '36. The ______ growth of coral reef tourism has brought both economic benefits and environmental challenges to coastal communities.',
 '{"A":"sustained","B":"sustainable","C":"suspected","D":"substantial","E":"steady","F":"shrinking","G":"significant","H":"sophisticated","I":"social","J":"spiritual","K":"specific","L":"stressful","M":"subjective","N":"strategic","O":"superficial"}',
 '选词填空（形容词）');

-- ==================== 追加 6 道完整 CET 真题 + 共享阅读材料（提高 OCR 匹配命中率）====================

INSERT INTO reading_material (content) VALUES
('Researchers have long argued about whether remote work truly improves employee productivity. A 2024 study tracking 16,000 white-collar workers across 12 countries found that hybrid teams delivered 13% more output than fully on-site groups, largely because commuting time was redirected to focused tasks. However, fully remote teams scored 8% lower on collaborative innovation metrics, especially when projects required spontaneous brainstorming.');

INSERT INTO exam_question (question_type, full_score, difficulty_coef, analysis_text, standard_answer, is_public) VALUES
('仔细阅读', 14.2, 0.62,
 '根据第三段数据：hybrid（混合办公）团队比纯线下高 13%，而 fully remote（纯远程）团队协作创新得分低 8%。因此 B 最符合原文。',
 'B', 1),
('仔细阅读', 14.2, 0.68,
 '题干为文章主旨。第一段提出争议，第二段给 hybrid 优势数据，第三段给 fully remote 的劣势，整体是对比三种办公模式的效率与创新影响，故选 A。',
 'A', 1),
('听力理解', 7.1, 0.58,
 '女士说：I really think you should join the public speaking club at the student center — they run weekly mock contests and give recorded feedback. 核心建议是加入演讲俱乐部，故选 C。',
 'C', 1),
('听力理解', 7.1, 0.65,
 '新闻导语：The city council has finally approved a 10-year plan to plant 50,000 new trees and expand three urban parks，概括批准绿化扩建计划，选 D。',
 'D', 1),
('词汇语法', 3.55, 0.48,
 '考察固定句型 It is high time that + 主语 + 过去式（虚拟语气），故选 B (started)。',
 'B', 1),
('词汇语法', 3.55, 0.55,
 '考察定语从句介词前置+关系代词：先行词是 theories，从句是 based on which，所以前置后为 on which，选 D。',
 'D', 1);

INSERT INTO question_reading (question_id, material_id, stem, options, points) VALUES
(9, 3,
 '51. According to the 2024 study, which group performed best in overall work output?',
 '{"A":"Fully on-site teams","B":"Hybrid (mixed remote + on-site) teams","C":"Fully remote teams","D":"International consultant teams"}',
 '数据细节对比题'),
(10, 3,
 '52. What is the best title for the passage?',
 '{"A":"Remote vs On-site vs Hybrid: Comparing Productivity and Innovation","B":"Why All Companies Should Switch to Fully Remote Work","C":"The Hidden Costs of Daily Commuting","D":"How AI Tools Reshape the Modern Workplace"}',
 '主旨大意题');

INSERT INTO question_listening (question_id, stem, options, points) VALUES
(11,
 'What does the woman suggest the man do to overcome his fear of public speaking?',
 '{"A":"Watch TED talks online to learn speaking techniques","B":"Record his practice speeches and review them","C":"Join the university public speaking club for weekly training","D":"Consult a professional speech coach one-on-one"}',
 '长对话建议细节题'),
(12,
 'What is the main topic of the news report?',
 '{"A":"A new subway line opens downtown to reduce traffic","B":"Local schools launch environmental volunteer programs","C":"Residents complain about noise from the night market","D":"The city approves a 10-year green expansion plan (trees and parks)"}',
 '新闻报道主旨题');

INSERT INTO question_reading (question_id, material_id, stem, options, points) VALUES
(13, NULL,
 '21. It is high time that the government ______ effective measures to curb the spread of misinformation on social media.',
 '{"A":"starts","B":"started","C":"has started","D":"will start"}',
 '虚拟语气（It is high time that...）'),
(14, NULL,
 '25. The theories ______ this research paper is based were first put forward by a group of Russian linguists in the 1960s.',
 '{"A":"by which","B":"with which","C":"for which","D":"on which"}',
 '定语从句：介词前置+which');

-- 试卷表（补 1 套综合模拟卷）
INSERT INTO exam_paper (title, is_cet4, paper_type) VALUES
('六级综合模拟卷（二）', 0, '组卷');

-- 试卷-试题关联：paper 2（阅读专项）补 4 题更丰富；paper 3（综合模拟卷二）塞 8 题新题 + 原题
INSERT INTO paper_question (paper_id, question_id, sort_order) VALUES
(2, 9, 5),
(2, 10, 6),
(2, 13, 7),
(2, 14, 8),
(3, 1, 1),
(3, 2, 2),
(3, 9, 3),
(3, 10, 4),
(3, 11, 5),
(3, 12, 6),
(3, 13, 7),
(3, 14, 8);

-- 试卷表（2套）
INSERT INTO exam_paper (title, is_cet4, paper_type) VALUES
('2024年12月大学英语六级真题', 0, '系统卷'),
('六级阅读专项模拟卷（一）',       0, '组卷');

-- 试卷-试题关联
INSERT INTO paper_question (paper_id, question_id, sort_order) VALUES
(1, 1, 1),
(1, 2, 2),
(1, 3, 3),
(1, 5, 4),
(1, 6, 5),
(1, 4, 6),
(1, 7, 7),
(2, 1, 1),
(2, 2, 2),
(2, 5, 3),
(2, 6, 4);

-- ==================== 3. 作答与错题本模块 ====================

-- 用户作答（历史作答记录）
INSERT INTO user_answer (user_id, paper_id, question_id, user_response, revised_essay, score_obtained, error_reason, answer_count, answer_time) VALUES
(1, 1, 1, 'A', NULL,   0,   '粗心失误，关键词未定位到',                        1, '2025-06-07 10:23:00'),
(1, 1, 2, 'B', NULL,   0,   '审题偏差，把 "main reason" 理解成了 "first reason"', 2, '2025-06-10 09:15:00'),
(1, 1, 3, 'C', NULL,   0,   '听力辨别错误，conclusion和suggestion混淆',         3, '2025-06-08 14:30:00'),
(1, NULL, 4,
 'China tea culture has a long history, it is important part of Chinese traditional culture. Tea is healthy drink, also has deep history. From old to now, tea play important role in Chinese everyday life.',
 'Chinese tea culture has a long history and is an important part of Chinese traditional culture. Tea is not only a healthy drink, but also carries deep historical heritage. Since ancient times, tea has played an indispensable role in Chinese daily life.',
  85.2, '固定搭配缺失、主语重复、语法错误', 2, '2025-06-08 16:45:00');

-- 错题本（4道错题）
INSERT INTO mistake_record (user_id, question_id, wrong_count, source, last_wrong_time) VALUES
(1, 1, 1, '2024年12月六级真题', '2025-06-07 10:23:00'),
(1, 2, 2, '2024年12月六级真题', '2025-06-10 09:15:00'),
(1, 3, 3, '专项练习·听力长对话', '2025-06-08 14:30:00'),
(1, 4, 2, '专项练习·汉译英',     '2025-06-08 16:45:00');

-- ==================== 附加功能表样例数据 ====================

-- 学习周计划
INSERT INTO study_plan (user_id, week_day, title, content, duration, status, plan_date) VALUES
(1, 1, '阅读理解专项训练', '2篇仔细阅读 + 1篇信息匹配', 120, 1, '2025-07-07'),
(1, 2, '听力真题训练',     '1套听力真题 + 错题精听',   90, 1, '2025-07-08'),
(1, 3, '翻译专项练习',     '中国文化类翻译1篇',         60, 0, '2025-07-09'),
(1, 4, '作文写作训练',     '议论文写作 + AI批改',       90, 0, '2025-07-10'),
(1, 5, '错题复盘',         '本周错题重做 + 考点整理',   60, 0, '2025-07-11'),
(1, 6, '完整模考',         '一套完整模拟试题训练',      150, 0, '2025-07-12'),
(1, 7, '休息复盘',         '回顾本周知识点，调整计划',   30, 0, '2025-07-13');

-- AI聊天历史
INSERT INTO ai_chat (user_id, role, content) VALUES
(1, 'ai', '你好！我是四六级专属备考助教，可以帮你解决以下问题：
• 题干翻译与长难句语法拆解
• 错题深度解析与考点说明
• 作文句式优化与表达升级
• 单词释义、用法与近义词辨析

请输入你的问题，或上传题目图片进行提问~'),
(1, 'user', '帮我拆解一下这句话的语法结构："The ongoing digital transformation has fundamentally reshaped how higher education institutions deliver learning experiences."'),
(1, 'ai', '【长难句拆解】
主句主干：The ongoing digital transformation has reshaped + 宾语从句

1. 主语部分：The ongoing digital transformation
   ongoing 和 digital 均为前置定语，修饰核心名词 transformation

2. 谓语：has fundamentally reshaped
   fundamentally 为副词作程度状语，修饰动词 reshaped

3. 宾语从句（how 引导）：how higher education institutions deliver learning experiences
   从句主语：institutions（higher education 前置定语）
   从句谓语：deliver
   从句宾语：learning experiences

参考翻译：持续的数字化转型从根本上改变了高等教育机构提供学习体验的方式。');

-- 智能批改明细（对应user_answer第4条：翻译题）
INSERT INTO correction_detail (user_answer_id, error_marks, dimensions, suggestions, corrected_content, level_mark, correction_type, input_type) VALUES
(4,
 '[{"type":"wording","origin":"China tea culture","corrected":"Chinese tea culture","position":1},{"type":"grammar","origin":"it is important part","corrected":"is an important part","position":2},{"type":"wording","origin":"From old to now","corrected":"Since ancient times","position":3}]',
 '{"accuracy":80,"fluency":72,"vocabulary":60,"sentence_variety":68}',
 '["翻译准确度较好，核心意思表达完整","部分词汇搭配不够地道（China→Chinese），建议积累固定表达","缺少关联词 not only...but also...，句式多样性有待提升"]',
 'Chinese tea culture has a long history and is an important part of Chinese traditional culture.',
 '良好', 'translation', 'manual');
