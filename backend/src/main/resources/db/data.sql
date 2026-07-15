-- 初始化样例数据（MySQL 终版 schema）

INSERT INTO `user` (`username`, `password`, `phone`, `avatar`) VALUES
('test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
 '13800138001', 'https://picsum.photos/id/64/100/100');

INSERT INTO `prep_plan` (`user_id`, `exam_type`, `user_target`, `exam_time`) VALUES
(1, '六级', 580, '2025-12-20');

INSERT INTO `reading_material` (`content`) VALUES
('The ongoing digital transformation has fundamentally reshaped how higher education institutions deliver learning experiences.'),
('Coral reefs around the world are facing unprecedented threats from climate change, ocean acidification, and pollution.');

INSERT INTO `cloze_option_group` (`options`) VALUES
('["sustained","sustainable","suspected","substantial","steady","shrinking","significant","sophisticated","social","spiritual","specific","stressful","subjective","strategic","superficial"]');

INSERT INTO `exam_question` (`question_type`, `full_score`, `difficulty_coef`, `analysis_text`, `standard_answer`, `is_public`) VALUES
('作文', 15.0, 0.50, '切题、结构、语法、词汇四维评分。', NULL, 1),
('听力', 7.1, 0.55, '长对话细节建议题。', 'A', 1),
('翻译', 106.5, 0.50, '关键术语准确、语序地道。', 'Chinese tea culture has a long history.', 1),
('选词填空', 3.55, 0.55, '根据上下文选 sustained。', 'H', 1),
('段落匹配', 7.1, 0.60, '段落 G 含 web-based evaluation 同义替换。', 'G', 1),
('仔细阅读', 14.2, 0.65, '第一段主旨：数字化转型改变高等教育。', 'B', 1),
('仔细阅读', 14.2, 0.60, '珊瑚礁减少原因：气候变化等。', 'B', 1),
('听力', 7.1, 0.68, '新闻主旨题。', 'C', 1);

INSERT INTO `question_essay` (`question_id`, `standard`, `stem`, `essay_restrions`, `ai_analysis`, `theme`) VALUES
(1, '切题40%+结构25%+语法20%+语言15%', 'Write an essay on "Online Learning".', '150-200词', '四维批改', '教育科技');

INSERT INTO `question_listening` (`question_id`, `stem`, `options`, `points`) VALUES
(2, 'What does the woman suggest?', '{"A":"Practice in front of a mirror","B":"Watch presentations","C":"Take a course","D":"Join debate club"}', '长对话'),
(8, 'What is the main idea?', '{"A":"New coral species","B":"Restore reefs","C":"Coral decline","D":"Ocean tourism"}', '新闻主旨');

INSERT INTO `question_translation` (`question_id`, `stem`, `theme`, `scoring_standard`) VALUES
(3, '中国的茶文化源远流长，是中华民族传统文化的重要组成部分。', '传统文化', '术语60%+流畅20%');

INSERT INTO `question_banked_cloze` (`question_id`, `material_id`, `option_group_id`, `question_number`) VALUES
(4, 2, 1, 26);

INSERT INTO `question_paragraph_matching` (`question_id`, `material_id`, `stem`, `test_point`) VALUES
(5, 1, 'Which paragraph contains web-based assessment methods?', '段落匹配');

INSERT INTO `question_careful_reading` (`question_id`, `material_id`, `stem`, `options`, `test_point`) VALUES
(6, 1, 'What is the main idea of the first paragraph?', '{"A":"Classrooms replaced","B":"Digital transformation changed education","C":"Online expensive","D":"Students prefer face-to-face"}', '主旨题'),
(7, 2, 'Main reason for coral reef decline?', '{"A":"Overfishing","B":"Climate change and pollution","C":"Oil spills","D":"Tourism"}', '细节题');

INSERT INTO `exam_paper` (`title`, `is_cet4`, `paper_type`) VALUES
('2024年12月六级模拟卷', 0, '系统卷');

INSERT INTO `paper_question` (`paper_id`, `question_id`, `sort_order`) VALUES
(1, 1, 1), (1, 2, 2), (1, 8, 3), (1, 4, 4), (1, 5, 5), (1, 6, 6), (1, 7, 7), (1, 3, 8);

INSERT INTO `study_plan` (`user_id`, `week_day`, `title`, `content`, `duration`, `status`) VALUES
(1, 1, '听力精练', '2套听力真题', 60, 1),
(1, 2, '阅读专项', '仔细阅读+段落匹配', 90, 0);
