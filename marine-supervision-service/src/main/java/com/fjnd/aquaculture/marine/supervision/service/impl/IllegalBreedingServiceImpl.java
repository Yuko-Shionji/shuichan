package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.IllegalBreeding;
import com.fjnd.aquaculture.marine.supervision.mapper.IllegalBreedingMapper;
import com.fjnd.aquaculture.marine.supervision.service.IllegalBreedingService;
import com.fjnd.aquaculture.marine.supervision.service.IProhibitedAreaService;
import com.fjnd.aquaculture.marine.supervision.entity.vo.IllegalBreedingQueryVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.fjnd.aquaculture.marine.supervision.entity.EnvironmentalFactor;
import com.fjnd.aquaculture.marine.supervision.entity.Alarm;
import com.fjnd.aquaculture.marine.supervision.entity.BreedingArea;
import com.fjnd.aquaculture.marine.supervision.mapper.EnvironmentalFactorMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.AlarmMapper;
import com.fjnd.aquaculture.marine.supervision.mapper.BreedingAreaMapper;

/**
 * 违规养殖识别服务实现类
 */
@Service
public class IllegalBreedingServiceImpl extends ServiceImpl<IllegalBreedingMapper, IllegalBreeding> implements IllegalBreedingService {

    @Autowired
    private IllegalBreedingMapper illegalBreedingMapper;

    @Autowired
    private EnvironmentalFactorMapper environmentalFactorMapper;

    @Autowired
    private AlarmMapper alarmMapper;

    @Autowired
    private BreedingAreaMapper breedingAreaMapper;

    private static final Logger log = LoggerFactory.getLogger(IllegalBreedingServiceImpl.class);

    @Autowired
    private IProhibitedAreaService prohibitedAreaService;

    private final Random random = new Random(); // For simulating AI confidence scores

    /**
     * 卫星影像AI识别违规养殖
     */
    @Override
    public Boolean recognizeBySatelliteImage(String imageUrl) {
        // 调用AI算法服务进行卫星影像识别（模拟）
        System.out.println("开始处理卫星影像：" + imageUrl);
        
        // 1. 模拟AI识别：生成随机置信度（0.85-0.98区间）
        double confidence = 0.85 + random.nextDouble() * 0.13;
        System.out.println("AI识别置信度：" + String.format("%.2f%%", confidence * 100));
        
        // 2. 检查置信度是否达到阈值（≥92%）
        if (confidence < 0.92) {
            System.out.println("置信度未达到阈值，不触发告警");
            return false;
        }
        
        // 3. 模拟提取坐标（实际项目中应从AI分析结果获取）
        double longitude = 119.6889 + random.nextDouble() * 0.02 - 0.01;
        double latitude = 26.6409 + random.nextDouble() * 0.02 - 0.01;
        String geometry = String.format("POINT(%.6f %.6f)", longitude, latitude);
        
        // 4. 空间数据关联：检查是否在禁养区内
        Map<String, Object> checkResult = prohibitedAreaService.checkLocationInProhibitedArea(longitude, latitude);
        Boolean isInProhibitedArea = (Boolean) checkResult.get("isInProhibitedArea");
        
        if (!isInProhibitedArea) {
            System.out.println("该位置不在禁养区内，不触发告警");
            return false;
        }
        
        // 5. 创建违规养殖记录
        IllegalBreeding illegalBreeding = new IllegalBreeding();
        illegalBreeding.setIllegalNo("ILLEGAL-" + System.currentTimeMillis());
        illegalBreeding.setIllegalType(1); // 禁养区养殖
        illegalBreeding.setGeometry(geometry);
        illegalBreeding.setIllegalArea(1000.0 + random.nextDouble() * 500);
        illegalBreeding.setSeverityLevel(2); // 一般
        illegalBreeding.setDiscoveryTime(LocalDateTime.now());
        illegalBreeding.setDiscoveryMethod(1); // 卫星影像
        illegalBreeding.setHandleStatus(0); // 未处理
        
        // 保存记录
        this.save(illegalBreeding);
        System.out.println("违规养殖记录创建成功：" + illegalBreeding.getIllegalNo());
        
        return true;
    }

    /**
     * 无人机航拍识别违规养殖
     */
    @Override
    public Boolean recognizeByDroneImage(String imageUrl) {
        // 调用AI算法服务进行无人机航拍识别（模拟）
        System.out.println("开始处理无人机航拍影像：" + imageUrl);
        
        // 1. 模拟AI识别：生成随机置信度（0.87-0.99区间，无人机识别通常更精确）
        double confidence = 0.87 + random.nextDouble() * 0.12;
        System.out.println("AI识别置信度：" + String.format("%.2f%%", confidence * 100));
        
        // 2. 检查置信度是否达到阈值（≥92%）
        if (confidence < 0.92) {
            System.out.println("置信度未达到阈值，不触发告警");
            return false;
        }
        
        // 3. 模拟提取坐标（实际项目中应从AI分析结果获取）
        double longitude = 119.7023 + random.nextDouble() * 0.02 - 0.01;
        double latitude = 26.6512 + random.nextDouble() * 0.02 - 0.01;
        String geometry = String.format("POINT(%.6f %.6f)", longitude, latitude);
        
        // 4. 空间数据关联：检查是否在禁养区内
        Map<String, Object> checkResult = prohibitedAreaService.checkLocationInProhibitedArea(longitude, latitude);
        Boolean isInProhibitedArea = (Boolean) checkResult.get("isInProhibitedArea");
        
        // 5. 根据位置设置违规类型
        int illegalType;
        if (isInProhibitedArea) {
            illegalType = 1; // 禁养区养殖
        } else {
            illegalType = 3; // 未批先养
        }
        
        // 6. 创建违规养殖记录
        IllegalBreeding illegalBreeding = new IllegalBreeding();
        illegalBreeding.setIllegalNo("ILLEGAL-" + System.currentTimeMillis());
        illegalBreeding.setIllegalType(illegalType);
        illegalBreeding.setGeometry(geometry);
        illegalBreeding.setIllegalArea(500.0 + random.nextDouble() * 300);
        illegalBreeding.setSeverityLevel(isInProhibitedArea ? 2 : 1); // 禁养区更严重
        illegalBreeding.setDiscoveryTime(LocalDateTime.now());
        illegalBreeding.setDiscoveryMethod(2); // 无人机航拍
        illegalBreeding.setHandleStatus(0); // 未处理
        
        // 保存记录
        this.save(illegalBreeding);
        System.out.println("违规养殖记录创建成功：" + illegalBreeding.getIllegalNo());
        
        return true;
    }

    /**
     * 养殖密度超限预警
     */
    @Override
    public List<IllegalBreeding> densityExceedWarn() {
        // 养殖密度超限预警逻辑
        // 这里模拟实现，实际项目中应该查询养殖区域的养殖密度并与最大允许密度比较
        System.out.println("开始进行养殖密度超限预警");
        
        // 模拟查询结果
        QueryWrapper<IllegalBreeding> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("illegal_type", 2); // 查询密度超限的违规记录
        queryWrapper.eq("handle_status", 0); // 未处理的
        
        return this.list(queryWrapper);
    }

    /**
     * 海漂垃圾清理调度
     */
    @Override
    public Boolean seaTrashCleaningDispatch() {
        // 海漂垃圾清理调度逻辑
        // 这里模拟实现，实际项目中应该根据海漂垃圾监测数据调度清理资源
        System.out.println("开始进行海漂垃圾清理调度");
        
        // 模拟调度结果，返回true表示调度成功
        return true;
    }

    /**
     * 尾水排放监测
     */
    @Override
    public Boolean tailWaterDischargeMonitor() {
        // 尾水排放监测逻辑
        System.out.println("开始进行尾水排放监测");
        
        // 宁德市尾水排放标准：氨氮含量≤0.2mg/L
        final double AMMONIA_NITROGEN_THRESHOLD = 0.2;
        
        try {
            // 1. 获取最新的环境监测数据
            List<EnvironmentalFactor> latestEnvData = environmentalFactorMapper.selectList(
                new LambdaQueryWrapper<EnvironmentalFactor>()
                    .orderByDesc(EnvironmentalFactor::getMonitorTime)
                    .last("LIMIT 10") // 查询最近10条记录
            );
            
            if (CollectionUtils.isEmpty(latestEnvData)) {
                System.out.println("未获取到环境监测数据");
                return false;
            }
            
            // 2. 检查每个区域的氨氮含量是否超标
            for (EnvironmentalFactor envData : latestEnvData) {
                Long areaId = envData.getAreaId();
                Double ammoniaNitrogen = envData.getAmmoniaNitrogen();
                LocalDateTime monitorTime = envData.getMonitorTime();
                
                // 跳过无效数据
                if (areaId == null || ammoniaNitrogen == null || envData.getStatus() != 1) {
                    continue;
                }
                
                // 3. 如果氨氮含量超过阈值，执行超标处理机制
                if (ammoniaNitrogen > AMMONIA_NITROGEN_THRESHOLD) {
                    System.out.println("监测到氨氮超标：区域ID=" + areaId + ", 氨氮值=" + ammoniaNitrogen + "mg/L");
                    
                    // 3.1 自动向排放阀门发送关闭指令
                    sendDischargeValveCommand(areaId, "close");
                    
                    // 3.2 记录超标事件到监管台账（报警表）
                    recordTailWaterAlarm(envData);
                } else {
                    // 3.3 如果氨氮含量正常，确保阀门处于开启状态
                    sendDischargeValveCommand(areaId, "open");
                }
            }
            
            return true;
        } catch (Exception e) {
            log.error("尾水排放监测失败", e);
            return false;
        }
    }
    
    /**
     * 向排放阀门发送控制指令
     */
    private Boolean sendDischargeValveCommand(Long areaId, String command) {
        // 这里模拟向排放阀门发送指令
        System.out.println("向区域 " + areaId + " 的排放阀门发送 " + command + " 指令");
        
        // 实际项目中，这里应该调用硬件接口或MQTT消息队列发送命令
        // 模拟命令发送结果
        return true;
    }
    
    /**
     * 记录尾水排放超标报警
     */
    private void recordTailWaterAlarm(EnvironmentalFactor envData) {
        try {
            // 1. 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(envData.getAreaId());
            if (area == null) {
                return;
            }
            
            // 2. 创建报警记录
            Alarm alarm = new Alarm();
            alarm.setAreaId(envData.getAreaId());
            alarm.setAreaName(area.getAreaName());
            alarm.setAlarmType(3); // 3-环境因素异常
            alarm.setAlarmLevel(2); // 2-严重
            alarm.setAlarmDescription("尾水排放氨氮超标: " + envData.getAmmoniaNitrogen() + "mg/L");
            alarm.setAlarmTime(envData.getMonitorTime());
            alarm.setStatus(0); // 0-未处理
            
            // 3. 保存报警记录
            alarmMapper.insert(alarm);
            
            System.out.println("已记录尾水排放超标报警：区域=" + area.getAreaName() + ", 氨氮值=" + envData.getAmmoniaNitrogen() + "mg/L");
        } catch (Exception e) {
            log.error("记录尾水排放超标报警失败", e);
        }
    }



    /**
     * 查询违规养殖列表
     */
    @Override
    public IPage<IllegalBreeding> listIllegalBreeding(Page<IllegalBreeding> page, IllegalBreedingQueryVO queryVO) {
        try {
            log.info("开始查询违规养殖列表，页码: {}, 每页条数: {}, 查询条件: {}", page.getCurrent(), page.getSize(), queryVO);
            
            QueryWrapper<IllegalBreeding> queryWrapper = new QueryWrapper<>();
            
            if (!ObjectUtils.isEmpty(queryVO.getIllegalNo())) {
                queryWrapper.like("illegal_no", queryVO.getIllegalNo());
            }
            if (!ObjectUtils.isEmpty(queryVO.getIllegalType())) {
                queryWrapper.eq("illegal_type", queryVO.getIllegalType());
            }
            if (!ObjectUtils.isEmpty(queryVO.getSeverityLevel())) {
                queryWrapper.eq("severity_level", queryVO.getSeverityLevel());
            }
            if (!ObjectUtils.isEmpty(queryVO.getDiscoveryMethod())) {
                queryWrapper.eq("discovery_method", queryVO.getDiscoveryMethod());
            }
            if (!ObjectUtils.isEmpty(queryVO.getHandleStatus())) {
                queryWrapper.eq("handle_status", queryVO.getHandleStatus());
            }
            if (!ObjectUtils.isEmpty(queryVO.getStartTime())) {
                queryWrapper.ge("discovery_time", queryVO.getStartTime());
            }
            if (!ObjectUtils.isEmpty(queryVO.getEndTime())) {
                queryWrapper.le("discovery_time", queryVO.getEndTime());
            }
            
            // 按发现时间倒序排序
            queryWrapper.orderByDesc("discovery_time");
            
            IPage<IllegalBreeding> result = this.page(page, queryWrapper);
            log.info("违规养殖列表查询完成，总条数: {}, 总页数: {}", result.getTotal(), result.getPages());
            return result;
        } catch (Exception e) {
            log.error("查询违规养殖列表失败: {}", e.getMessage(), e);
            // 返回空结果集而不是抛出异常
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }
    }
}
