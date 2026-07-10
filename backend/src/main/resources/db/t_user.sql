CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    email VARCHAR(100),
    exam_type TINYINT DEFAULT 2 COMMENT '1:四级, 2:六级',
    target_score INT DEFAULT 580,
    exam_date DATE,
    daily_study_time INT DEFAULT 120,
    study_progress INT DEFAULT 0 COMMENT '0-100',
    mastery_level INT DEFAULT 0 COMMENT '0-100',
    days_remaining INT DEFAULT 45,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(20) NOT NULL COMMENT 'listening/reading/translation/essay/info_matching/cloze',
    category VARCHAR(20) COMMENT '仔细阅读/信息匹配/选词填空/听力等',
    exam_type TINYINT DEFAULT 2 COMMENT '1:四级, 2:六级',
    title TEXT,
    content TEXT,
    options TEXT COMMENT 'JSON格式选项',
    answer VARCHAR(10),
    analysis TEXT,
    difficulty TINYINT DEFAULT 2 COMMENT '1:简单,2:中等,3:困难',
    source VARCHAR(100),
    score DECIMAL(5,2),
    status TINYINT DEFAULT 1 COMMENT '0:待审核,1:已通过,2:已退回',
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS error_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_answer VARCHAR(50),
    correct_answer VARCHAR(50),
    error_count INT DEFAULT 1,
    error_type VARCHAR(20),
    score_got DECIMAL(5,2),
    score_total DECIMAL(5,2),
    last_error_at DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS correction (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    correction_type VARCHAR(20) NOT NULL COMMENT 'essay/translation/objective',
    input_type VARCHAR(20) COMMENT 'photo/manual/file',
    original_content TEXT,
    corrected_content TEXT,
    score DECIMAL(5,2),
    score_total DECIMAL(5,2),
    level VARCHAR(20),
    error_marks TEXT COMMENT 'JSON标注',
    dimensions TEXT COMMENT 'JSON评分维度',
    suggestions TEXT COMMENT 'JSON总评建议',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS study_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    week_day TINYINT NOT NULL COMMENT '1-7',
    title VARCHAR(100),
    content VARCHAR(255),
    duration INT,
    status TINYINT DEFAULT 0 COMMENT '0:未完成,1:已完成',
    plan_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS paper (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    name VARCHAR(200) NOT NULL,
    exam_type TINYINT DEFAULT 2,
    difficulty TINYINT DEFAULT 2,
    total_score DECIMAL(6,2) DEFAULT 710,
    duration INT DEFAULT 130,
    mode VARCHAR(20) DEFAULT 'auto' COMMENT 'auto/manual',
    question_ids TEXT COMMENT 'JSON',
    config TEXT COMMENT 'JSON组卷配置',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ai_chat (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role VARCHAR(10) NOT NULL COMMENT 'user/assistant',
    content TEXT NOT NULL,
    message_type VARCHAR(20) DEFAULT 'text',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);
