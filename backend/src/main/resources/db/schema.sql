-- ============================================================
-- 四六级备考平台 - 概要设计E-R图对应 11 张数据表
-- 严格按照需求规格说明书中的字段定义设计
-- 数据库：H2 内存数据库（MODE=MySQL 兼容模式）
-- ============================================================

-- ==================== 1. 用户与备考模块 (2张表) ====================

-- 1.1 用户表 (user)
CREATE TABLE IF NOT EXISTS user (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    phone       VARCHAR(20)  UNIQUE,
    avatar      VARCHAR(255),
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT      DEFAULT 0
);

-- 1.2 备考计划表 (prep_plan) - 1:1 关联用户，user_id 唯一
CREATE TABLE IF NOT EXISTS prep_plan (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL UNIQUE,
    exam_type   VARCHAR(50),
    user_target INT,
    exam_time   DATE,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT      DEFAULT 0
);

-- ==================== 2. 试题与试卷模块 (8张表) ====================

-- 2.1 试题主表 (exam_question)
CREATE TABLE IF NOT EXISTS exam_question (
    id               BIGINT        PRIMARY KEY AUTO_INCREMENT,
    question_type    VARCHAR(50)   NOT NULL,
    full_score       DECIMAL(4,1),
    difficulty_coef  DECIMAL(3,2),
    analysis_text    TEXT,
    standard_answer  TEXT,
    is_public        TINYINT       DEFAULT 1,
    created_at       TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    deleted          TINYINT       DEFAULT 0
);

-- 2.2 作文子表 (question_essay)
CREATE TABLE IF NOT EXISTS question_essay (
    question_id     BIGINT        PRIMARY KEY,
    standard        TEXT,
    stem            TEXT,
    essay_restrions TEXT,
    ai_analysis     TEXT,
    theme           VARCHAR(100)
);

-- 2.3 翻译子表 (question_translation)
CREATE TABLE IF NOT EXISTS question_translation (
    question_id      BIGINT        PRIMARY KEY,
    stem             TEXT,
    theme            VARCHAR(100),
    scoring_standard TEXT
);

-- 2.4 听力子表 (question_listening)
CREATE TABLE IF NOT EXISTS question_listening (
    question_id BIGINT        PRIMARY KEY,
    stem        TEXT,
    options     TEXT,
    points      VARCHAR(100)
);

-- 2.5 阅读材料表 (reading_material)
CREATE TABLE IF NOT EXISTS reading_material (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    content    TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2.6 阅读子表 (question_reading)
CREATE TABLE IF NOT EXISTS question_reading (
    question_id BIGINT        PRIMARY KEY,
    material_id BIGINT,
    stem        TEXT,
    options     TEXT,
    points      VARCHAR(100)
);

-- 2.7 试卷表 (exam_paper)
CREATE TABLE IF NOT EXISTS exam_paper (
    id          BIGINT        PRIMARY KEY AUTO_INCREMENT,
    title       VARCHAR(150)  NOT NULL,
    is_cet4     TINYINT       DEFAULT 0,
    paper_type  VARCHAR(50),
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT       DEFAULT 0
);

-- 2.8 试卷-试题关联表 (paper_question) - 联合主键
CREATE TABLE IF NOT EXISTS paper_question (
    paper_id    BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    sort_order  INT    DEFAULT 0,
    PRIMARY KEY (paper_id, question_id)
);

-- ==================== 3. 作答与错题本模块 (2张表) ====================

-- 3.1 用户作答表 (user_answer)
CREATE TABLE IF NOT EXISTS user_answer (
    id              BIGINT        PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT        NOT NULL,
    paper_id        BIGINT,
    question_id     BIGINT,
    user_response   TEXT,
    revised_essay   TEXT,
    score_obtained  DECIMAL(4,1),
    error_reason    VARCHAR(255),
    answer_count    INT           DEFAULT 1,
    answer_time     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- 3.2 错题记录表 (mistake_record)
CREATE TABLE IF NOT EXISTS mistake_record (
    id              BIGINT        PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT        NOT NULL,
    question_id     BIGINT        NOT NULL,
    wrong_count     INT           DEFAULT 1,
    source          VARCHAR(100),
    last_wrong_time TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    exam_type       INT           DEFAULT 2,
    category        VARCHAR(50),
    user_answer     TEXT,
    correct_answer  TEXT,
    error_type      VARCHAR(100),
    created_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    deleted         TINYINT       DEFAULT 0
);

-- ============================================================
-- 以下3张表为前端现有功能依赖的附加表
-- （学习周计划/AI聊天历史/智能批改扩展明细，不影响核心E-R图）
-- ============================================================

-- 学习周计划表 (study_plan)
CREATE TABLE IF NOT EXISTS study_plan (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    week_day   TINYINT      NOT NULL,
    title      VARCHAR(100),
    content    VARCHAR(255),
    duration   INT,
    status     TINYINT      DEFAULT 0,
    plan_date  DATE,
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted    TINYINT      DEFAULT 0
);

-- AI聊天历史记录表 (ai_chat)
CREATE TABLE IF NOT EXISTS ai_chat (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id      BIGINT       NOT NULL,
    role         VARCHAR(10)  NOT NULL,
    content      TEXT         NOT NULL,
    message_type VARCHAR(20)  DEFAULT 'text',
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted      TINYINT      DEFAULT 0
);

-- 智能批改明细表 (correction_detail)
CREATE TABLE IF NOT EXISTS correction_detail (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_answer_id     BIGINT NOT NULL,
    error_marks        TEXT,
    dimensions         TEXT,
    suggestions        TEXT,
    corrected_content  TEXT,
    level_mark         VARCHAR(20),
    correction_type    VARCHAR(20),
    input_type         VARCHAR(20),
    created_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
