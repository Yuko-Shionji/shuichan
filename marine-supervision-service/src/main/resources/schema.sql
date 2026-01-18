-- 创建用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    role INTEGER NOT NULL DEFAULT 0,
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建养殖品种表
CREATE TABLE IF NOT EXISTS t_breeding_breed (
    id BIGINT PRIMARY KEY,
    breed_code VARCHAR(50) NOT NULL UNIQUE,
    breed_name VARCHAR(100) NOT NULL,
    breed_type VARCHAR(50),
    description TEXT,
    growth_cycle INTEGER,
    suitable_temperature VARCHAR(100),
    suitable_salinity VARCHAR(100),
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建养殖区域表
CREATE TABLE IF NOT EXISTS t_breeding_area (
    id BIGINT PRIMARY KEY,
    area_code VARCHAR(50) NOT NULL UNIQUE,
    area_name VARCHAR(100) NOT NULL,
    area_type INTEGER NOT NULL DEFAULT 1,
    geometry TEXT,
    area DOUBLE NOT NULL,
    max_density INTEGER,
    responsible_person VARCHAR(100),
    phone VARCHAR(20),
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建环境因素表
CREATE TABLE IF NOT EXISTS t_environmental_factor (
    id BIGINT PRIMARY KEY,
    area_id BIGINT NOT NULL,
    monitor_time TIMESTAMP NOT NULL,
    water_temperature DOUBLE,
    dissolved_oxygen DOUBLE,
    ph_value DOUBLE,
    salinity DOUBLE,
    ammonia_nitrogen DOUBLE,
    nitrite_nitrogen DOUBLE,
    density_influence_coefficient DOUBLE,
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建养殖密度标准表
CREATE TABLE IF NOT EXISTS t_breed_density_standard (
    id BIGINT PRIMARY KEY,
    breed_type VARCHAR(50) NOT NULL,
    breed_name VARCHAR(100) NOT NULL,
    growth_stage INTEGER NOT NULL,
    min_density DOUBLE NOT NULL,
    max_density DOUBLE NOT NULL,
    optimal_density DOUBLE,
    description TEXT,
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建养殖密度表
CREATE TABLE IF NOT EXISTS t_breeding_density (
    id BIGINT PRIMARY KEY,
    area_id BIGINT NOT NULL,
    breed_type VARCHAR(50) NOT NULL,
    current_count INTEGER NOT NULL,
    density DOUBLE NOT NULL,
    monitor_time TIMESTAMP NOT NULL,
    device_id VARCHAR(100),
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建报警表
CREATE TABLE IF NOT EXISTS t_alarm (
    id BIGINT PRIMARY KEY,
    area_id BIGINT NOT NULL,
    area_name VARCHAR(100) NOT NULL,
    alarm_type INTEGER NOT NULL,
    alarm_level INTEGER NOT NULL,
    current_density DOUBLE NOT NULL,
    max_allowed_density DOUBLE NOT NULL,
    alarm_description TEXT,
    alarm_time TIMESTAMP NOT NULL,
    status INTEGER NOT NULL DEFAULT 0,
    handler VARCHAR(50),
    handle_time TIMESTAMP,
    handle_remark TEXT
);

-- 创建养殖设施表
CREATE TABLE IF NOT EXISTS t_breeding_facility (
    id BIGINT PRIMARY KEY,
    facility_code VARCHAR(50) NOT NULL UNIQUE,
    facility_name VARCHAR(100) NOT NULL,
    facility_type VARCHAR(50),
    area_id BIGINT NOT NULL,
    location TEXT,
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建禁养区域表
CREATE TABLE IF NOT EXISTS t_prohibited_area (
    id BIGINT PRIMARY KEY,
    area_code VARCHAR(50) NOT NULL UNIQUE,
    area_name VARCHAR(100) NOT NULL,
    area_type VARCHAR(50),
    area DOUBLE NOT NULL,
    coordinates TEXT,
    reason TEXT,
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 创建非法养殖表
CREATE TABLE IF NOT EXISTS t_illegal_breeding (
    id BIGINT PRIMARY KEY,
    area_id BIGINT NOT NULL,
    area_name VARCHAR(100) NOT NULL,
    location TEXT,
    breeding_type VARCHAR(50),
    discovered_time TIMESTAMP NOT NULL,
    status INTEGER NOT NULL DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_by VARCHAR(50),
    update_by VARCHAR(50),
    deleted INTEGER DEFAULT 0
);

-- 插入管理员用户（如果不存在）
MERGE INTO t_user (id, username, password, real_name, email, phone, role) 
KEY (id) 
VALUES (1, 'admin', 'admin123', '系统管理员', 'admin@example.com', '13800138000', 1);

-- 插入养殖品种数据
MERGE INTO t_breeding_breed (id, breed_code, breed_name, breed_type, growth_cycle, suitable_temperature, suitable_salinity, description) VALUES
(1, 'B001', '南美白对虾', '虾类', 90, '25-30', '25-35', '南美白对虾是一种广盐性虾类，生长速度快，抗病能力强，是目前世界上养殖产量最高的虾类之一。'),
(2, 'B002', '石斑鱼', '鱼类', 365, '22-28', '25-35', '石斑鱼是一种珍贵的海水鱼类，肉质鲜美，营养丰富，具有很高的经济价值。'),
(3, 'B003', '海带', '藻类', 120, '10-15', '25-35', '海带是一种大型海藻，富含碘、钙等营养物质，是重要的海洋经济作物。'),
(4, 'B004', '中国对虾', '虾类', 150, '22-26', '25-32', '中国对虾是中国沿海地区的传统养殖品种，肉质鲜美。'),
(5, 'B005', '鲍鱼', '贝类', 365, '18-22', '28-32', '鲍鱼是一种珍贵的海产品，具有很高的营养价值和经济价值。'),
(6, 'B006', '牡蛎', '贝类', 180, '15-20', '25-35', '牡蛎是世界上产量最大的海水养殖贝类之一，富含锌等营养物质。'),
(7, 'B007', '鲈鱼', '鱼类', 240, '20-24', '25-32', '鲈鱼是一种重要的海水养殖鱼类，生长速度快，肉质鲜美。'),
(8, 'B008', '紫菜', '藻类', 90, '18-22', '25-35', '紫菜是一种广泛种植的食用藻类，富含蛋白质和维生素。'),
(9, 'B009', '文蛤', '贝类', 120, '16-20', '25-30', '文蛤是一种常见的海水养殖贝类，味道鲜美。'),
(10, 'B010', '黑鲷', '鱼类', 365, '20-28', '25-32', '黑鲷是一种重要的海水养殖鱼类，适应性强。');

-- 插入养殖区域数据
MERGE INTO t_breeding_area (id, area_code, area_name, area_type, geometry, area, max_density, responsible_person, phone) VALUES
(1, 'A001', '养殖区1号', 1, '[[118.0000, 24.0000], [118.0100, 24.0000], [118.0100, 24.0100], [118.0000, 24.0100]]', 10.5, 200, '张三', '13800138000'),
(2, 'A002', '养殖区2号', 1, '[[118.0200, 24.0000], [118.0300, 24.0000], [118.0300, 24.0100], [118.0200, 24.0100]]', 5.8, 150, '李四', '13800138001'),
(3, 'A003', '养殖区3号', 1, '[[118.0000, 24.0200], [118.0100, 24.0200], [118.0100, 24.0300], [118.0000, 24.0300]]', 15.2, 250, '王五', '13800138002'),
(4, 'A004', '养殖区4号', 1, '[[118.0200, 24.0200], [118.0300, 24.0200], [118.0300, 24.0300], [118.0200, 24.0300]]', 8.7, 180, '赵六', '13800138003'),
(5, 'A005', '养殖区5号', 2, '[[118.0400, 24.0000], [118.0500, 24.0000], [118.0500, 24.0100], [118.0400, 24.0100]]', 12.3, 220, '孙七', '13800138004'),
(6, 'A006', '养殖区6号', 2, '[[118.0400, 24.0200], [118.0500, 24.0200], [118.0500, 24.0300], [118.0400, 24.0300]]', 6.5, 160, '周八', '13800138005'),
(7, 'A007', '养殖区7号', 3, '[[118.0600, 24.0000], [118.0700, 24.0000], [118.0700, 24.0100], [118.0600, 24.0100]]', 20.1, 300, '吴九', '13800138006'),
(8, 'A008', '养殖区8号', 3, '[[118.0600, 24.0200], [118.0700, 24.0200], [118.0700, 24.0300], [118.0600, 24.0300]]', 14.8, 240, '郑十', '13800138007');

-- 插入养殖密度标准数据
MERGE INTO t_breed_density_standard (id, breed_type, breed_name, growth_stage, min_density, max_density, optimal_density, description, status) VALUES
(1, '虾类', '南美白对虾', 1, 50.0, 100.0, 75.0, '南美白对虾幼苗期密度标准', 1),
(2, '虾类', '南美白对虾', 2, 100.0, 200.0, 150.0, '南美白对虾成长期密度标准', 1),
(3, '虾类', '南美白对虾', 3, 150.0, 250.0, 200.0, '南美白对虾成熟期密度标准', 1),
(4, '鱼类', '石斑鱼', 1, 10.0, 20.0, 15.0, '石斑鱼幼苗期密度标准', 1),
(5, '鱼类', '石斑鱼', 2, 20.0, 30.0, 25.0, '石斑鱼成长期密度标准', 1),
(6, '鱼类', '石斑鱼', 3, 25.0, 35.0, 30.0, '石斑鱼成熟期密度标准', 1),
(7, '藻类', '海带', 1, 5.0, 15.0, 10.0, '海带幼苗期密度标准', 1),
(8, '藻类', '海带', 2, 15.0, 25.0, 20.0, '海带成长期密度标准', 1),
(9, '藻类', '海带', 3, 20.0, 30.0, 25.0, '海带成熟期密度标准', 1),
(10, '贝类', '鲍鱼', 1, 2.0, 5.0, 3.5, '鲍鱼幼苗期密度标准', 1),
(11, '贝类', '鲍鱼', 2, 5.0, 8.0, 6.5, '鲍鱼成长期密度标准', 1),
(12, '贝类', '鲍鱼', 3, 8.0, 12.0, 10.0, '鲍鱼成熟期密度标准', 1),
(13, '贝类', '牡蛎', 1, 5.0, 15.0, 10.0, '牡蛎幼苗期密度标准', 1),
(14, '贝类', '牡蛎', 2, 15.0, 25.0, 20.0, '牡蛎成长期密度标准', 1),
(15, '贝类', '牡蛎', 3, 20.0, 30.0, 25.0, '牡蛎成熟期密度标准', 1),
(16, '鱼类', '鲈鱼', 1, 8.0, 15.0, 12.0, '鲈鱼幼苗期密度标准', 1),
(17, '鱼类', '鲈鱼', 2, 15.0, 25.0, 20.0, '鲈鱼成长期密度标准', 1),
(18, '鱼类', '鲈鱼', 3, 20.0, 30.0, 25.0, '鲈鱼成熟期密度标准', 1),
(19, '藻类', '紫菜', 1, 10.0, 20.0, 15.0, '紫菜幼苗期密度标准', 1),
(20, '藻类', '紫菜', 2, 15.0, 25.0, 20.0, '紫菜成长期密度标准', 1),
(21, '藻类', '紫菜', 3, 20.0, 30.0, 25.0, '紫菜成熟期密度标准', 1),
(22, '贝类', '文蛤', 1, 10.0, 20.0, 15.0, '文蛤幼苗期密度标准', 1),
(23, '贝类', '文蛤', 2, 15.0, 25.0, 20.0, '文蛤成长期密度标准', 1),
(24, '贝类', '文蛤', 3, 20.0, 30.0, 25.0, '文蛤成熟期密度标准', 1),
(25, '鱼类', '黑鲷', 1, 5.0, 15.0, 10.0, '黑鲷幼苗期密度标准', 1),
(26, '鱼类', '黑鲷', 2, 10.0, 20.0, 15.0, '黑鲷成长期密度标准', 1),
(27, '鱼类', '黑鲷', 3, 15.0, 25.0, 20.0, '黑鲷成熟期密度标准', 1);

-- 插入养殖密度数据
MERGE INTO t_breeding_density (id, area_id, breed_type, current_count, density, monitor_time, device_id) VALUES
(1, 1, '虾类', 8000, 76.19, CURRENT_TIMESTAMP, 'DEV001'),
(2, 2, '鱼类', 120, 20.69, CURRENT_TIMESTAMP, 'DEV002'),
(3, 3, '藻类', 200, 13.16, CURRENT_TIMESTAMP, 'DEV003'),
(4, 4, '虾类', 6000, 68.97, CURRENT_TIMESTAMP, 'DEV004'),
(5, 5, '贝类', 150, 12.19, CURRENT_TIMESTAMP, 'DEV005'),
(6, 6, '贝类', 80, 12.31, CURRENT_TIMESTAMP, 'DEV006'),
(7, 7, '藻类', 500, 24.88, CURRENT_TIMESTAMP, 'DEV007'),
(8, 8, '鱼类', 300, 20.27, CURRENT_TIMESTAMP, 'DEV008');
