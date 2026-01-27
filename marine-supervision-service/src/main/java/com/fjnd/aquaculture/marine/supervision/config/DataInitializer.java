package com.fjnd.aquaculture.marine.supervision.config;

import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingBreed;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingDensity;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingDensityHistory;
import com.fjnd.aquaculture.marine.supervision.entity.BreedDensityStandard;
import com.fjnd.aquaculture.marine.supervision.entity.EnvironmentalFactor;
import com.fjnd.aquaculture.marine.supervision.entity.IllegalBreeding;
import com.fjnd.aquaculture.marine.supervision.entity.User;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingAreaMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingDensityMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingDensityHistoryMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedDensityStandardMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.EnvironmentalFactorMapper;
import com.fjnd.aquaculture.marine.supervision.service.IllegalBreedingService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据初始化配置类
 */
@Configuration
public class DataInitializer implements InitializingBean {

    @Autowired
    private IllegalBreedingService illegalBreedingService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private BreedingAreaMapper breedingAreaMapper;

    @Autowired
    private BreedingDensityMapper breedingDensityMapper;

    @Autowired
    private BreedingDensityHistoryMapper breedingDensityHistoryMapper;

    @Autowired
    private BreedDensityStandardMapper breedDensityStandardMapper;

    @Autowired
    private EnvironmentalFactorMapper environmentalFactorMapper;

    @Override
    public void afterPropertiesSet() throws Exception {
        // 初始化表结构和测试数据
        initDatabase();
    }

    /**
     * 初始化数据库（创建表结构和测试数据）
     */
    private void initDatabase() {
        try {
            // 创建所有表结构
            createTables();
            
            // 插入基础测试数据
            insertTestData();
            insertBreedingBreedTestData();
            insertBreedingAreaTestData();
            insertBreedDensityStandardTestData();
            insertBreedingDensityTestData();
            insertEnvironmentalFactorTestData();
            insertBreedingDensityHistoryTestData();
            
            // 执行养殖密度数据扩展
            expandBreedingDensityData();
            
            System.out.println("数据初始化和扩展完成");
        } catch (Exception e) {
            System.err.println("数据初始化失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 创建所有必要的表结构
     */
    private void createTables() {
        // 创建用户表
        String createUserTableSQL = "CREATE TABLE IF NOT EXISTS t_user (" +
                "id BIGINT PRIMARY KEY, " +
                "username VARCHAR(50), " +
                "password VARCHAR(100), " +
                "real_name VARCHAR(50), " +
                "phone VARCHAR(20), " +
                "email VARCHAR(100), " +
                "role INT, " +
                "status INT DEFAULT 1, " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createUserTableSQL);

        // 创建养殖品种表
        String createBreedingBreedTableSQL = "CREATE TABLE IF NOT EXISTS t_breeding_breed (" +
                "id BIGINT PRIMARY KEY, " +
                "breed_code VARCHAR(50), " +
                "breed_name VARCHAR(100), " +
                "breed_type VARCHAR(50), " +
                "description VARCHAR(255), " +
                "growth_cycle INT, " +
                "suitable_temperature VARCHAR(50), " +
                "suitable_salinity VARCHAR(50), " +
                "status INT DEFAULT 1, " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createBreedingBreedTableSQL);

        // 创建违规养殖表
        String dropIllegalBreedingTableSQL = "DROP TABLE IF EXISTS t_illegal_breeding;";
        jdbcTemplate.execute(dropIllegalBreedingTableSQL);
        
        String createIllegalBreedingTableSQL = "CREATE TABLE t_illegal_breeding (" +
                "id BIGINT PRIMARY KEY, " +
                "illegal_no VARCHAR(50), " +
                "illegal_type INT, " +
                "geometry VARCHAR(100), " +
                "illegal_area DOUBLE, " +
                "severity_level INT, " +
                "discovery_time TIMESTAMP, " +
                "discovery_method INT, " +
                "handle_status INT, " +
                "handle_result VARCHAR(255), " +
                "handle_time TIMESTAMP, " +
                "handler VARCHAR(50), " +
                "remark VARCHAR(255), " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createIllegalBreedingTableSQL);

        // 创建养殖区域表
        String createBreedingAreaTableSQL = "CREATE TABLE IF NOT EXISTS t_breeding_area (" +
                "id BIGINT PRIMARY KEY, " +
                "area_name VARCHAR(100), " +
                "area_code VARCHAR(50), " +
                "area_type INT, " +
                "geometry VARCHAR(100), " +
                "area DOUBLE, " +
                "max_density INT, " +
                "responsible_person VARCHAR(50), " +
                "phone VARCHAR(20), " +
                "status INT DEFAULT 1, " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createBreedingAreaTableSQL);

        // 创建实时养殖密度表
        String createBreedingDensityTableSQL = "CREATE TABLE IF NOT EXISTS t_breeding_density (" +
                "id BIGINT PRIMARY KEY, " +
                "area_id BIGINT, " +
                "breed_type VARCHAR(50), " +
                "current_count INT, " +
                "density DOUBLE, " +
                "monitor_time TIMESTAMP, " +
                "device_id VARCHAR(50), " +
                "status INT DEFAULT 1, " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createBreedingDensityTableSQL);

        // 创建养殖密度历史表
        String createBreedingDensityHistoryTableSQL = "CREATE TABLE IF NOT EXISTS t_breeding_density_history (" +
                "id BIGINT PRIMARY KEY, " +
                "area_id BIGINT, " +
                "breed_type VARCHAR(50), " +
                "density DOUBLE, " +
                "record_time TIMESTAMP, " +
                "data_type INT, " +
                "remark VARCHAR(255), " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createBreedingDensityHistoryTableSQL);

        // 创建养殖品种密度标准表
        String createBreedDensityStandardTableSQL = "CREATE TABLE IF NOT EXISTS t_breed_density_standard (" +
                "id BIGINT PRIMARY KEY, " +
                "breed_type VARCHAR(50), " +
                "breed_name VARCHAR(50), " +
                "growth_stage INT, " +
                "min_density DOUBLE, " +
                "max_density DOUBLE, " +
                "optimal_density DOUBLE, " +
                "description VARCHAR(255), " +
                "status INT DEFAULT 1, " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createBreedDensityStandardTableSQL);

        // 创建环境因素表
        String createEnvironmentalFactorTableSQL = "CREATE TABLE IF NOT EXISTS t_environmental_factor (" +
                "id BIGINT PRIMARY KEY, " +
                "area_id BIGINT, " +
                "monitor_time TIMESTAMP, " +
                "water_temperature DOUBLE, " +
                "dissolved_oxygen DOUBLE, " +
                "ph_value DOUBLE, " +
                "salinity DOUBLE, " +
                "ammonia_nitrogen DOUBLE, " +
                "nitrite_nitrogen DOUBLE, " +
                "density_influence_coefficient DOUBLE, " +
                "status INT DEFAULT 1, " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP, " +
                "create_by VARCHAR(50), " +
                "update_by VARCHAR(50), " +
                "deleted INT DEFAULT 0" +
                ");";
        jdbcTemplate.execute(createEnvironmentalFactorTableSQL);

        System.out.println("所有表结构创建成功");
    }

    /**
     * 插入违规养殖测试数据
     */
    private void insertTestData() {
        // 插入admin用户数据
        LocalDateTime now = LocalDateTime.now();
        User adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setPassword("123456"); // 实际项目中应使用密码加密
        adminUser.setRealName("系统管理员");
        adminUser.setPhone("13800138000");
        adminUser.setEmail("admin@example.com");
        adminUser.setRole(1); // 管理员角色
        adminUser.setStatus(1); // 启用状态
        adminUser.setCreateTime(now);
        adminUser.setUpdateTime(now);
        adminUser.setCreateBy("system");
        adminUser.setUpdateBy("system");
        adminUser.setDeleted(0);
        
        // 检查管理员用户是否已存在
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_user WHERE id = ?", Integer.class, adminUser.getId());
        if (count == 0) {
            jdbcTemplate.update(
                    "INSERT INTO t_user (id, username, password, real_name, phone, email, role, status, create_time, update_time, create_by, update_by, deleted) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    adminUser.getId(), adminUser.getUsername(), adminUser.getPassword(), adminUser.getRealName(),
                    adminUser.getPhone(), adminUser.getEmail(), adminUser.getRole(), adminUser.getStatus(),
                    adminUser.getCreateTime(), adminUser.getUpdateTime(), adminUser.getCreateBy(),
                    adminUser.getUpdateBy(), adminUser.getDeleted()
            );
            System.out.println("已成功插入管理员用户数据");
        } else {
            System.out.println("管理员用户数据已存在，跳过插入");
        }

        List<IllegalBreeding> testDataList = new ArrayList<>();

        // 创建禁养区养殖数据
        IllegalBreeding data1 = new IllegalBreeding();
        data1.setId(1L);
        data1.setIllegalNo("ILLEGAL-20260114001");
        data1.setIllegalType(1); // 禁养区养殖
        data1.setGeometry("POINT(119.6889 26.6409)");
        data1.setIllegalArea(1500.0);
        data1.setSeverityLevel(2); // 一般
        data1.setDiscoveryTime(LocalDateTime.now().minusDays(2));
        data1.setDiscoveryMethod(1); // 卫星影像
        data1.setHandleStatus(0); // 未处理
        data1.setCreateTime(LocalDateTime.now().minusDays(2));
        data1.setUpdateTime(LocalDateTime.now().minusDays(2));
        testDataList.add(data1);

        // 创建密度超限数据
        IllegalBreeding data2 = new IllegalBreeding();
        data2.setId(2L);
        data2.setIllegalNo("ILLEGAL-20260114002");
        data2.setIllegalType(2); // 密度超限
        data2.setGeometry("POINT(119.7023 26.6512)");
        data2.setIllegalArea(800.0);
        data2.setSeverityLevel(1); // 轻微
        data2.setDiscoveryTime(LocalDateTime.now().minusDays(1));
        data2.setDiscoveryMethod(2); // 无人机航拍
        data2.setHandleStatus(0); // 未处理
        data2.setCreateTime(LocalDateTime.now().minusDays(1));
        data2.setUpdateTime(LocalDateTime.now().minusDays(1));
        testDataList.add(data2);

        // 创建未批先养数据
        IllegalBreeding data3 = new IllegalBreeding();
        data3.setId(3L);
        data3.setIllegalNo("ILLEGAL-20260114003");
        data3.setIllegalType(3); // 未批先养
        data3.setGeometry("POINT(119.6956 26.6387)");
        data3.setIllegalArea(2000.0);
        data3.setSeverityLevel(3); // 严重
        data3.setDiscoveryTime(LocalDateTime.now().minusHours(6));
        data3.setDiscoveryMethod(3); // 人工巡查
        data3.setHandleStatus(1); // 处理中
        data3.setCreateTime(LocalDateTime.now().minusHours(6));
        data3.setUpdateTime(LocalDateTime.now().minusHours(5));
        data3.setHandleResult("已派执法人员前往现场处理");
        testDataList.add(data3);

        // 创建其他违规数据
        IllegalBreeding data4 = new IllegalBreeding();
        data4.setId(4L);
        data4.setIllegalNo("ILLEGAL-20260114004");
        data4.setIllegalType(4); // 其他
        data4.setGeometry("POINT(119.7152 26.6458)");
        data4.setIllegalArea(600.0);
        data4.setSeverityLevel(1); // 轻微
        data4.setDiscoveryTime(LocalDateTime.now().minusHours(3));
        data4.setDiscoveryMethod(4); // 群众举报
        data4.setHandleStatus(2); // 已处理
        data4.setCreateTime(LocalDateTime.now().minusHours(3));
        data4.setUpdateTime(LocalDateTime.now().minusHours(2));
        data4.setHandleResult("已责令整改并罚款");
        data4.setHandleTime(LocalDateTime.now().minusHours(2));
        data4.setHandler("执法人员张三");
        testDataList.add(data4);

        // 密度超限数据（用于密度预警测试）
        IllegalBreeding data5 = new IllegalBreeding();
        data5.setId(5L);
        data5.setIllegalNo("ILLEGAL-20260114005");
        data5.setIllegalType(2); // 密度超限
        data5.setGeometry("POINT(119.6821 26.6503)");
        data5.setIllegalArea(1200.0);
        data5.setSeverityLevel(2); // 一般
        data5.setDiscoveryTime(LocalDateTime.now().minusHours(8));
        data5.setDiscoveryMethod(1); // 卫星影像
        data5.setHandleStatus(0); // 未处理
        data5.setCreateTime(LocalDateTime.now().minusHours(8));
        data5.setUpdateTime(LocalDateTime.now().minusHours(8));
        testDataList.add(data5);

        // 检查并插入违规养殖测试数据
        List<IllegalBreeding> newDataList = new ArrayList<>();
        for (IllegalBreeding data : testDataList) {
            // 检查数据是否已存在
            count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_illegal_breeding WHERE id = ?", Integer.class, data.getId());
            if (count == 0) {
                newDataList.add(data);
            }
        }
        
        if (!newDataList.isEmpty()) {
            illegalBreedingService.saveBatch(newDataList);
            System.out.println("已成功插入违规养殖测试数据：" + newDataList.size() + "条");
        } else {
            System.out.println("违规养殖测试数据已存在，跳过插入");
        }
    }

    /**
     * 插入养殖品种测试数据
     */
    private void insertBreedingBreedTestData() {
        List<BreedingBreed> breedList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // 大黄鱼
        BreedingBreed breed1 = new BreedingBreed();
        breed1.setId(1L);
        breed1.setBreedCode("B001");
        breed1.setBreedName("大黄鱼");
        breed1.setBreedType("fish");
        breed1.setDescription("中国传统四大海产之一，经济价值高");
        breed1.setGrowthCycle(365);
        breed1.setSuitableTemperature("18-28℃");
        breed1.setSuitableSalinity("25-32‰");
        breed1.setStatus(1);
        breed1.setCreateTime(now);
        breed1.setUpdateTime(now);
        breed1.setCreateBy("system");
        breed1.setUpdateBy("system");
        breed1.setDeleted(0);
        breedList.add(breed1);

        // 鲍鱼
        BreedingBreed breed2 = new BreedingBreed();
        breed2.setId(2L);
        breed2.setBreedCode("B002");
        breed2.setBreedName("鲍鱼");
        breed2.setBreedType("shellfish");
        breed2.setDescription("珍贵海产品，被誉为\"海珍品之冠\"");
        breed2.setGrowthCycle(730);
        breed2.setSuitableTemperature("15-23℃");
        breed2.setSuitableSalinity("28-35‰");
        breed2.setStatus(1);
        breed2.setCreateTime(now);
        breed2.setUpdateTime(now);
        breed2.setCreateBy("system");
        breed2.setUpdateBy("system");
        breed2.setDeleted(0);
        breedList.add(breed2);

        // 对虾
        BreedingBreed breed3 = new BreedingBreed();
        breed3.setId(3L);
        breed3.setBreedCode("B003");
        breed3.setBreedName("对虾");
        breed3.setBreedType("shrimp");
        breed3.setDescription("广温广盐性虾类，适合大规模养殖");
        breed3.setGrowthCycle(120);
        breed3.setSuitableTemperature("22-30℃");
        breed3.setSuitableSalinity("20-35‰");
        breed3.setStatus(1);
        breed3.setCreateTime(now);
        breed3.setUpdateTime(now);
        breed3.setCreateBy("system");
        breed3.setUpdateBy("system");
        breed3.setDeleted(0);
        breedList.add(breed3);

        // 扇贝
        BreedingBreed breed4 = new BreedingBreed();
        breed4.setId(4L);
        breed4.setBreedCode("B004");
        breed4.setBreedName("扇贝");
        breed4.setBreedType("shellfish");
        breed4.setDescription("营养丰富，市场需求量大");
        breed4.setGrowthCycle(180);
        breed4.setSuitableTemperature("10-25℃");
        breed4.setSuitableSalinity("25-33‰");
        breed4.setStatus(1);
        breed4.setCreateTime(now);
        breed4.setUpdateTime(now);
        breed4.setCreateBy("system");
        breed4.setUpdateBy("system");
        breed4.setDeleted(0);
        breedList.add(breed4);

        // 鲈鱼
        BreedingBreed breed5 = new BreedingBreed();
        breed5.setId(5L);
        breed5.setBreedCode("B005");
        breed5.setBreedName("鲈鱼");
        breed5.setBreedType("fish");
        breed5.setDescription("凶猛肉食性鱼类，生长速度快");
        breed5.setGrowthCycle(240);
        breed5.setSuitableTemperature("16-28℃");
        breed5.setSuitableSalinity("15-32‰");
        breed5.setStatus(1);
        breed5.setCreateTime(now);
        breed5.setUpdateTime(now);
        breed5.setCreateBy("system");
        breed5.setUpdateBy("system");
        breed5.setDeleted(0);
        breedList.add(breed5);

        // 插入养殖品种数据
        int insertedCount = 0;
        for (BreedingBreed breed : breedList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breeding_breed WHERE id = ?", Integer.class, breed.getId());
            if (count == 0) {
                jdbcTemplate.update(
                        "INSERT INTO t_breeding_breed (id, breed_code, breed_name, breed_type, description, growth_cycle, suitable_temperature, suitable_salinity, status, create_time, update_time, create_by, update_by, deleted) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        breed.getId(), breed.getBreedCode(), breed.getBreedName(), breed.getBreedType(),
                        breed.getDescription(), breed.getGrowthCycle(), breed.getSuitableTemperature(),
                        breed.getSuitableSalinity(), breed.getStatus(), breed.getCreateTime(),
                        breed.getUpdateTime(), breed.getCreateBy(), breed.getUpdateBy(), breed.getDeleted()
                );
                insertedCount++;
            }
        }

        System.out.println("已成功插入养殖品种测试数据：" + insertedCount + "条");
        System.out.println("养殖品种测试数据已存在：" + (breedList.size() - insertedCount) + "条");
    }

    /**
     * 插入养殖区域测试数据
     */
    private void insertBreedingAreaTestData() {
        List<BreedingArea> areaList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        BreedingArea area1 = new BreedingArea();
        area1.setId(1L);
        area1.setAreaName("宁德养殖区A");
        area1.setAreaCode("ND-A");
        area1.setAreaType(1);
        area1.setGeometry("POINT(119.6889 26.6409)");
        area1.setArea(10000.0);
        area1.setMaxDensity(800);
        area1.setResponsiblePerson("张三");
        area1.setPhone("13800138000");
        area1.setStatus(1);
        area1.setCreateTime(now);
        area1.setUpdateTime(now);
        areaList.add(area1);

        BreedingArea area2 = new BreedingArea();
        area2.setId(2L);
        area2.setAreaName("宁德养殖区B");
        area2.setAreaCode("ND-B");
        area2.setAreaType(1);
        area2.setGeometry("POINT(119.7023 26.6512)");
        area2.setArea(8000.0);
        area2.setMaxDensity(800);
        area2.setResponsiblePerson("李四");
        area2.setPhone("13900139000");
        area2.setStatus(1);
        area2.setCreateTime(now);
        area2.setUpdateTime(now);
        areaList.add(area2);

        BreedingArea area3 = new BreedingArea();
        area3.setId(3L);
        area3.setAreaName("宁德养殖区C");
        area3.setAreaCode("ND-C");
        area3.setAreaType(1);
        area3.setGeometry("POINT(119.6956 26.6387)");
        area3.setArea(12000.0);
        area3.setMaxDensity(800);
        area3.setResponsiblePerson("王五");
        area3.setPhone("13700137000");
        area3.setStatus(1);
        area3.setCreateTime(now);
        area3.setUpdateTime(now);
        areaList.add(area3);

        BreedingArea area4 = new BreedingArea();
        area4.setId(4L);
        area4.setAreaName("霞浦养殖区A");
        area4.setAreaCode("XP-A");
        area4.setAreaType(1);
        area4.setGeometry("POINT(120.0059 26.8904)");
        area4.setArea(15000.0);
        area4.setMaxDensity(750);
        area4.setResponsiblePerson("赵六");
        area4.setPhone("13600136000");
        area4.setStatus(1);
        area4.setCreateTime(now);
        area4.setUpdateTime(now);
        areaList.add(area4);

        BreedingArea area5 = new BreedingArea();
        area5.setId(5L);
        area5.setAreaName("霞浦养殖区B");
        area5.setAreaCode("XP-B");
        area5.setAreaType(1);
        area5.setGeometry("POINT(120.0215 26.8756)");
        area5.setArea(9000.0);
        area5.setMaxDensity(750);
        area5.setResponsiblePerson("孙七");
        area5.setPhone("13500135000");
        area5.setStatus(1);
        area5.setCreateTime(now);
        area5.setUpdateTime(now);
        areaList.add(area5);

        // 使用循环插入养殖区域数据
        int insertedCount = 0;
        for (BreedingArea area : areaList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breeding_area WHERE id = ?", Integer.class, area.getId());
            if (count == 0) {
                breedingAreaMapper.insert(area);
                insertedCount++;
            }
        }
        System.out.println("已成功插入养殖区域测试数据：" + insertedCount + "条");
        System.out.println("养殖区域测试数据已存在：" + (areaList.size() - insertedCount) + "条");
    }

    /**
     * 插入养殖密度标准测试数据
     */
    private void insertBreedDensityStandardTestData() {
        List<BreedDensityStandard> standardList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        BreedDensityStandard standard1 = new BreedDensityStandard();
        standard1.setId(1L);
        standard1.setBreedType("large-yellow-croaker");
        standard1.setBreedName("大黄鱼");
        standard1.setGrowthStage(1); // 幼苗
        standard1.setMinDensity(5.0);
        standard1.setMaxDensity(15.0);
        standard1.setOptimalDensity(10.0);
        standard1.setDescription("大黄鱼深水网箱幼苗阶段密度标准（宁德地区）");
        standard1.setStatus(1);
        standard1.setCreateTime(now);
        standard1.setUpdateTime(now);
        standardList.add(standard1);

        BreedDensityStandard standard2 = new BreedDensityStandard();
        standard2.setId(2L);
        standard2.setBreedType("large-yellow-croaker");
        standard2.setBreedName("大黄鱼");
        standard2.setGrowthStage(2); // 成长期
        standard2.setMinDensity(10.0);
        standard2.setMaxDensity(20.0);
        standard2.setOptimalDensity(15.0);
        standard2.setDescription("大黄鱼深水网箱成长期阶段密度标准（宁德地区）");
        standard2.setStatus(1);
        standard2.setCreateTime(now);
        standard2.setUpdateTime(now);
        standardList.add(standard2);

        BreedDensityStandard standard3 = new BreedDensityStandard();
        standard3.setId(3L);
        standard3.setBreedType("large-yellow-croaker");
        standard3.setBreedName("大黄鱼");
        standard3.setGrowthStage(3); // 成熟期
        standard3.setMinDensity(8.0);
        standard3.setMaxDensity(20.0);
        standard3.setOptimalDensity(14.0);
        standard3.setDescription("大黄鱼深水网箱成熟期阶段密度标准（宁德地区）");
        standard3.setStatus(1);
        standard3.setCreateTime(now);
        standard3.setUpdateTime(now);
        standardList.add(standard3);
        
        // 添加海参密度标准（宁德地区）
        BreedDensityStandard standard4 = new BreedDensityStandard();
        standard4.setId(4L);
        standard4.setBreedType("sea-cucumber");
        standard4.setBreedName("海参");
        standard4.setGrowthStage(1); // 幼苗
        standard4.setMinDensity(5.0);
        standard4.setMaxDensity(10.0);
        standard4.setOptimalDensity(7.0);
        standard4.setDescription("海参养殖区域幼苗阶段密度标准（宁德地区）");
        standard4.setStatus(1);
        standard4.setCreateTime(now);
        standard4.setUpdateTime(now);
        standardList.add(standard4);
        
        BreedDensityStandard standard5 = new BreedDensityStandard();
        standard5.setId(5L);
        standard5.setBreedType("sea-cucumber");
        standard5.setBreedName("海参");
        standard5.setGrowthStage(2); // 成长期
        standard5.setMinDensity(8.0);
        standard5.setMaxDensity(15.0);
        standard5.setOptimalDensity(12.0);
        standard5.setDescription("海参养殖区域成长期阶段密度标准（宁德地区）");
        standard5.setStatus(1);
        standard5.setCreateTime(now);
        standard5.setUpdateTime(now);
        standardList.add(standard5);
        
        BreedDensityStandard standard6 = new BreedDensityStandard();
        standard6.setId(6L);
        standard6.setBreedType("sea-cucumber");
        standard6.setBreedName("海参");
        standard6.setGrowthStage(3); // 成熟期
        standard6.setMinDensity(7.0);
        standard6.setMaxDensity(15.0);
        standard6.setOptimalDensity(11.0);
        standard6.setDescription("海参养殖区域成熟期阶段密度标准（宁德地区）");
        standard6.setStatus(1);
        standard6.setCreateTime(now);
        standard6.setUpdateTime(now);
        standardList.add(standard6);

        BreedDensityStandard standard7 = new BreedDensityStandard();
        standard7.setId(7L);
        standard7.setBreedType("shrimp");
        standard7.setBreedName("虾");
        standard7.setGrowthStage(2); // 成长期
        standard7.setMinDensity(1000.0);
        standard7.setMaxDensity(1500.0);
        standard7.setOptimalDensity(1250.0);
        standard7.setDescription("虾成长期阶段密度标准");
        standard7.setStatus(1);
        standard7.setCreateTime(now);
        standard7.setUpdateTime(now);
        standardList.add(standard7);

        BreedDensityStandard standard8 = new BreedDensityStandard();
        standard8.setId(8L);
        standard8.setBreedType("shellfish");
        standard8.setBreedName("贝类");
        standard8.setGrowthStage(2); // 成长期
        standard8.setMinDensity(500.0);
        standard8.setMaxDensity(800.0);
        standard8.setOptimalDensity(650.0);
        standard8.setDescription("贝类成长期阶段密度标准");
        standard8.setStatus(1);
        standard8.setCreateTime(now);
        standard8.setUpdateTime(now);
        standardList.add(standard8);

        // 使用循环插入养殖密度标准数据
        int insertedCount = 0;
        for (BreedDensityStandard standard : standardList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breed_density_standard WHERE id = ?", Integer.class, standard.getId());
            if (count == 0) {
                breedDensityStandardMapper.insert(standard);
                insertedCount++;
            }
        }
        System.out.println("已成功插入养殖密度标准测试数据：" + insertedCount + "条");
        System.out.println("养殖密度标准测试数据已存在：" + (standardList.size() - insertedCount) + "条");
    }

    /**
     * 插入实时密度测试数据
     */
    private void insertBreedingDensityTestData() {
        List<BreedingDensity> densityList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        BreedingDensity density1 = new BreedingDensity();
        density1.setId(1L);
        density1.setAreaId(1L);
        density1.setBreedType("large-yellow-croaker");
        density1.setCurrentCount(800000);
        density1.setDensity(800.0);
        density1.setMonitorTime(now);
        density1.setDeviceId("DEVICE-001");
        density1.setStatus(1);
        density1.setCreateTime(now);
        density1.setUpdateTime(now);
        densityList.add(density1);

        BreedingDensity density2 = new BreedingDensity();
        density2.setId(2L);
        density2.setAreaId(2L);
        density2.setBreedType("large-yellow-croaker");
        density2.setCurrentCount(750000);
        density2.setDensity(937.5);
        density2.setMonitorTime(now);
        density2.setDeviceId("DEVICE-002");
        density2.setStatus(1);
        density2.setCreateTime(now);
        density2.setUpdateTime(now);
        densityList.add(density2);

        BreedingDensity density3 = new BreedingDensity();
        density3.setId(3L);
        density3.setAreaId(3L);
        density3.setBreedType("large-yellow-croaker");
        density3.setCurrentCount(720000);
        density3.setDensity(600.0);
        density3.setMonitorTime(now);
        density3.setDeviceId("DEVICE-003");
        density3.setStatus(1);
        density3.setCreateTime(now);
        density3.setUpdateTime(now);
        densityList.add(density3);

        BreedingDensity density4 = new BreedingDensity();
        density4.setId(4L);
        density4.setAreaId(4L);
        density4.setBreedType("shrimp");
        density4.setCurrentCount(18000000);
        density4.setDensity(1200.0);
        density4.setMonitorTime(now);
        density4.setDeviceId("DEVICE-004");
        density4.setStatus(1);
        density4.setCreateTime(now);
        density4.setUpdateTime(now);
        densityList.add(density4);

        BreedingDensity density5 = new BreedingDensity();
        density5.setId(5L);
        density5.setAreaId(5L);
        density5.setBreedType("shellfish");
        density5.setCurrentCount(5400000);
        density5.setDensity(600.0);
        density5.setMonitorTime(now);
        density5.setDeviceId("DEVICE-005");
        density5.setStatus(1);
        density5.setCreateTime(now);
        density5.setUpdateTime(now);
        densityList.add(density5);

        // 使用循环插入实时密度数据
        int insertedCount = 0;
        for (BreedingDensity density : densityList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breeding_density WHERE id = ?", Integer.class, density.getId());
            if (count == 0) {
                breedingDensityMapper.insert(density);
                insertedCount++;
            }
        }
        System.out.println("已成功插入实时密度测试数据：" + insertedCount + "条");
        System.out.println("实时密度测试数据已存在：" + (densityList.size() - insertedCount) + "条");
    }

    /**
     * 插入环境因素测试数据
     */
    private void insertEnvironmentalFactorTestData() {
        List<EnvironmentalFactor> envList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        EnvironmentalFactor env1 = new EnvironmentalFactor();
        env1.setId(1L);
        env1.setAreaId(1L);
        env1.setMonitorTime(now);
        env1.setWaterTemperature(22.5);
        env1.setDissolvedOxygen(6.8);
        env1.setPhValue(7.8);
        env1.setSalinity(28.5);
        env1.setAmmoniaNitrogen(0.15);
        env1.setNitriteNitrogen(0.05);
        env1.setDensityInfluenceCoefficient(1.0);
        env1.setStatus(1);
        env1.setCreateTime(now);
        env1.setUpdateTime(now);
        envList.add(env1);

        EnvironmentalFactor env2 = new EnvironmentalFactor();
        env2.setId(2L);
        env2.setAreaId(2L);
        env2.setMonitorTime(now);
        env2.setWaterTemperature(23.0);
        env2.setDissolvedOxygen(6.2);
        env2.setPhValue(7.6);
        env2.setSalinity(29.0);
        env2.setAmmoniaNitrogen(0.22);
        env2.setNitriteNitrogen(0.08);
        env2.setDensityInfluenceCoefficient(0.9);
        env2.setStatus(1);
        env2.setCreateTime(now);
        env2.setUpdateTime(now);
        envList.add(env2);

        EnvironmentalFactor env3 = new EnvironmentalFactor();
        env3.setId(3L);
        env3.setAreaId(3L);
        env3.setMonitorTime(now);
        env3.setWaterTemperature(21.5);
        env3.setDissolvedOxygen(7.2);
        env3.setPhValue(8.0);
        env3.setSalinity(28.0);
        env3.setAmmoniaNitrogen(0.10);
        env3.setNitriteNitrogen(0.03);
        env3.setDensityInfluenceCoefficient(1.05);
        env3.setStatus(1);
        env3.setCreateTime(now);
        env3.setUpdateTime(now);
        envList.add(env3);

        EnvironmentalFactor env4 = new EnvironmentalFactor();
        env4.setId(4L);
        env4.setAreaId(4L);
        env4.setMonitorTime(now);
        env4.setWaterTemperature(24.0);
        env4.setDissolvedOxygen(5.8);
        env4.setPhValue(7.5);
        env4.setSalinity(29.5);
        env4.setAmmoniaNitrogen(0.25);
        env4.setNitriteNitrogen(0.10);
        env4.setDensityInfluenceCoefficient(0.85);
        env4.setStatus(1);
        env4.setCreateTime(now);
        env4.setUpdateTime(now);
        envList.add(env4);

        EnvironmentalFactor env5 = new EnvironmentalFactor();
        env5.setId(5L);
        env5.setAreaId(5L);
        env5.setMonitorTime(now);
        env5.setWaterTemperature(22.0);
        env5.setDissolvedOxygen(7.5);
        env5.setPhValue(8.1);
        env5.setSalinity(27.5);
        env5.setAmmoniaNitrogen(0.08);
        env5.setNitriteNitrogen(0.02);
        env5.setDensityInfluenceCoefficient(1.1);
        env5.setStatus(1);
        env5.setCreateTime(now);
        env5.setUpdateTime(now);
        envList.add(env5);

        // 使用循环插入环境因素数据
        int insertedCount = 0;
        for (EnvironmentalFactor env : envList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_environmental_factor WHERE id = ?", Integer.class, env.getId());
            if (count == 0) {
                environmentalFactorMapper.insert(env);
                insertedCount++;
            }
        }
        System.out.println("已成功插入环境因素测试数据：" + insertedCount + "条");
        System.out.println("环境因素测试数据已存在：" + (envList.size() - insertedCount) + "条");
    }

    /**
     * 插入密度历史测试数据
     */
    private void insertBreedingDensityHistoryTestData() {
        List<BreedingDensityHistory> historyList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // 为养殖区A生成7天的历史数据
        for (int i = 0; i < 7; i++) {
            BreedingDensityHistory history = new BreedingDensityHistory();
            history.setId(Long.valueOf("100" + i));
            history.setAreaId(1L);
            history.setBreedType("large-yellow-croaker");
            history.setDensity(700.0 + i * 15);
            history.setRecordTime(now.minusDays(i));
            history.setDataType(2); // 天
            history.setCreateTime(now);
            history.setUpdateTime(now);
            historyList.add(history);
        }

        // 为养殖区B生成7天的历史数据
        for (int i = 0; i < 7; i++) {
            BreedingDensityHistory history = new BreedingDensityHistory();
            history.setId(Long.valueOf("200" + i));
            history.setAreaId(2L);
            history.setBreedType("large-yellow-croaker");
            history.setDensity(850.0 + i * 12);
            history.setRecordTime(now.minusDays(i));
            history.setDataType(2); // 天
            history.setCreateTime(now);
            history.setUpdateTime(now);
            historyList.add(history);
        }

        // 为养殖区C生成7天的历史数据
        for (int i = 0; i < 7; i++) {
            BreedingDensityHistory history = new BreedingDensityHistory();
            history.setId(Long.valueOf("300" + i));
            history.setAreaId(3L);
            history.setBreedType("large-yellow-croaker");
            history.setDensity(550.0 + i * 10);
            history.setRecordTime(now.minusDays(i));
            history.setDataType(2); // 天
            history.setCreateTime(now);
            history.setUpdateTime(now);
            historyList.add(history);
        }

        // 使用循环插入密度历史数据
        int insertedCount = 0;
        for (BreedingDensityHistory history : historyList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breeding_density_history WHERE id = ?", Integer.class, history.getId());
            if (count == 0) {
                breedingDensityHistoryMapper.insert(history);
                insertedCount++;
            }
        }
        System.out.println("已成功插入密度历史测试数据：" + insertedCount + "条");
        System.out.println("密度历史测试数据已存在：" + (historyList.size() - insertedCount) + "条");
    }
    
    /**
     * 扩展养殖密度数据，添加更多符合业务规范的测试数据
     */
    public void expandBreedingDensityData() {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. 扩展养殖密度标准数据
        expandBreedDensityStandardData(now);
        
        // 2. 添加更多实时密度数据
        expandBreedingDensityTestData(now);
        
        // 3. 添加更多历史密度数据
        expandBreedingDensityHistoryData(now);
        
        // 4. 更新环境因素数据以支持密度分析
        updateEnvironmentalFactorData(now);
        
        System.out.println("养殖密度管控功能数据扩展完成！");
    }
    
    /**
     * 扩展养殖密度标准数据
     */
    private void expandBreedDensityStandardData(LocalDateTime now) {
        List<BreedDensityStandard> standardList = new ArrayList<>();
        
        // 添加鲍鱼密度标准
        BreedDensityStandard abaloneStandard1 = new BreedDensityStandard();
        abaloneStandard1.setId(9L);
        abaloneStandard1.setBreedType("abalone");
        abaloneStandard1.setBreedName("鲍鱼");
        abaloneStandard1.setGrowthStage(1); // 幼苗
        abaloneStandard1.setMinDensity(150.0);
        abaloneStandard1.setMaxDensity(300.0);
        abaloneStandard1.setOptimalDensity(225.0);
        abaloneStandard1.setDescription("鲍鱼幼苗阶段密度标准");
        abaloneStandard1.setStatus(1);
        abaloneStandard1.setCreateTime(now);
        abaloneStandard1.setUpdateTime(now);
        standardList.add(abaloneStandard1);
        
        BreedDensityStandard abaloneStandard2 = new BreedDensityStandard();
        abaloneStandard2.setId(10L);
        abaloneStandard2.setBreedType("abalone");
        abaloneStandard2.setBreedName("鲍鱼");
        abaloneStandard2.setGrowthStage(2); // 成长期
        abaloneStandard2.setMinDensity(100.0);
        abaloneStandard2.setMaxDensity(200.0);
        abaloneStandard2.setOptimalDensity(150.0);
        abaloneStandard2.setDescription("鲍鱼成长期阶段密度标准");
        abaloneStandard2.setStatus(1);
        abaloneStandard2.setCreateTime(now);
        abaloneStandard2.setUpdateTime(now);
        standardList.add(abaloneStandard2);
        
        // 添加更多虾类密度标准
        BreedDensityStandard shrimpStandard1 = new BreedDensityStandard();
        shrimpStandard1.setId(11L);
        shrimpStandard1.setBreedType("shrimp");
        shrimpStandard1.setBreedName("虾");
        shrimpStandard1.setGrowthStage(1); // 幼苗
        shrimpStandard1.setMinDensity(500.0);
        shrimpStandard1.setMaxDensity(800.0);
        shrimpStandard1.setOptimalDensity(650.0);
        shrimpStandard1.setDescription("虾类幼苗阶段密度标准");
        shrimpStandard1.setStatus(1);
        shrimpStandard1.setCreateTime(now);
        shrimpStandard1.setUpdateTime(now);
        standardList.add(shrimpStandard1);
        
        BreedDensityStandard shrimpStandard3 = new BreedDensityStandard();
        shrimpStandard3.setId(12L);
        shrimpStandard3.setBreedType("shrimp");
        shrimpStandard3.setBreedName("虾");
        shrimpStandard3.setGrowthStage(3); // 成熟期
        shrimpStandard3.setMinDensity(800.0);
        shrimpStandard3.setMaxDensity(1200.0);
        shrimpStandard3.setOptimalDensity(1000.0);
        shrimpStandard3.setDescription("虾类成熟期阶段密度标准");
        shrimpStandard3.setStatus(1);
        shrimpStandard3.setCreateTime(now);
        shrimpStandard3.setUpdateTime(now);
        standardList.add(shrimpStandard3);
        
        // 添加贝类其他生长阶段标准
        BreedDensityStandard shellfishStandard1 = new BreedDensityStandard();
        shellfishStandard1.setId(13L);
        shellfishStandard1.setBreedType("shellfish");
        shellfishStandard1.setBreedName("贝类");
        shellfishStandard1.setGrowthStage(1); // 幼苗
        shellfishStandard1.setMinDensity(300.0);
        shellfishStandard1.setMaxDensity(500.0);
        shellfishStandard1.setOptimalDensity(400.0);
        shellfishStandard1.setDescription("贝类幼苗阶段密度标准");
        shellfishStandard1.setStatus(1);
        shellfishStandard1.setCreateTime(now);
        shellfishStandard1.setUpdateTime(now);
        standardList.add(shellfishStandard1);
        
        BreedDensityStandard shellfishStandard3 = new BreedDensityStandard();
        shellfishStandard3.setId(14L);
        shellfishStandard3.setBreedType("shellfish");
        shellfishStandard3.setBreedName("贝类");
        shellfishStandard3.setGrowthStage(3); // 成熟期
        shellfishStandard3.setMinDensity(600.0);
        shellfishStandard3.setMaxDensity(900.0);
        shellfishStandard3.setOptimalDensity(750.0);
        shellfishStandard3.setDescription("贝类成熟期阶段密度标准");
        shellfishStandard3.setStatus(1);
        shellfishStandard3.setCreateTime(now);
        shellfishStandard3.setUpdateTime(now);
        standardList.add(shellfishStandard3);
        
        // 插入扩展的密度标准数据
        int insertedCount = 0;
        for (BreedDensityStandard standard : standardList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breed_density_standard WHERE id = ?", Integer.class, standard.getId());
            if (count == 0) {
                breedDensityStandardMapper.insert(standard);
                insertedCount++;
            }
        }
        System.out.println("已扩展养殖密度标准数据：" + insertedCount + "条");
        System.out.println("养殖密度标准数据已存在：" + (standardList.size() - insertedCount) + "条");
    }
    
    /**
     * 扩展实时密度测试数据
     */
    private void expandBreedingDensityTestData(LocalDateTime now) {
        List<BreedingDensity> densityList = new ArrayList<>();
        
        // 为现有养殖区添加更多数据
        BreedingDensity density6 = new BreedingDensity();
        density6.setId(6L);
        density6.setAreaId(1L);
        density6.setBreedType("large-yellow-croaker");
        density6.setCurrentCount(900000);
        density6.setDensity(900.0);
        density6.setMonitorTime(now.minusHours(1));
        density6.setDeviceId("DEVICE-001");
        density6.setStatus(1);
        density6.setCreateTime(now);
        density6.setUpdateTime(now);
        densityList.add(density6);
        
        BreedingDensity density7 = new BreedingDensity();
        density7.setId(7L);
        density7.setAreaId(2L);
        density7.setBreedType("large-yellow-croaker");
        density7.setCurrentCount(1000000);
        density7.setDensity(1250.0); // 超过阈值，用于测试预警
        density7.setMonitorTime(now.minusHours(1));
        density7.setDeviceId("DEVICE-002");
        density7.setStatus(1);
        density7.setCreateTime(now);
        density7.setUpdateTime(now);
        densityList.add(density7);
        
        // 为养殖区4添加鲍鱼数据
        BreedingDensity density8 = new BreedingDensity();
        density8.setId(8L);
        density8.setAreaId(4L);
        density8.setBreedType("abalone");
        density8.setCurrentCount(225000);
        density8.setDensity(150.0);
        density8.setMonitorTime(now);
        density8.setDeviceId("DEVICE-006");
        density8.setStatus(1);
        density8.setCreateTime(now);
        density8.setUpdateTime(now);
        densityList.add(density8);
        
        // 为养殖区5添加虾类数据
        BreedingDensity density9 = new BreedingDensity();
        density9.setId(9L);
        density9.setAreaId(5L);
        density9.setBreedType("shrimp");
        density9.setCurrentCount(18750000);
        density9.setDensity(1250.0); // 最佳密度
        density9.setMonitorTime(now);
        density9.setDeviceId("DEVICE-007");
        density9.setStatus(1);
        density9.setCreateTime(now);
        density9.setUpdateTime(now);
        densityList.add(density9);
        
        // 添加新的养殖区域数据（区域6）
        BreedingDensity density10 = new BreedingDensity();
        density10.setId(10L);
        density10.setAreaId(6L);
        density10.setBreedType("abalone");
        density10.setCurrentCount(375000);
        density10.setDensity(250.0);
        density10.setMonitorTime(now);
        density10.setDeviceId("DEVICE-008");
        density10.setStatus(1);
        density10.setCreateTime(now);
        density10.setUpdateTime(now);
        densityList.add(density10);
        
        // 添加新的养殖区域数据（区域7）
        BreedingDensity density11 = new BreedingDensity();
        density11.setId(11L);
        density11.setAreaId(7L);
        density11.setBreedType("shellfish");
        density11.setCurrentCount(5200000);
        density11.setDensity(650.0); // 最佳密度
        density11.setMonitorTime(now);
        density11.setDeviceId("DEVICE-009");
        density11.setStatus(1);
        density11.setCreateTime(now);
        density11.setUpdateTime(now);
        densityList.add(density11);
        
        // 添加低密度数据用于测试低密预警
        BreedingDensity density12 = new BreedingDensity();
        density12.setId(12L);
        density12.setAreaId(3L);
        density12.setBreedType("large-yellow-croaker");
        density12.setCurrentCount(360000);
        density12.setDensity(300.0); // 低于最低阈值
        density12.setMonitorTime(now);
        density12.setDeviceId("DEVICE-003");
        density12.setStatus(1);
        density12.setCreateTime(now);
        density12.setUpdateTime(now);
        densityList.add(density12);
        
        // 插入扩展的实时密度数据
        int insertedCount = 0;
        for (BreedingDensity density : densityList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breeding_density WHERE id = ?", Integer.class, density.getId());
            if (count == 0) {
                breedingDensityMapper.insert(density);
                insertedCount++;
            }
        }
        System.out.println("已扩展实时养殖密度数据：" + insertedCount + "条");
        System.out.println("实时养殖密度数据已存在：" + (densityList.size() - insertedCount) + "条");
    }
    
    /**
     * 扩展历史密度数据
     */
    private void expandBreedingDensityHistoryData(LocalDateTime now) {
        List<BreedingDensityHistory> historyList = new ArrayList<>();
        
        // 为养殖区4生成14天的鲍鱼历史数据
        for (int i = 0; i < 14; i++) {
            BreedingDensityHistory history = new BreedingDensityHistory();
            history.setId(400L + i);
            history.setAreaId(4L);
            history.setBreedType("abalone");
            history.setDensity(180.0 + i * 2.5); // 缓慢增长趋势
            history.setRecordTime(now.minusDays(i));
            history.setDataType(2); // 天
            history.setCreateTime(now);
            history.setUpdateTime(now);
            historyList.add(history);
        }
        
        // 为养殖区5生成14天的虾类历史数据
        for (int i = 0; i < 14; i++) {
            BreedingDensityHistory history = new BreedingDensityHistory();
            history.setId(500L + i);
            history.setAreaId(5L);
            history.setBreedType("shrimp");
            // 创建波动趋势
            double density = 1200.0 + Math.sin(i / 2.0) * 100.0;
            history.setDensity(density);
            history.setRecordTime(now.minusDays(i));
            history.setDataType(2); // 天
            history.setCreateTime(now);
            history.setUpdateTime(now);
            historyList.add(history);
        }
        
        // 为养殖区2生成小时级历史数据（用于详细分析）
        for (int i = 0; i < 24; i++) {
            BreedingDensityHistory history = new BreedingDensityHistory();
            history.setId(600L + i);
            history.setAreaId(2L);
            history.setBreedType("large-yellow-croaker");
            // 创建日内波动
            double density = 1100.0 + Math.sin(i / 4.0) * 50.0;
            history.setDensity(density);
            history.setRecordTime(now.minusHours(i));
            history.setDataType(1); // 小时
            history.setCreateTime(now);
            history.setUpdateTime(now);
            historyList.add(history);
        }
        
        // 插入扩展的历史密度数据
        int insertedCount = 0;
        for (BreedingDensityHistory history : historyList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_breeding_density_history WHERE id = ?", Integer.class, history.getId());
            if (count == 0) {
                breedingDensityHistoryMapper.insert(history);
                insertedCount++;
            }
        }
        System.out.println("已扩展历史养殖密度数据：" + insertedCount + "条");
        System.out.println("历史养殖密度数据已存在：" + (historyList.size() - insertedCount) + "条");
    }
    
    /**
     * 更新环境因素数据以支持密度分析
     */
    private void updateEnvironmentalFactorData(LocalDateTime now) {
        List<EnvironmentalFactor> envList = new ArrayList<>();
        
        // 为养殖区2添加异常环境数据（用于测试密度影响分析）
        EnvironmentalFactor env6 = new EnvironmentalFactor();
        env6.setId(6L);
        env6.setAreaId(2L);
        env6.setMonitorTime(now);
        env6.setWaterTemperature(28.0); // 高温
        env6.setDissolvedOxygen(4.5); // 低溶氧
        env6.setPhValue(7.0);
        env6.setSalinity(30.0);
        env6.setAmmoniaNitrogen(0.5); // 高氨氮
        env6.setNitriteNitrogen(0.2); // 高亚硝酸盐
        env6.setDensityInfluenceCoefficient(0.7); // 降低密度系数
        env6.setStatus(1);
        env6.setCreateTime(now);
        env6.setUpdateTime(now);
        envList.add(env6);
        
        // 为新养殖区添加环境数据
        EnvironmentalFactor env7 = new EnvironmentalFactor();
        env7.setId(7L);
        env7.setAreaId(6L);
        env7.setMonitorTime(now);
        env7.setWaterTemperature(18.0); // 鲍鱼适宜温度
        env7.setDissolvedOxygen(8.5);
        env7.setPhValue(8.2);
        env7.setSalinity(32.0);
        env7.setAmmoniaNitrogen(0.1);
        env7.setNitriteNitrogen(0.02);
        env7.setDensityInfluenceCoefficient(1.1); // 适宜环境，提高密度系数
        env7.setStatus(1);
        env7.setCreateTime(now);
        env7.setUpdateTime(now);
        envList.add(env7);
        
        EnvironmentalFactor env8 = new EnvironmentalFactor();
        env8.setId(8L);
        env8.setAreaId(7L);
        env8.setMonitorTime(now);
        env8.setWaterTemperature(20.0); // 贝类适宜温度
        env8.setDissolvedOxygen(7.8);
        env8.setPhValue(8.0);
        env8.setSalinity(31.0);
        env8.setAmmoniaNitrogen(0.12);
        env8.setNitriteNitrogen(0.03);
        env8.setDensityInfluenceCoefficient(1.05);
        env8.setStatus(1);
        env8.setCreateTime(now);
        env8.setUpdateTime(now);
        envList.add(env8);
        
        // 插入更新的环境因素数据
        int insertedCount = 0;
        for (EnvironmentalFactor env : envList) {
            // 检查数据是否已存在
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM t_environmental_factor WHERE id = ?", Integer.class, env.getId());
            if (count == 0) {
                environmentalFactorMapper.insert(env);
                insertedCount++;
            }
        }
        System.out.println("已更新环境因素数据：" + insertedCount + "条");
        System.out.println("环境因素数据已存在：" + (envList.size() - insertedCount) + "条");
    }
}