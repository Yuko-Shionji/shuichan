CREATE DATABASE IF NOT EXISTS fjnd_aquaculture_industry CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fjnd_aquaculture_industry;

CREATE TABLE t_policy_docking (
    id BIGINT NOT NULL AUTO_INCREMENT,
    policy_title VARCHAR(255) NOT NULL,
    policy_type VARCHAR(50) NOT NULL,
    policy_number VARCHAR(255) NULL,
    publish_unit VARCHAR(100) NULL,
    publish_date DATE NULL,
    policy_content LONGTEXT NULL,
    attachment_url VARCHAR(500) NULL,
    applicable_object VARCHAR(255) NULL,
    status INT(11) NULL DEFAULT 0,
    valid_start_date DATE NULL,
    valid_end_date DATE NULL,
    view_count INT(11) NULL DEFAULT 0,
    collect_count INT(11) NULL DEFAULT 0,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(50) NULL,
    update_by VARCHAR(50) NULL,
    deleted INT(11) NULL DEFAULT 0,
    PRIMARY KEY (id)
);

CREATE TABLE t_policy_subscription (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id VARCHAR(50) NOT NULL,
    policy_type VARCHAR(50) NOT NULL,
    keywords VARCHAR(255) NULL,
    notification_method INT(11) NULL DEFAULT 1,
    status INT(11) NULL DEFAULT 1,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(50) NULL,
    update_by VARCHAR(50) NULL,
    deleted INT(11) NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE INDEX idx_user_policy_type (user_id, policy_type)
);

CREATE TABLE t_training_video (
    id BIGINT NOT NULL AUTO_INCREMENT,
    training_id BIGINT NOT NULL,
    video_title VARCHAR(255) NOT NULL,
    video_url VARCHAR(500) NOT NULL,
    video_duration INT(11) NULL DEFAULT 0,
    video_intro VARCHAR(500) NULL,
    sort_order INT(11) NULL DEFAULT 0,
    play_count INT(11) NULL DEFAULT 0,
    status INT(11) NULL DEFAULT 1,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(50) NULL,
    update_by VARCHAR(50) NULL,
    deleted INT(11) NULL DEFAULT 0,
    PRIMARY KEY (id)
);

CREATE TABLE t_training_progress (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id VARCHAR(50) NOT NULL,
    training_id BIGINT NOT NULL,
    video_id BIGINT NULL,
    watched_seconds INT(11) NULL DEFAULT 0,
    total_seconds INT(11) NULL DEFAULT 0,
    progress_percentage INT(11) NULL DEFAULT 0,
    completed INT(11) NULL DEFAULT 0,
    last_watch_time DATETIME NULL,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(50) NULL,
    update_by VARCHAR(50) NULL,
    deleted INT(11) NULL DEFAULT 0,
    PRIMARY KEY (id)
);

CREATE TABLE t_financial_insurance (
    id BIGINT NOT NULL AUTO_INCREMENT,
    insurance_name VARCHAR(255) NOT NULL,
    insurance_type VARCHAR(50) NOT NULL,
    insurance_company VARCHAR(100) NULL,
    coverage_amount DECIMAL(15,2) NULL DEFAULT 0.00,
    premium DECIMAL(10,2) NULL DEFAULT 0.00,
    insurance_period VARCHAR(50) NULL,
    status INT(11) NULL DEFAULT 1,
    view_count INT(11) NULL DEFAULT 0,
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(50) NULL,
    update_by VARCHAR(50) NULL,
    deleted INT(11) NULL DEFAULT 0,
    PRIMARY KEY (id)
);

INSERT INTO t_policy_docking (policy_title, policy_type, policy_number, publish_unit, publish_date, status) VALUES
('Aquaculture Industry Subsidy Policy', 'agriculture', 'NYZ[2026]001', 'Ministry of Agriculture', '2026-01-01', 1),
('Marine Fishery Resources Protection Regulations', 'fishery', 'HYZ[2026]002', 'Marine Fishery Bureau', '2026-01-05', 1),
('Aquaculture Pollution Prevention Measures', 'environment', 'HJZ[2026]003', 'Ministry of Environmental Protection', '2026-01-10', 1);

INSERT INTO t_training_video (training_id, video_title, video_url, video_duration, sort_order, status) VALUES
(1, 'Basic Aquaculture Knowledge', 'https://example.com/video1.mp4', 3600, 1, 1),
(1, 'Pond Culture Technology', 'https://example.com/video2.mp4', 4200, 2, 1),
(2, 'Common Fish Disease Identification', 'https://example.com/video3.mp4', 3000, 1, 1);
