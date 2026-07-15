-- ============================================================
-- 四六级备考平台 - MySQL 终版 Schema + 方案A扩展表
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `correction_detail`;
DROP TABLE IF EXISTS `study_plan`;
DROP TABLE IF EXISTS `mistake_record`;
DROP TABLE IF EXISTS `user_answer`;
DROP TABLE IF EXISTS `paper_question`;
DROP TABLE IF EXISTS `exam_paper`;
DROP TABLE IF EXISTS `question_banked_cloze`;
DROP TABLE IF EXISTS `question_paragraph_matching`;
DROP TABLE IF EXISTS `question_careful_reading`;
DROP TABLE IF EXISTS `cloze_option_group`;
DROP TABLE IF EXISTS `reading_material`;
DROP TABLE IF EXISTS `question_listening`;
DROP TABLE IF EXISTS `question_translation`;
DROP TABLE IF EXISTS `question_essay`;
DROP TABLE IF EXISTS `exam_question`;
DROP TABLE IF EXISTS `ai_chat_history`;
DROP TABLE IF EXISTS `prep_plan`;
DROP TABLE IF EXISTS `user`;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 用户与备考
CREATE TABLE `user` (
    `id` BIGINT AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码密文',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE `prep_plan` (
    `id` BIGINT AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `exam_type` VARCHAR(50) NOT NULL,
    `user_target` INT NOT NULL,
    `exam_time` DATE NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    CONSTRAINT `fk_prep_plan_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备考计划表';

CREATE TABLE `ai_chat_history` (
    `id` BIGINT AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `user_question` TEXT NOT NULL,
    `ai_response` TEXT NOT NULL,
    `chat_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT fk_ai_chat_history_user FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI对话历史表';

-- 2. 试题与试卷
CREATE TABLE `exam_question` (
    `id` BIGINT AUTO_INCREMENT,
    `question_type` VARCHAR(50) NOT NULL,
    `full_score` DECIMAL(4,1) NOT NULL,
    `difficulty_coef` DECIMAL(3,2) DEFAULT NULL,
    `analysis_text` TEXT DEFAULT NULL,
    `standard_answer` TEXT DEFAULT NULL,
    `is_public` TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='试题主表';

CREATE TABLE `question_essay` (
    `question_id` BIGINT NOT NULL,
    `standard` TEXT DEFAULT NULL,
    `stem` TEXT NOT NULL,
    `essay_restrions` TEXT DEFAULT NULL,
    `ai_analysis` TEXT DEFAULT NULL,
    `theme` VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (`question_id`),
    CONSTRAINT `fk_essay_inherit` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `question_translation` (
    `question_id` BIGINT NOT NULL,
    `stem` TEXT NOT NULL,
    `theme` VARCHAR(100) DEFAULT NULL,
    `scoring_standard` TEXT DEFAULT NULL,
    PRIMARY KEY (`question_id`),
    CONSTRAINT `fk_translation_inherit` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `question_listening` (
    `question_id` BIGINT NOT NULL,
    `stem` TEXT DEFAULT NULL,
    `options` JSON NOT NULL,
    `points` VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (`question_id`),
    CONSTRAINT `fk_listening_inherit` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `reading_material` (
    `id` BIGINT AUTO_INCREMENT,
    `content` TEXT NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `cloze_option_group` (
    `id` BIGINT AUTO_INCREMENT,
    `options` JSON NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `question_careful_reading` (
    `question_id` BIGINT NOT NULL,
    `material_id` BIGINT NOT NULL,
    `stem` TEXT NOT NULL,
    `options` JSON NOT NULL,
    `test_point` VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (`question_id`),
    CONSTRAINT `fk_careful_inherit` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_careful_to_material` FOREIGN KEY (`material_id`) REFERENCES `reading_material` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `question_paragraph_matching` (
    `question_id` BIGINT NOT NULL,
    `material_id` BIGINT NOT NULL,
    `stem` TEXT NOT NULL,
    `test_point` VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (`question_id`),
    CONSTRAINT `fk_matching_inherit` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_matching_to_material` FOREIGN KEY (`material_id`) REFERENCES `reading_material` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `question_banked_cloze` (
    `question_id` BIGINT NOT NULL,
    `material_id` BIGINT NOT NULL,
    `option_group_id` BIGINT NOT NULL,
    `question_number` INT NOT NULL,
    PRIMARY KEY (`question_id`),
    CONSTRAINT `fk_cloze_inherit` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_cloze_to_material` FOREIGN KEY (`material_id`) REFERENCES `reading_material` (`id`) ON DELETE RESTRICT,
    CONSTRAINT `fk_cloze_to_group` FOREIGN KEY (`option_group_id`) REFERENCES `cloze_option_group` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `exam_paper` (
    `id` BIGINT AUTO_INCREMENT,
    `title` VARCHAR(150) NOT NULL,
    `is_cet4` TINYINT(1) NOT NULL DEFAULT 0,
    `paper_type` VARCHAR(50) NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `paper_question` (
    `paper_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `sort_order` INT NOT NULL DEFAULT 1,
    PRIMARY KEY (`paper_id`, `question_id`),
    CONSTRAINT `fk_pq_paper` FOREIGN KEY (`paper_id`) REFERENCES `exam_paper` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_pq_question` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. 作答与错题
CREATE TABLE `user_answer` (
    `id` BIGINT AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `paper_id` BIGINT DEFAULT NULL,
    `question_id` BIGINT DEFAULT NULL,
    `user_response` TEXT DEFAULT NULL,
    `revised_essay` TEXT DEFAULT NULL,
    `score_obtained` DECIMAL(4,1) DEFAULT 0.0,
    `error_reason` VARCHAR(255) DEFAULT NULL,
    `answer_count` INT NOT NULL DEFAULT 1,
    `answer_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_answer_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_answer_paper` FOREIGN KEY (`paper_id`) REFERENCES `exam_paper` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_answer_question` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `mistake_record` (
    `id` BIGINT AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `question_id` BIGINT NOT NULL,
    `wrong_count` INT NOT NULL DEFAULT 1,
    `source` VARCHAR(100) DEFAULT NULL,
    `last_wrong_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_mistake_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_mistake_question` FOREIGN KEY (`question_id`) REFERENCES `exam_question` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 方案A扩展：学习周计划
CREATE TABLE `study_plan` (
    `id` BIGINT AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `week_day` TINYINT NOT NULL,
    `title` VARCHAR(100) DEFAULT NULL,
    `content` VARCHAR(255) DEFAULT NULL,
    `duration` INT DEFAULT NULL,
    `status` TINYINT DEFAULT 0,
    `plan_date` DATE DEFAULT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_study_plan_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 方案A扩展：批改明细
CREATE TABLE `correction_detail` (
    `id` BIGINT AUTO_INCREMENT,
    `user_answer_id` BIGINT NOT NULL,
    `error_marks` TEXT DEFAULT NULL,
    `dimensions` TEXT DEFAULT NULL,
    `suggestions` TEXT DEFAULT NULL,
    `corrected_content` TEXT DEFAULT NULL,
    `level_mark` VARCHAR(20) DEFAULT NULL,
    `correction_type` VARCHAR(20) DEFAULT NULL,
    `input_type` VARCHAR(20) DEFAULT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_correction_answer` FOREIGN KEY (`user_answer_id`) REFERENCES `user_answer` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
