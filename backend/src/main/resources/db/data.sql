INSERT INTO t_user (username, nickname, avatar, exam_type, target_score, exam_date, daily_study_time, study_progress, mastery_level, days_remaining) VALUES
('student01', '同学小王', 'https://picsum.photos/id/64/100/100', 2, 580, '2025-12-20', 120, 72, 68, 45);

INSERT INTO question (type, category, exam_type, title, content, options, answer, analysis, difficulty, source, score, status, user_id) VALUES
('reading', '仔细阅读', 2, '46. What is the main idea of the first paragraph?', 'The ongoing digital transformation has fundamentally reshaped how higher education institutions deliver learning experiences. Over the past decade, online course enrollment has grown by more than 200%, with millions of students now accessing lectures, assignments, and assessments entirely through web-based platforms.',
'{"A":"Traditional classrooms have been completely replaced by online learning.","B":"Digital transformation has greatly changed higher education delivery.","C":"Online courses are more expensive than traditional education.","D":"Most students prefer face-to-face learning environments."}',
'B', '第一段主旨在说明数字化转型从根本上改变了高等教育的授课方式，在线课程注册率增长了200%以上。', 2, '2024年12月六级真题', 14.20, 1, 1),
('reading', '仔细阅读', 2, '56. What is the main reason for the decline of the world''s coral reefs according to the passage?', 'Coral reefs around the world are facing unprecedented threats from climate change, ocean acidification, and pollution. Scientists estimate that more than 50% of the world''s coral reefs have been lost in the past three decades.',
'{"A":"Overfishing","B":"Climate change and ocean warming","C":"Ship pollution","D":"Tourism development"}',
'C', '根据文章第二段，珊瑚礁减少的主要原因包括气候变化、海洋酸化和污染。', 2, '2024年12月六级真题', 14.20, 1, 1),
('listening', '听力理解', 2, '23. What does the woman suggest the man do to improve his presentation skills?', 'Conversation audio content about presentation skills improvement suggestions.',
'{"A":"Practice more in front of a mirror","B":"Watch more professional presentations","C":"Take a public speaking course","D":"Join a debate club"}',
'A', '女士建议男士多在镜子前练习，可以通过录制自己的演讲并回看找出问题。', 2, '专项练习', 7.10, 1, 1),
('translation', '翻译', 2, '中国茶文化翻译', '中国的茶文化源远流长，是中华民族传统文化的重要组成部分。茶叶不仅是一种健康饮品，更承载着深厚的历史底蕴与人文精神。从古至今，茶在中国人的日常生活中都扮演着不可或缺的角色。',
NULL, NULL, 'Chinese tea culture has a long history and is an important part of Chinese traditional culture. Tea is not only a healthy drink, but also carries deep historical and humanistic spirit. Since ancient times, tea has played an indispensable role in Chinese people''s daily life.',
2, '2024年06月六级真题', 106.50, 1, 1),
('info_matching', '信息匹配', 2, '57. Information matching question 57', 'Matching content about digital learning platforms.', '{}', 'G', '根据关键词"online assessment"匹配G段落', 2, '专项练习', 7.10, 1, 1),
('cloze', '选词填空', 2, '36. Cloze test blank 36', 'Cloze passage with blank.', '{}', 'H', '根据上下文语法和语义，选H选项', 2, '专项练习', 3.55, 1, 1);

INSERT INTO error_question (user_id, question_id, user_answer, correct_answer, error_count, error_type, score_got, score_total, last_error_at) VALUES
(1, 1, 'A', 'B', 1, '粗心失误', 0, 14.20, '2025-06-07'),
(1, 2, 'B', 'C', 2, '审题偏差', 0, 14.20, '2025-06-10'),
(1, 3, 'C', 'A', 3, '听力辨别错误', 0, 7.10, '2025-06-08'),
(1, 4, NULL, NULL, 2, '语序不当', 8, 106.50, '2025-06-08');

INSERT INTO correction (user_id, correction_type, input_type, original_content, corrected_content, score, score_total, level, error_marks, dimensions, suggestions) VALUES
(1, 'essay', 'manual',
'Nowadays with the rapid development of digital technology, online learning has become more and more popular among college students. From my perspective, online learning have both advantages and disadvantages. On the one hand, it is very convenient. We can study at any time and any place. We can also watch the course if we don''t understand. On the other hand, online learning requires strong self-discipline. Many students can not focus on study when there are many distractions at home. In conclude, we should make good use of online learning and avoid its shortcomings.',
'Nowadays, with the rapid development of digital technology, online learning has become more and more popular among college students. From my perspective, online learning has both advantages and disadvantages. On the one hand, it is very convenient. We can study at any time and any place. We can also replay the course if we don''t understand. On the other hand, online learning requires strong self-discipline. Many students cannot focus on study when there are many distractions at home. In conclusion, we should make good use of online learning and avoid its shortcomings.',
11, 15, '良好',
'[{"type":"grammar","origin":"have","corrected":"has","position":2},{"type":"wording","origin":"watch","corrected":"replay","position":5},{"type":"grammar","origin":"can not","corrected":"cannot","position":8},{"type":"wording","origin":"In conclude","corrected":"In conclusion","position":10}]',
'{"cutting":85,"structure":75,"grammar":65,"vocabulary":70}',
'["整体切题，观点明确，三段式结构清晰","语法错误较多，注意主谓一致和固定搭配","建议增加高级词汇和复合句式，提升表达丰富度"]'),
(1, 'translation', 'manual',
'中国的茶文化源远流长，是中华民族传统文化的重要组成部分。茶叶不仅是一种健康饮品，更承载着深厚的历史底蕴与人文精神。从古至今，茶在中国人的日常生活中都扮演着不可或缺的角色。',
'Chinese tea culture has a long history and is an important part of Chinese traditional culture. Tea is not only a healthy drink, but also carries deep historical and humanistic spirit. Since ancient times, tea has played an indispensable role in Chinese people''s daily life.',
10, 15, '良好',
'[{"type":"wording","origin":"China tea culture","corrected":"Chinese tea culture","position":1},{"type":"grammar","origin":"has","corrected":"carries","position":4},{"type":"wording","origin":"From old to now","corrected":"Since ancient times","position":7}]',
'{"accuracy":80,"fluency":72,"vocabulary":60,"sentence_variety":68}',
'["翻译准确度较好，核心意思表达准确","部分词汇搭配不够地道，建议积累固定表达","注意时态和句式多样性"]');

INSERT INTO study_plan (user_id, week_day, title, content, duration, status, plan_date) VALUES
(1, 1, '阅读理解专项训练', '2篇仔细阅读 + 1篇信息匹配', 120, 1, '2025-07-07'),
(1, 2, '听力真题训练', '1套听力真题 + 错题精听', 90, 1, '2025-07-08'),
(1, 3, '翻译专项练习', '中国文化类翻译1篇', 60, 0, '2025-07-09'),
(1, 4, '作文写作训练', '议论文写作 + AI批改', 90, 0, '2025-07-10'),
(1, 5, '错题复盘', '本周错题重做 + 考点整理', 60, 0, '2025-07-11'),
(1, 6, '完整模考', '一套完整模拟试题训练', 150, 0, '2025-07-12'),
(1, 7, '休息复盘', '回顾本周知识点，调整计划', 30, 0, '2025-07-13');

INSERT INTO paper (user_id, name, exam_type, difficulty, total_score, duration, mode, question_ids, config) VALUES
(1, '2024年12月大学英语六级真题', 2, 2, 710, 130, 'auto', '[1,2,3,5,6]', NULL),
(1, '六级阅读专项模拟卷（一）', 2, 2, 248.5, 40, 'auto', '[1,2,5,6]', NULL);

INSERT INTO ai_chat (user_id, role, content) VALUES
(1, 'ai', '你好！我是四六级专属备考助教，可以帮你解决以下问题：\n• 题干翻译与长难句语法拆解\n• 错题深度解析与考点说明\n• 作文句式优化与表达升级\n• 单词释义、用法与近义词辨析\n\n请输入你的问题，或上传题目图片进行提问~'),
(1, 'user', '帮我拆解一下这句话的语法结构："The ongoing digital transformation has fundamentally reshaped how higher education institutions deliver learning experiences."'),
(1, 'ai', '【长难句拆解】\n主句主干：The ongoing digital transformation has reshaped + 宾语从句\n\n1. 主语部分：The ongoing digital transformation\nongoing 和 digital 均为定语，修饰核心名词 transformation\n\n2. 谓语：has fundamentally reshaped\nfundamentally 为副词作状语，修饰动词 reshaped\n\n3. 宾语从句：how higher education institutions deliver learning experiences\nhow 引导宾语从句，从句主语：institutions，谓语：deliver，宾语：experiences\n\n参考翻译：持续的数字化转型从根本上改变了高等教育机构提供学习体验的方式。');
