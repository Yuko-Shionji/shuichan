-- PostgreSQL + PostGIS 空间数据扩展脚本
-- 适用版本：PostgreSQL 14.0+, PostGIS 3.2+

-- 1. 安装PostGIS扩展（需要数据库超级用户权限）
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS postgis_topology;
CREATE EXTENSION IF NOT EXISTS fuzzystrmatch;
CREATE EXTENSION IF NOT EXISTS postgis_tiger_geocoder;

-- 2. 检查PostGIS版本
SELECT PostGIS_Version();

-- 3. 扩展现有养殖区域表，添加PostGIS几何字段
-- 注意：此脚本需要在现有数据库中执行

-- 3.1 为t_breeding_area表添加PostGIS几何字段
ALTER TABLE t_breeding_area 
ADD COLUMN area_geometry GEOMETRY(MultiPolygon, 4326);

-- 3.2 从现有的geometry文本字段导入空间数据
-- 假设现有geometry字段存储的是JSON格式的坐标数组，如：[[[118.0000, 24.0000], ...]]
UPDATE t_breeding_area
SET area_geometry = ST_GeomFromGeoJSON(
    CONCAT(
        '{"type": "MultiPolygon", "coordinates": ', 
        geometry, 
        ', "crs": {"type": "name", "properties": {"name": "EPSG:4326"}}}'
    )
) WHERE geometry IS NOT NULL;

-- 3.3 创建空间索引
CREATE INDEX idx_t_breeding_area_geometry ON t_breeding_area USING GIST (area_geometry);

-- 3.4 扩展禁养区域表，添加PostGIS几何字段
ALTER TABLE t_prohibited_area 
ADD COLUMN prohibited_geometry GEOMETRY(MultiPolygon, 4326);

-- 3.5 从现有的coordinates文本字段导入空间数据
UPDATE t_prohibited_area
SET prohibited_geometry = ST_GeomFromGeoJSON(
    CONCAT(
        '{"type": "MultiPolygon", "coordinates": ', 
        coordinates, 
        ', "crs": {"type": "name", "properties": {"name": "EPSG:4326"}}}'
    )
) WHERE coordinates IS NOT NULL;

-- 3.6 创建空间索引
CREATE INDEX idx_t_prohibited_area_geometry ON t_prohibited_area USING GIST (prohibited_geometry);

-- 4. 创建网箱信息表（新增）
CREATE TABLE IF NOT EXISTS t_cage (
    cage_id VARCHAR(50) PRIMARY KEY COMMENT '网箱ID（唯一标识）',
    area_id BIGINT NOT NULL COMMENT '所属养殖区ID',
    cage_code VARCHAR(50) NOT NULL UNIQUE COMMENT '网箱编码',
    cage_name VARCHAR(100) NOT NULL COMMENT '网箱名称',
    cage_position GEOMETRY(Point, 4326) NOT NULL COMMENT '网箱中心坐标（WGS84）',
    cage_radius DOUBLE PRECISION NOT NULL COMMENT '网箱半径（米）',
    cage_depth DOUBLE PRECISION NOT NULL COMMENT '网箱深度（米）',
    max_stock_capacity INTEGER NOT NULL COMMENT '最大养殖容量（尾）',
    current_stock_count INTEGER DEFAULT 0 COMMENT '当前养殖数量（尾）',
    fish_species VARCHAR(50) NOT NULL COMMENT '养殖品种',
    status INTEGER DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted INTEGER DEFAULT 0 COMMENT '是否删除（0：未删除，1：已删除）',
    FOREIGN KEY (area_id) REFERENCES t_breeding_area(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='网箱信息表';

-- 4.1 创建网箱位置空间索引
CREATE INDEX idx_t_cage_position ON t_cage USING GIST (cage_position);

-- 5. 创建空间数据视图，用于快速查询

-- 5.1 养殖区域与网箱联合视图
CREATE OR REPLACE VIEW v_aquaculture_spatial AS
SELECT 
    a.id AS area_id,
    a.area_code,
    a.area_name,
    a.area_type,
    a.area_geometry,
    a.area,
    c.cage_id,
    c.cage_code,
    c.cage_name,
    c.cage_position,
    c.cage_radius,
    c.fish_species
FROM t_breeding_area a
LEFT JOIN t_cage c ON a.id = c.area_id
WHERE a.deleted = 0 AND (c.deleted = 0 OR c.deleted IS NULL);

-- 5.2 违规养殖检测视图
CREATE OR REPLACE VIEW v_illegal_breeding_detection AS
SELECT 
    i.id,
    i.area_id,
    i.area_name,
    i.location,
    i.breeding_type,
    i.discovered_time,
    i.status,
    -- 使用PostGIS检查是否在禁养区内
    EXISTS (
        SELECT 1 FROM t_prohibited_area p
        WHERE p.deleted = 0 AND p.status = 1
        AND ST_Contains(
            p.prohibited_geometry,
            ST_GeomFromGeoJSON(i.location)
        )
    ) AS is_in_prohibited_area
FROM t_illegal_breeding i
WHERE i.deleted = 0;

-- 6. 空间查询示例

-- 6.1 查询指定区域内的所有网箱
-- SELECT * FROM t_cage 
-- WHERE ST_Within(cage_position, ST_GeomFromText('POLYGON((118 24, 118.1 24, 118.1 24.1, 118 24.1, 118 24))', 4326));

-- 6.2 查询距离指定点一定范围内的网箱
-- SELECT * FROM t_cage 
-- WHERE ST_DWithin(cage_position, ST_MakePoint(118.05, 24.05), 0.01) -- 约1公里范围

-- 6.3 查询与禁养区重叠的养殖区域
-- SELECT a.* FROM t_breeding_area a, t_prohibited_area p 
-- WHERE ST_Intersects(a.area_geometry, p.prohibited_geometry);

-- 7. 启用自动更新空间数据的触发器

-- 7.1 创建更新几何字段的函数
CREATE OR REPLACE FUNCTION update_area_geometry()
RETURNS TRIGGER AS $$
BEGIN
    -- 当geometry文本字段更新时，自动更新area_geometry几何字段
    IF NEW.geometry IS NOT NULL THEN
        NEW.area_geometry = ST_GeomFromGeoJSON(
            CONCAT(
                '{"type": "MultiPolygon", "coordinates": ', 
                NEW.geometry, 
                ', "crs": {"type": "name", "properties": {"name": "EPSG:4326"}}}'
            )
        );
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 7.2 为t_breeding_area表创建触发器
CREATE TRIGGER trg_update_area_geometry
BEFORE INSERT OR UPDATE ON t_breeding_area
FOR EACH ROW EXECUTE FUNCTION update_area_geometry();

-- 7.3 为t_prohibited_area表创建类似的触发器
CREATE OR REPLACE FUNCTION update_prohibited_geometry()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.coordinates IS NOT NULL THEN
        NEW.prohibited_geometry = ST_GeomFromGeoJSON(
            CONCAT(
                '{"type": "MultiPolygon", "coordinates": ', 
                NEW.coordinates, 
                ', "crs": {"type": "name", "properties": {"name": "EPSG:4326"}}}'
            )
        );
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_update_prohibited_geometry
BEFORE INSERT OR UPDATE ON t_prohibited_area
FOR EACH ROW EXECUTE FUNCTION update_prohibited_geometry();

-- 8. 创建空间数据权限控制

-- 8.1 创建空间数据只读角色
CREATE ROLE spatial_read_only WITH LOGIN PASSWORD 'spatial_read_only_pwd';
GRANT CONNECT ON DATABASE fjnd_aquaculture_industry TO spatial_read_only;
GRANT USAGE ON SCHEMA public TO spatial_read_only;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO spatial_read_only;

-- 8.2 创建空间数据读写角色
CREATE ROLE spatial_read_write WITH LOGIN PASSWORD 'spatial_read_write_pwd';
GRANT CONNECT ON DATABASE fjnd_aquaculture_industry TO spatial_read_write;
GRANT USAGE ON SCHEMA public TO spatial_read_write;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO spatial_read_write;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO spatial_read_write;

-- 9. 优化PostGIS性能设置

-- 9.1 增加共享内存（需要在postgresql.conf中设置）
-- shared_buffers = 4GB
-- work_mem = 64MB
-- maintenance_work_mem = 1GB
-- effective_cache_size = 12GB

-- 9.2 启用空间索引统计
ANALYZE t_breeding_area;
ANALYZE t_prohibited_area;
ANALYZE t_cage;

-- 10. 数据迁移完成后，建议执行的验证查询

-- 10.1 验证空间数据完整性
SELECT COUNT(*) FROM t_breeding_area WHERE area_geometry IS NULL AND geometry IS NOT NULL;
SELECT COUNT(*) FROM t_prohibited_area WHERE prohibited_geometry IS NULL AND coordinates IS NOT NULL;

-- 10.2 验证空间索引是否正常工作
EXPLAIN ANALYZE SELECT * FROM t_breeding_area WHERE ST_Area(area_geometry) > 1000000;
EXPLAIN ANALYZE SELECT * FROM t_cage WHERE ST_DWithin(cage_position, ST_MakePoint(118.05, 24.05), 0.01);

-- 10.3 验证触发器是否正常工作
-- INSERT INTO t_breeding_area (id, area_code, area_name, area_type, geometry, area) VALUES
-- (999, 'TEST001', '测试养殖区', 1, '[[[118.0000, 24.0000], [118.0100, 24.0000], [118.0100, 24.0100], [118.0000, 24.0100]]]', 10000);
-- SELECT area_geometry FROM t_breeding_area WHERE id = 999;

-- 11. 清理旧数据（可选，执行前请备份）
-- 注意：只有在确认新的PostGIS字段工作正常后才能执行
-- ALTER TABLE t_breeding_area DROP COLUMN geometry;
-- ALTER TABLE t_prohibited_area DROP COLUMN coordinates;
