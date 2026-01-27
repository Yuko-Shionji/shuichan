-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS fjnd_aquaculture_industry CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE fjnd_aquaculture_industry;

-- 创建基础实体表结构
CREATE TABLE IF NOT EXISTS t_policy_docking (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    policy_title VARCHAR(255) NOT NULL COMMENT '政策标题',
    policy_type VARCHAR(50) NOT NULL COMMENT '政策类型',
    policy_number VARCHAR(255) NULL COMMENT '政策文号',
    publish_unit VARCHAR(100) NULL COMMENT '发布单位',
    publish_date DATE NULL COMMENT '发布时间',
    policy_content LONGTEXT NULL COMMENT '政策内容',
    attachment_url VARCHAR(500) NULL COMMENT '政策附件URL',
    applicable_object VARCHAR(255) NULL COMMENT '适用对象',
    status INT(11) NULL DEFAULT 0 COMMENT '政策状态（0：未发布，1：已发布，2：已过期）',
    valid_start_date DATE NULL COMMENT '有效期开始时间',
    valid_end_date DATE NULL COMMENT '有效期结束时间',
    view_count INT(11) NULL DEFAULT 0 COMMENT '浏览量',
    collect_count INT(11) NULL DEFAULT 0 COMMENT '收藏量',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) NULL COMMENT '创建人',
    update_by VARCHAR(50) NULL COMMENT '更新人',
    deleted INT(11) NULL DEFAULT 0 COMMENT '是否删除（0：未删除，1：已删除）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='政策对接表';

-- 创建政策订阅表
CREATE TABLE IF NOT EXISTS t_policy_subscription (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id VARCHAR(50) NOT NULL COMMENT '用户ID',
    policy_type VARCHAR(50) NOT NULL COMMENT '政策类型',
    keywords VARCHAR(255) NULL COMMENT '订阅关键词',
    notification_method INT(11) NULL DEFAULT 1 COMMENT '通知方式（1：站内信，2：短信，3：邮件）',
    status INT(11) NULL DEFAULT 1 COMMENT '订阅状态（0：已取消，1：已订阅）',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) NULL COMMENT '创建人',
    update_by VARCHAR(50) NULL COMMENT '更新人',
    deleted INT(11) NULL DEFAULT 0 COMMENT '是否删除（0：未删除，1：已删除）',
    PRIMARY KEY (id),
    UNIQUE INDEX idx_user_policy_type (user_id, policy_type) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='政策订阅表';

-- 创建技术培训表
CREATE TABLE IF NOT EXISTS t_technical_training (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    training_title VARCHAR(255) NOT NULL COMMENT '培训标题',
    training_type VARCHAR(50) NOT NULL COMMENT '培训类型',
    training_level VARCHAR(20) NULL COMMENT '培训级别',
    training_org VARCHAR(100) NULL COMMENT '培训机构',
    start_date DATE NULL COMMENT '开始时间',
    end_date DATE NULL COMMENT '结束时间',
    training_fee DECIMAL(10,2) NULL DEFAULT 0.00 COMMENT '培训费用',
    training_location VARCHAR(255) NULL COMMENT '培训地点',
    training_intro LONGTEXT NULL COMMENT '培训简介',
    training_content LONGTEXT NULL COMMENT '培训内容',
    trainer VARCHAR(100) NULL COMMENT '培训讲师',
    max_participants INT(11) NULL DEFAULT 0 COMMENT '最大参与人数',
    current_participants INT(11) NULL DEFAULT 0 COMMENT '当前报名人数',
    status INT(11) NULL DEFAULT 0 COMMENT '培训状态（0：未开始，1：进行中，2：已结束）',
    view_count INT(11) NULL DEFAULT 0 COMMENT '浏览量',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) NULL COMMENT '创建人',
    update_by VARCHAR(50) NULL COMMENT '更新人',
    deleted INT(11) NULL DEFAULT 0 COMMENT '是否删除（0：未删除，1：已删除）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='技术培训表';

-- 创建培训视频表
CREATE TABLE IF NOT EXISTS t_training_video (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    training_id BIGINT NOT NULL COMMENT '所属培训ID',
    video_title VARCHAR(255) NOT NULL COMMENT '视频标题',
    video_url VARCHAR(500) NOT NULL COMMENT '视频URL',
    video_duration INT(11) NULL DEFAULT 0 COMMENT '视频时长（秒）',
    video_intro VARCHAR(500) NULL COMMENT '视频简介',
    sort_order INT(11) NULL DEFAULT 0 COMMENT '排序顺序',
    play_count INT(11) NULL DEFAULT 0 COMMENT '播放次数',
    status INT(11) NULL DEFAULT 1 COMMENT '视频状态（0：禁用，1：启用）',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) NULL COMMENT '创建人',
    update_by VARCHAR(50) NULL COMMENT '更新人',
    deleted INT(11) NULL DEFAULT 0 COMMENT '是否删除（0：未删除，1：已删除）',
    PRIMARY KEY (id),
    INDEX idx_training_id (training_id) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='培训视频表';

-- 创建培训学习进度表
CREATE TABLE IF NOT EXISTS t_training_progress (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id VARCHAR(50) NOT NULL COMMENT '用户ID',
    training_id BIGINT NOT NULL COMMENT '培训ID',
    video_id BIGINT NULL COMMENT '视频ID',
    watched_seconds INT(11) NULL DEFAULT 0 COMMENT '已观看时长（秒）',
    total_seconds INT(11) NULL DEFAULT 0 COMMENT '总时长（秒）',
    progress_percentage INT(11) NULL DEFAULT 0 COMMENT '学习进度百分比',
    completed INT(11) NULL DEFAULT 0 COMMENT '是否完成（0：未完成，1：已完成）',
    last_watch_time DATETIME NULL COMMENT '最后观看时间',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) NULL COMMENT '创建人',
    update_by VARCHAR(50) NULL COMMENT '更新人',
    deleted INT(11) NULL DEFAULT 0 COMMENT '是否删除（0：未删除，1：已删除）',
    PRIMARY KEY (id),
    UNIQUE INDEX idx_user_training_video (user_id, training_id, video_id) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='培训学习进度表';

-- 创建金融保险表
CREATE TABLE IF NOT EXISTS t_financial_insurance (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    insurance_name VARCHAR(255) NOT NULL COMMENT '保险名称',
    insurance_type VARCHAR(50) NOT NULL COMMENT '保险类型',
    insurance_company VARCHAR(100) NULL COMMENT '保险公司',
    coverage_amount DECIMAL(15,2) NULL DEFAULT 0.00 COMMENT '保额',
    premium DECIMAL(10,2) NULL DEFAULT 0.00 COMMENT '保费',
    insurance_period VARCHAR(50) NULL COMMENT '保险期限',
    insurance_scope LONGTEXT NULL COMMENT '保险范围',
    insurance_conditions LONGTEXT NULL COMMENT '投保条件',
    claim_process LONGTEXT NULL COMMENT '理赔流程',
    contact_info VARCHAR(255) NULL COMMENT '联系方式',
    status INT(11) NULL DEFAULT 1 COMMENT '状态（0：下架，1：上架）',
    view_count INT(11) NULL DEFAULT 0 COMMENT '浏览量',
    create_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) NULL COMMENT '创建人',
    update_by VARCHAR(50) NULL COMMENT '更新人',
    deleted INT(11) NULL DEFAULT 0 COMMENT '是否删除（0：未删除，1：已删除）',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='金融保险表';

-- 插入一些测试数据
-- 插入政策对接测试数据
INSERT INTO t_policy_docking (policy_title, policy_type, policy_number, publish_unit, publish_date, policy_content, status) VALUES
('水产养殖产业补贴政策', 'agriculture', '农渔字[2026]001号', '农业农村部', '2026-01-01', '为促进水产养殖产业发展，特制定本补贴政策...', 1),
('海洋渔业资源保护条例', 'fishery', '海渔字[2026]002号', '海洋渔业局', '2026-01-05', '为保护海洋渔业资源，规范捕捞行为...', 1),
('水产养殖污染防治办法', 'environment', '环渔字[2026]003号', '环境保护部', '2026-01-10', '为防治水产养殖污染，保护水环境...', 1);

-- 插入技术培训测试数据
INSERT INTO t_technical_training (training_title, training_type, training_org, start_date, end_date, status) VALUES
('现代水产养殖技术培训', 'aquaculture', '水产研究所', '2026-02-01', '2026-02-05', 0),
('渔业病害防治培训', 'disease', '渔业技术推广站', '2026-02-10', '2026-02-12', 0),
('水产养殖尾水处理技术', 'environment', '环境科学研究院', '2026-02-15', '2026-02-18', 0);

-- 插入培训视频测试数据
INSERT INTO t_training_video (training_id, video_title, video_url, video_duration, sort_order, status) VALUES
(1, '水产养殖基础知识', 'https://example.com/video1.mp4', 3600, 1, 1),
(1, '池塘养殖技术', 'https://example.com/video2.mp4', 4200, 2, 1),
(1, '水产饲料配制', 'https://example.com/video3.mp4', 3900, 3, 1),
(2, '常见鱼病识别', 'https://example.com/video4.mp4', 3000, 1, 1),
(2, '鱼病防治药物使用', 'https://example.com/video5.mp4', 3300, 2, 1);

-- 插入金融保险测试数据
INSERT INTO t_financial_insurance (insurance_name, insurance_type, insurance_company, coverage_amount, premium, insurance_period) VALUES
('水产养殖自然灾害保险', 'aquaculture', '中国人民保险公司', 1000000.00, 5000.00, '1年'),
('渔业船舶保险', 'shipping', '中国平安保险公司', 500000.00, 3000.00, '1年'),
('水产养殖责任保险', 'liability', '太平洋保险公司', 800000.00, 4000.00, '1年');
