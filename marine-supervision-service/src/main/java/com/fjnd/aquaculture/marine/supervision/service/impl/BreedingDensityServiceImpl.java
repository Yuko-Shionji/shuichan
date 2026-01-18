package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.*;
import com.fjnd.aquaculture.marine.supervision.mapper.*;
import com.fjnd.aquaculture.marine.supervision.service.AlarmService;
import com.fjnd.aquaculture.marine.supervision.service.BreedingDensityService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 养殖密度数据Service实现类
 */
@Service
public class BreedingDensityServiceImpl extends ServiceImpl<BreedingDensityMapper, BreedingDensity> implements BreedingDensityService {

    @Autowired
    private BreedingDensityMapper breedingDensityMapper;

    @Autowired
    private BreedingDensityHistoryMapper breedingDensityHistoryMapper;

    @Autowired
    private BreedDensityStandardMapper breedDensityStandardMapper;

    @Autowired
    private EnvironmentalFactorMapper environmentalFactorMapper;

    @Autowired
    private BreedingAreaMapper breedingAreaMapper;
    
    @Autowired
    private AlarmService alarmService;
    
    /**
     * 验证Double类型参数
     * @param testData 测试数据Map
     * @param key 参数名
     * @param min 最小值
     * @param max 最大值
     * @param defaultValue 默认值
     * @return 验证后的参数值
     */
    private Double validateDoubleParameter(Map<String, Object> testData, String key, Double min, Double max, Double defaultValue) {
        Object value = testData.get(key);
        if (value == null) {
            return defaultValue;
        }
        
        Double doubleValue;
        try {
            doubleValue = Double.valueOf(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
        
        if (doubleValue < min || doubleValue > max) {
            return defaultValue;
        }
        
        return doubleValue;
    }
    
    /**
     * 验证Integer类型参数
     * @param testData 测试数据Map
     * @param key 参数名
     * @param min 最小值
     * @param max 最大值
     * @param defaultValue 默认值
     * @return 验证后的参数值
     */
    private Integer validateIntegerParameter(Map<String, Object> testData, String key, Integer min, Integer max, Integer defaultValue) {
        Object value = testData.get(key);
        if (value == null) {
            return defaultValue;
        }
        
        Integer integerValue;
        try {
            integerValue = Integer.valueOf(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
        
        if (integerValue < min || integerValue > max) {
            return defaultValue;
        }
        
        return integerValue;
    }

    @Override
    public BreedingDensity getRealTimeDensity(Long areaId) {
        QueryWrapper<BreedingDensity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("area_id", areaId);
        queryWrapper.eq("status", 1);
        queryWrapper.orderByDesc("monitor_time");
        queryWrapper.last("LIMIT 1");
        return breedingDensityMapper.selectOne(queryWrapper);
    }

    @Override
    public Map<String, Object> getAreaDensityStatistics() {
        // 查询所有启用的养殖区域
        QueryWrapper<BreedingArea> areaQueryWrapper = new QueryWrapper<>();
        areaQueryWrapper.eq("status", 1);
        List<BreedingArea> areas = breedingAreaMapper.selectList(areaQueryWrapper);
        int totalArea = areas.size();

        // 初始化统计计数器
        int normalArea = 0;
        int warningArea = 0;
        int exceedArea = 0;

        // 遍历每个区域，检查其密度状态
        for (BreedingArea area : areas) {
            // 获取该区域的实时密度数据
            BreedingDensity density = getRealTimeDensity(area.getId());
            if (density != null) {
                // 获取该区域的最大允许密度
                Integer maxDensity = area.getMaxDensity();
                if (maxDensity == null) {
                    maxDensity = 800; // 默认最大密度
                }

                // 计算密度阈值
                double warningThreshold = maxDensity * 0.8; // 预警阈值：最大密度的80%

                // 根据密度判断状态
                if (density.getDensity() < warningThreshold) {
                    normalArea++;
                } else if (density.getDensity() >= warningThreshold && density.getDensity() < maxDensity) {
                    warningArea++;
                } else {
                    exceedArea++;
                }
            }
        }

        // 构建统计结果
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalArea", totalArea);
        statistics.put("normalArea", normalArea);
        statistics.put("warningArea", warningArea);
        statistics.put("exceedArea", exceedArea);

        return statistics;
    }

    @Override
    public List<BreedingDensityHistory> getDensityTrend(Long areaId, String breedType, LocalDateTime startTime, LocalDateTime endTime, Integer dataType) {
        QueryWrapper<BreedingDensityHistory> queryWrapper = new QueryWrapper<>();
        
        if (areaId != null) {
            queryWrapper.eq("area_id", areaId);
        }
        if (!ObjectUtils.isEmpty(breedType)) {
            queryWrapper.eq("breed_type", breedType);
        }
        if (startTime != null) {
            queryWrapper.ge("record_time", startTime);
        }
        if (endTime != null) {
            queryWrapper.le("record_time", endTime);
        }
        if (dataType != null) {
            queryWrapper.eq("data_type", dataType);
        }
        
        queryWrapper.orderByAsc("record_time");
        return breedingDensityHistoryMapper.selectList(queryWrapper);
    }

    @Override
    public BreedDensityStandard getBreedDensityStandard(String breedType, Integer growthStage) {
        QueryWrapper<BreedDensityStandard> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("breed_type", breedType);
        queryWrapper.eq("growth_stage", growthStage);
        queryWrapper.eq("status", 1);
        return breedDensityStandardMapper.selectOne(queryWrapper);
    }

    @Override
    public List<EnvironmentalFactor> getEnvironmentalFactors(Long areaId, LocalDateTime startTime, LocalDateTime endTime) {
        QueryWrapper<EnvironmentalFactor> queryWrapper = new QueryWrapper<>();
        
        if (areaId != null) {
            queryWrapper.eq("area_id", areaId);
        }
        if (startTime != null) {
            queryWrapper.ge("monitor_time", startTime);
        }
        if (endTime != null) {
            queryWrapper.le("monitor_time", endTime);
        }
        
        queryWrapper.eq("status", 1);
        queryWrapper.orderByAsc("monitor_time");
        return environmentalFactorMapper.selectList(queryWrapper);
    }

    @Override
    public Double calculateDensityInfluenceCoefficient(EnvironmentalFactor environmentalFactor) {
        // 基础系数
        double baseCoefficient = 1.0;

        // 水温影响（最佳范围18-25℃）
        Double waterTemp = environmentalFactor.getWaterTemperature();
        double waterTemperature = waterTemp != null ? waterTemp : 25.0; // 默认最佳温度
        if (waterTemperature < 15 || waterTemperature > 30) {
            baseCoefficient *= 0.7;
        } else if (waterTemperature < 18 || waterTemperature > 25) {
            baseCoefficient *= 0.9;
        }

        // 溶氧量影响（最佳范围5-8mg/L）
        Double doValue = environmentalFactor.getDissolvedOxygen();
        double dissolvedOxygen = doValue != null ? doValue : 6.5; // 默认最佳溶氧量
        if (dissolvedOxygen < 3 || dissolvedOxygen > 10) {
            baseCoefficient *= 0.6;
        } else if (dissolvedOxygen < 5 || dissolvedOxygen > 8) {
            baseCoefficient *= 0.8;
        }

        // pH值影响（最佳范围7.5-8.5）
        Double phVal = environmentalFactor.getPhValue();
        double phValue = phVal != null ? phVal : 8.0; // 默认最佳pH值
        if (phValue < 7.0 || phValue > 9.0) {
            baseCoefficient *= 0.7;
        } else if (phValue < 7.5 || phValue > 8.5) {
            baseCoefficient *= 0.9;
        }

        // 氨氮含量影响（最佳范围<0.2mg/L）
        Double ammoniaN = environmentalFactor.getAmmoniaNitrogen();
        double ammoniaNitrogen = ammoniaN != null ? ammoniaN : 0.1; // 默认最佳氨氮值
        if (ammoniaNitrogen > 1.0) {
            baseCoefficient *= 0.5;
        } else if (ammoniaNitrogen > 0.5) {
            baseCoefficient *= 0.7;
        } else if (ammoniaNitrogen > 0.2) {
            baseCoefficient *= 0.9;
        }

        return baseCoefficient;
    }

    @Override
    public List<Map<String, Object>> generateDensityAdjustmentSuggestions(Long areaId) {
        List<Map<String, Object>> suggestions = new ArrayList<>();

        // 获取所有启用的养殖区域
        QueryWrapper<BreedingArea> areaQueryWrapper = new QueryWrapper<>();
        areaQueryWrapper.eq("status", 1);
        if (areaId != null) {
            areaQueryWrapper.eq("id", areaId);
        }
        List<BreedingArea> breedingAreas = breedingAreaMapper.selectList(areaQueryWrapper);

        for (BreedingArea area : breedingAreas) {
            // 获取实时密度数据
            BreedingDensity realTimeDensity = getRealTimeDensity(area.getId());
            if (realTimeDensity == null) {
                continue;
            }

            // 获取密度标准
            BreedDensityStandard densityStandard = getBreedDensityStandard(realTimeDensity.getBreedType(), 2);
            if (densityStandard == null) {
                continue;
            }

            // 获取最新环境因素
            QueryWrapper<EnvironmentalFactor> envQueryWrapper = new QueryWrapper<>();
            envQueryWrapper.eq("area_id", area.getId());
            envQueryWrapper.eq("status", 1);
            envQueryWrapper.orderByDesc("monitor_time");
            envQueryWrapper.last("LIMIT 1");
            EnvironmentalFactor latestEnvFactor = environmentalFactorMapper.selectOne(envQueryWrapper);

            double influenceCoefficient = 1.0;
            if (latestEnvFactor != null) {
                influenceCoefficient = calculateDensityInfluenceCoefficient(latestEnvFactor);
            }

            // 计算实际最大允许密度（考虑环境因素）
            double actualMaxDensity = densityStandard.getMaxDensity() * influenceCoefficient;
            double currentDensity = realTimeDensity.getDensity();

            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("areaId", area.getId());
            suggestion.put("areaName", area.getAreaName());
            suggestion.put("currentDensity", currentDensity);
            suggestion.put("maxDensity", actualMaxDensity);

            // 生成建议
            if (currentDensity > actualMaxDensity) {
                suggestion.put("severity", "high");
                double reduceAmount = currentDensity - actualMaxDensity;
                suggestion.put("content", String.format("当前密度已超过最大允许值，建议立即减少%.0f尾/立方米", reduceAmount));
            } else if (currentDensity > actualMaxDensity * 0.85) {
                suggestion.put("severity", "medium");
                double reduceAmount = currentDensity - actualMaxDensity * 0.85;
                suggestion.put("content", String.format("当前密度接近最大允许值，建议适当减少%.0f尾/立方米", reduceAmount));
            } else if (currentDensity < actualMaxDensity * 0.5) {
                suggestion.put("severity", "low");
                double increaseAmount = actualMaxDensity * 0.7 - currentDensity;
                suggestion.put("content", String.format("当前密度偏低，可考虑增加%.0f尾/立方米以提高产量", increaseAmount));
            } else {
                suggestion.put("severity", "normal");
                suggestion.put("content", "当前密度在合理范围内，继续保持");
            }

            suggestions.add(suggestion);
        }

        return suggestions;
    }

    @Override
    public Map<String, Object> importBreedingAreaData(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // 从第二行开始读取数据（第一行为标题行）
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) {
                    continue;
                }

                try {
                    // 创建养殖区域实体
                    BreedingArea area = new BreedingArea();
                    
                    // 设置区域名称
                    Cell areaNameCell = row.getCell(0);
                    if (areaNameCell != null) {
                        area.setAreaName(areaNameCell.getStringCellValue().trim());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：区域名称不能为空");
                    }
                    
                    // 设置区域编码
                    Cell areaCodeCell = row.getCell(1);
                    if (areaCodeCell != null) {
                        area.setAreaCode(areaCodeCell.getStringCellValue().trim());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：区域编码不能为空");
                    }
                    
                    // 设置区域类型
                    Cell areaTypeCell = row.getCell(2);
                    if (areaTypeCell != null) {
                        String areaTypeStr = areaTypeCell.getStringCellValue().trim();
                        if ("养殖区".equals(areaTypeStr)) {
                            area.setAreaType(1);
                        } else if ("禁养区".equals(areaTypeStr)) {
                            area.setAreaType(2);
                        } else if ("限养区".equals(areaTypeStr)) {
                            area.setAreaType(3);
                        } else {
                            throw new RuntimeException("第" + (rowNum + 1) + "行：区域类型无效，必须为养殖区、禁养区或限养区");
                        }
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：区域类型不能为空");
                    }
                    
                    // 设置面积
                    Cell areaCell = row.getCell(3);
                    if (areaCell != null) {
                        area.setArea(areaCell.getNumericCellValue());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：面积不能为空");
                    }
                    
                    // 设置最大养殖密度
                    Cell maxDensityCell = row.getCell(4);
                    if (maxDensityCell != null) {
                        area.setMaxDensity((int) maxDensityCell.getNumericCellValue());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：最大养殖密度不能为空");
                    }
                    
                    // 设置负责人
                    Cell responsiblePersonCell = row.getCell(5);
                    if (responsiblePersonCell != null) {
                        area.setResponsiblePerson(responsiblePersonCell.getStringCellValue().trim());
                    }
                    
                    // 设置联系电话
                    Cell phoneCell = row.getCell(6);
                    if (phoneCell != null) {
                        area.setPhone(phoneCell.getStringCellValue().trim());
                    }
                    
                    // 设置默认状态为启用
                    area.setStatus(1);
                    
                    // 验证区域编码是否已存在
                    QueryWrapper<BreedingArea> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("area_code", area.getAreaCode());
                    if (breedingAreaMapper.selectOne(queryWrapper) != null) {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：区域编码已存在");
                    }
                    
                    // 保存数据
                    breedingAreaMapper.insert(area);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errorMessages.add(e.getMessage());
                }
            }
        } catch (IOException e) {
            result.put("success", false);
            result.put("message", "文件读取失败：" + e.getMessage());
            return result;
        }

        result.put("success", true);
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errorMessages", errorMessages);
        result.put("message", "数据导入完成，成功" + successCount + "条，失败" + failCount + "条");
        
        return result;
    }

    @Override
    public Map<String, Object> importDensityStandardData(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // 从第二行开始读取数据（第一行为标题行）
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) {
                    continue;
                }

                try {
                    // 创建养殖密度标准实体
                    BreedDensityStandard standard = new BreedDensityStandard();
                    
                    // 设置养殖品种
                    Cell breedTypeCell = row.getCell(0);
                    if (breedTypeCell != null) {
                        standard.setBreedType(breedTypeCell.getStringCellValue().trim());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：养殖品种不能为空");
                    }
                    
                    // 设置品种名称
                    Cell breedNameCell = row.getCell(1);
                    if (breedNameCell != null) {
                        standard.setBreedName(breedNameCell.getStringCellValue().trim());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：品种名称不能为空");
                    }
                    
                    // 设置生长阶段
                    Cell growthStageCell = row.getCell(2);
                    if (growthStageCell != null) {
                        String growthStageStr = growthStageCell.getStringCellValue().trim();
                        if ("幼苗".equals(growthStageStr)) {
                            standard.setGrowthStage(1);
                        } else if ("成长期".equals(growthStageStr)) {
                            standard.setGrowthStage(2);
                        } else if ("成熟期".equals(growthStageStr)) {
                            standard.setGrowthStage(3);
                        } else {
                            throw new RuntimeException("第" + (rowNum + 1) + "行：生长阶段无效，必须为幼苗、成长期或成熟期");
                        }
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：生长阶段不能为空");
                    }
                    
                    // 设置最小建议密度
                    Cell minDensityCell = row.getCell(3);
                    if (minDensityCell != null) {
                        standard.setMinDensity(minDensityCell.getNumericCellValue());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：最小建议密度不能为空");
                    }
                    
                    // 设置最大建议密度
                    Cell maxDensityCell = row.getCell(4);
                    if (maxDensityCell != null) {
                        standard.setMaxDensity(maxDensityCell.getNumericCellValue());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：最大建议密度不能为空");
                    }
                    
                    // 设置最佳密度
                    Cell optimalDensityCell = row.getCell(5);
                    if (optimalDensityCell != null) {
                        standard.setOptimalDensity(optimalDensityCell.getNumericCellValue());
                    } else {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：最佳密度不能为空");
                    }
                    
                    // 设置说明
                    Cell descriptionCell = row.getCell(6);
                    if (descriptionCell != null) {
                        standard.setDescription(descriptionCell.getStringCellValue().trim());
                    }
                    
                    // 设置默认状态为启用
                    standard.setStatus(1);
                    
                    // 验证是否已存在相同条件的密度标准
                    QueryWrapper<BreedDensityStandard> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("breed_type", standard.getBreedType());
                    queryWrapper.eq("growth_stage", standard.getGrowthStage());
                    if (breedDensityStandardMapper.selectOne(queryWrapper) != null) {
                        throw new RuntimeException("第" + (rowNum + 1) + "行：该养殖品种和生长阶段的密度标准已存在");
                    }
                    
                    // 保存数据
                    breedDensityStandardMapper.insert(standard);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errorMessages.add(e.getMessage());
                }
            }
        } catch (IOException e) {
            result.put("success", false);
            result.put("message", "文件读取失败：" + e.getMessage());
            return result;
        }

        result.put("success", true);
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errorMessages", errorMessages);
        result.put("message", "密度标准数据导入完成，成功" + successCount + "条，失败" + failCount + "条");
        
        return result;
    }

    @Override
    public Map<String, Object> integrateAreaData(Long areaId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                result.put("success", false);
                result.put("message", "养殖区域不存在");
                return result;
            }
            
            // 获取该区域的实时密度数据
            BreedingDensity realTimeDensity = getRealTimeDensity(areaId);
            
            // 获取该区域的环境因素数据
            QueryWrapper<EnvironmentalFactor> envQueryWrapper = new QueryWrapper<>();
            envQueryWrapper.eq("area_id", areaId);
            envQueryWrapper.eq("status", 1);
            envQueryWrapper.orderByDesc("monitor_time");
            envQueryWrapper.last("LIMIT 1");
            EnvironmentalFactor latestEnvFactor = environmentalFactorMapper.selectOne(envQueryWrapper);
            
            // 获取该区域养殖品种的密度标准
            String breedType = realTimeDensity != null ? realTimeDensity.getBreedType() : null;
            BreedDensityStandard densityStandard = null;
            if (breedType != null) {
                densityStandard = getBreedDensityStandard(breedType, 2); // 默认使用成长期标准
            }
            
            // 计算整合后的信息
            Map<String, Object> integratedData = new HashMap<>();
            integratedData.put("areaInfo", area);
            integratedData.put("realTimeDensity", realTimeDensity);
            integratedData.put("environmentalFactor", latestEnvFactor);
            integratedData.put("densityStandard", densityStandard);
            
            // 计算密度影响系数和实际最大允许密度
            if (latestEnvFactor != null && densityStandard != null) {
                double influenceCoefficient = calculateDensityInfluenceCoefficient(latestEnvFactor);
                double actualMaxDensity = densityStandard.getMaxDensity() * influenceCoefficient;
                integratedData.put("densityInfluenceCoefficient", influenceCoefficient);
                integratedData.put("actualMaxDensity", actualMaxDensity);
                
                // 评估当前密度状态
                if (realTimeDensity != null) {
                    double currentDensity = realTimeDensity.getDensity();
                    if (currentDensity > actualMaxDensity) {
                        integratedData.put("densityStatus", "exceed");
                        integratedData.put("densityStatusDesc", "密度超标");
                    } else if (currentDensity > actualMaxDensity * 0.85) {
                        integratedData.put("densityStatus", "warning");
                        integratedData.put("densityStatusDesc", "密度预警");
                    } else {
                        integratedData.put("densityStatus", "normal");
                        integratedData.put("densityStatusDesc", "密度正常");
                    }
                }
            }
            
            result.put("success", true);
            result.put("data", integratedData);
            result.put("message", "数据整合完成");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "数据整合失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> calculateBreedingDensity(Long areaId, Integer currentCount, EnvironmentalFactor environmentalFactor) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                result.put("success", false);
                result.put("message", "养殖区域不存在");
                return result;
            }
            
            // 获取该区域养殖品种的密度标准
            String breedType = null;
            // 如果没有提供环境因素，尝试从最新数据获取
            if (environmentalFactor == null) {
                QueryWrapper<EnvironmentalFactor> envQueryWrapper = new QueryWrapper<>();
                envQueryWrapper.eq("area_id", areaId);
                envQueryWrapper.eq("status", 1);
                envQueryWrapper.orderByDesc("monitor_time");
                envQueryWrapper.last("LIMIT 1");
                environmentalFactor = environmentalFactorMapper.selectOne(envQueryWrapper);
            }
            
            // 如果没有提供当前养殖数量，尝试从最新数据获取
            if (currentCount == null) {
                BreedingDensity realTimeDensity = getRealTimeDensity(areaId);
                if (realTimeDensity != null) {
                    currentCount = realTimeDensity.getCurrentCount();
                    breedType = realTimeDensity.getBreedType();
                }
            }
            
            // 计算基础密度（尾/立方米）
            double baseDensity = 0;
            if (currentCount != null && area.getArea() != null && area.getArea() > 0) {
                // 假设养殖水深为3米（实际应用中应从数据库获取）
                double waterDepth = 3.0;
                double volume = area.getArea() * waterDepth;
                baseDensity = currentCount / volume;
            }
            
            // 计算环境因素影响系数
            double influenceCoefficient = 1.0;
            if (environmentalFactor != null) {
                influenceCoefficient = calculateDensityInfluenceCoefficient(environmentalFactor);
            }
            
            // 计算实际密度（考虑环境因素）
            double actualDensity = baseDensity;
            
            // 获取密度标准
            BreedDensityStandard densityStandard = null;
            if (breedType != null) {
                densityStandard = getBreedDensityStandard(breedType, 2); // 默认使用成长期标准
            }
            
            // 计算密度评估
            String densityStatus = "unknown";
            String densityStatusDesc = "未知状态";
            
            double actualMaxDensity = 1000.0; // 默认最大密度
            double actualMinDensity = 100.0; // 默认最小密度
            
            // 如果有密度标准，使用标准值
            if (densityStandard != null) {
                actualMaxDensity = densityStandard.getMaxDensity() * influenceCoefficient;
                actualMinDensity = densityStandard.getMinDensity() * influenceCoefficient;
            } 
            // 否则使用区域设置的最大密度
            else if (area.getMaxDensity() != null) {
                actualMaxDensity = area.getMaxDensity() * influenceCoefficient;
                actualMinDensity = actualMaxDensity * 0.3; // 假设最小密度为最大密度的30%
            }
            
            // 计算密度状态
            if (actualDensity > actualMaxDensity) {
                densityStatus = "exceed";
                densityStatusDesc = "密度超标";
            } else if (actualDensity > actualMaxDensity * 0.85) {
                densityStatus = "warning";
                densityStatusDesc = "密度预警";
            } else if (actualDensity < actualMinDensity) {
                densityStatus = "low";
                densityStatusDesc = "密度偏低";
            } else {
                densityStatus = "normal";
                densityStatusDesc = "密度正常";
            }
            
            // 构建结果
            result.put("success", true);
            result.put("areaId", areaId);
            result.put("areaName", area.getAreaName());
            result.put("currentCount", currentCount);
            result.put("baseDensity", baseDensity);
            result.put("densityInfluenceCoefficient", influenceCoefficient);
            result.put("actualDensity", actualDensity);
            result.put("densityStatus", densityStatus);
            result.put("densityStatusDesc", densityStatusDesc);
            result.put("environmentalFactor", environmentalFactor);
            result.put("densityStandard", densityStandard);
            result.put("message", "密度计算完成");
            
            // 检查密度并触发报警
            if ("exceed".equals(densityStatus) || "warning".equals(densityStatus)) {
                // 获取最大允许密度
                double maxAllowedDensity = densityStandard != null ? 
                    densityStandard.getMaxDensity() * influenceCoefficient : 
                    area.getMaxDensity() != null ? area.getMaxDensity() : 1000.0;
                
                // 检查密度是否超过阈值
                if (actualDensity > maxAllowedDensity) {
                    // 触发报警
                    Map<String, Object> alarmResult = alarmService.checkDensityAndAlarm(area, actualDensity);
                    result.put("alarm", alarmResult);
                }
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "密度计算失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 模拟向投喂设备发送控制指令
     * @param areaId 养殖区域ID
     * @param command 控制命令（pause/continue）
     * @return 执行结果
     */
    private Map<String, Object> sendFeedingDeviceCommand(Long areaId, String command) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 模拟设备通信延迟
            Thread.sleep(300);
            
            // 实际项目中应通过MQTT或其他协议与设备通信
            System.out.println("向区域" + areaId + "的投喂设备发送指令：" + command);
            
            // 模拟设备响应
            boolean success = true;
            String message = "";
            
            if ("pause".equals(command)) {
                message = "投喂设备已暂停运行";
            } else if ("continue".equals(command)) {
                message = "投喂设备已恢复运行";
            }
            
            result.put("success", success);
            result.put("message", message);
            result.put("deviceId", "FEEDING-" + areaId);
            result.put("command", command);
            result.put("timestamp", LocalDateTime.now());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "设备控制失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 模拟向养殖户APP推送预警
     * @param areaId 养殖区域ID
     * @param currentDensity 当前密度
     * @param threshold 密度阈值
     * @return 推送结果
     */
    private Map<String, Object> pushFarmerAppAlert(Long areaId, double currentDensity, double threshold) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 模拟APP推送延迟
            Thread.sleep(200);
            
            // 实际项目中应通过推送服务（如极光推送）发送
            System.out.println("向区域" + areaId + "的养殖户发送密度预警");
            
            // 生成建议调整措施
            double exceedAmount = currentDensity - threshold;
            String suggestion = String.format("当前密度(%.1f尾/立方米)已超过阈值(%.1f尾/立方米)，建议减少%.1f尾/立方米", 
                    currentDensity, threshold, exceedAmount);
            
            result.put("success", true);
            result.put("message", "预警推送成功");
            result.put("areaId", areaId);
            result.put("currentDensity", currentDensity);
            result.put("threshold", threshold);
            result.put("suggestion", suggestion);
            result.put("pushTime", LocalDateTime.now());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "预警推送失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> evaluateDensityStatus(Long areaId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                result.put("success", false);
                result.put("message", "养殖区域不存在");
                return result;
            }
            
            // 获取实时密度数据
            BreedingDensity realTimeDensity = getRealTimeDensity(areaId);
            if (realTimeDensity == null) {
                result.put("success", false);
                result.put("message", "没有找到实时密度数据");
                return result;
            }
            
            // 获取环境因素数据
            QueryWrapper<EnvironmentalFactor> envQueryWrapper = new QueryWrapper<>();
            envQueryWrapper.eq("area_id", areaId);
            envQueryWrapper.eq("status", 1);
            envQueryWrapper.orderByDesc("monitor_time");
            envQueryWrapper.last("LIMIT 1");
            EnvironmentalFactor latestEnvFactor = environmentalFactorMapper.selectOne(envQueryWrapper);
            
            // 获取密度标准
            BreedDensityStandard densityStandard = getBreedDensityStandard(realTimeDensity.getBreedType(), 2); // 默认使用成长期标准
            if (densityStandard == null) {
                result.put("success", false);
                result.put("message", "没有找到该养殖品种的密度标准");
                return result;
            }
            
            // 计算密度影响系数
            double influenceCoefficient = 1.0;
            if (latestEnvFactor != null) {
                influenceCoefficient = calculateDensityInfluenceCoefficient(latestEnvFactor);
            }
            
            // 计算实际密度和最大允许密度
            double actualDensity = realTimeDensity.getDensity();
            double actualMaxDensity = densityStandard.getMaxDensity() * influenceCoefficient;
            double actualMinDensity = densityStandard.getMinDensity() * influenceCoefficient;
            double optimalDensity = densityStandard.getOptimalDensity() * influenceCoefficient;
            
            // 评估密度状态
            Map<String, Object> evaluation = new HashMap<>();
            evaluation.put("currentDensity", actualDensity);
            evaluation.put("maxAllowedDensity", actualMaxDensity);
            evaluation.put("minAllowedDensity", actualMinDensity);
            evaluation.put("optimalDensity", optimalDensity);
            evaluation.put("densityInfluenceCoefficient", influenceCoefficient);
            
            String status = "normal";
            String statusDesc = "密度正常";
            double deviationRatio = 0;
            
            if (actualDensity > actualMaxDensity) {
                status = "exceed";
                statusDesc = "密度超标";
                deviationRatio = (actualDensity - actualMaxDensity) / actualMaxDensity * 100;
                
                // 触发自动控制措施：向投喂设备发送暂停指令
                Map<String, Object> deviceControlResult = sendFeedingDeviceCommand(areaId, "pause");
                evaluation.put("deviceControl", deviceControlResult);
                
                // 向养殖户APP推送预警
                Map<String, Object> appAlertResult = pushFarmerAppAlert(areaId, actualDensity, actualMaxDensity);
                evaluation.put("appAlert", appAlertResult);
                
            } else if (actualDensity > actualMaxDensity * 0.85) {
                status = "warning";
                statusDesc = "密度预警";
                deviationRatio = (actualDensity - actualMaxDensity * 0.85) / (actualMaxDensity * 0.15) * 100;
                
                // 仅推送预警，不进行自动控制
                Map<String, Object> appAlertResult = pushFarmerAppAlert(areaId, actualDensity, actualMaxDensity);
                evaluation.put("appAlert", appAlertResult);
                
            } else if (actualDensity < actualMinDensity) {
                status = "low";
                statusDesc = "密度偏低";
                deviationRatio = (actualMinDensity - actualDensity) / actualMinDensity * 100;
            } else {
                // 计算与最优密度的偏差
                deviationRatio = Math.abs(actualDensity - optimalDensity) / optimalDensity * 100;
            }
            
            evaluation.put("status", status);
            evaluation.put("statusDesc", statusDesc);
            evaluation.put("deviationRatio", Math.round(deviationRatio * 100) / 100.0);
            
            // 生成改进建议
            List<String> suggestions = new ArrayList<>();
            if (status.equals("exceed")) {
                suggestions.add(String.format("当前密度超过最大允许值的%.1f%%，建议立即减少养殖数量或扩大养殖面积", deviationRatio));
                suggestions.add("检查环境因素，改善水质条件以提高密度承载能力");
                suggestions.add("系统已自动暂停投喂设备，请及时处理");
            } else if (status.equals("warning")) {
                suggestions.add(String.format("当前密度已达到最大允许值的%.1f%%，建议密切关注密度变化", actualDensity / actualMaxDensity * 100));
                suggestions.add("考虑调整投喂量和换水频率，维持良好的养殖环境");
            } else if (status.equals("low")) {
                suggestions.add(String.format("当前密度低于最小建议值的%.1f%%，可以适当增加养殖数量以提高产量", deviationRatio));
                suggestions.add("检查养殖品种的生长情况，确保增加密度不会影响生长速度");
            } else {
                suggestions.add("当前密度处于合理范围内，继续维持现有养殖管理措施");
                suggestions.add(String.format("当前密度与最优密度偏差%.1f%%，可以微调养殖数量以达到最佳经济效益", deviationRatio));
            }
            
            evaluation.put("suggestions", suggestions);
            
            // 保存评估结果（实际应用中应保存到数据库）
            
            result.put("success", true);
            result.put("areaId", areaId);
            result.put("areaName", area.getAreaName());
            result.put("evaluation", evaluation);
            result.put("message", "密度评估完成");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "密度评估失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> predictDensityTrend(Long areaId, int days) {
        List<Map<String, Object>> predictions = new ArrayList<>();
        
        try {
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                // 返回空列表表示预测失败
                return predictions;
            }
            
            // 获取当前密度数据
            BreedingDensity realTimeDensity = getRealTimeDensity(areaId);
            if (realTimeDensity == null) {
                // 返回空列表表示预测失败
                return predictions;
            }
            
            // 获取密度标准
            BreedDensityStandard densityStandard = getBreedDensityStandard(realTimeDensity.getBreedType(), 2); // 默认使用成长期标准
            if (densityStandard == null) {
                // 返回空列表表示预测失败
                return predictions;
            }
            
            // 获取历史环境因素数据，用于预测未来环境趋势
            QueryWrapper<EnvironmentalFactor> envQueryWrapper = new QueryWrapper<>();
            envQueryWrapper.eq("area_id", areaId);
            envQueryWrapper.eq("status", 1);
            envQueryWrapper.orderByDesc("monitor_time");
            envQueryWrapper.last("LIMIT 7"); // 获取最近7天的环境数据
            List<EnvironmentalFactor> historyEnvFactors = environmentalFactorMapper.selectList(envQueryWrapper);
            
            // 计算环境因素平均值，用于预测
            EnvironmentalFactor avgEnvFactor = new EnvironmentalFactor();
            if (!historyEnvFactors.isEmpty()) {
                double avgWaterTemp = 0;
                double avgDissolvedOxygen = 0;
                double avgPhValue = 0;
                double avgSalinity = 0;
                double avgAmmoniaNitrogen = 0;
                double avgNitriteNitrogen = 0;
                
                for (EnvironmentalFactor factor : historyEnvFactors) {
                    avgWaterTemp += factor.getWaterTemperature() != null ? factor.getWaterTemperature() : 0;
                    avgDissolvedOxygen += factor.getDissolvedOxygen() != null ? factor.getDissolvedOxygen() : 0;
                    avgPhValue += factor.getPhValue() != null ? factor.getPhValue() : 0;
                    avgSalinity += factor.getSalinity() != null ? factor.getSalinity() : 0;
                    avgAmmoniaNitrogen += factor.getAmmoniaNitrogen() != null ? factor.getAmmoniaNitrogen() : 0;
                    avgNitriteNitrogen += factor.getNitriteNitrogen() != null ? factor.getNitriteNitrogen() : 0;
                }
                
                int count = historyEnvFactors.size();
                avgEnvFactor.setWaterTemperature(avgWaterTemp / count);
                avgEnvFactor.setDissolvedOxygen(avgDissolvedOxygen / count);
                avgEnvFactor.setPhValue(avgPhValue / count);
                avgEnvFactor.setSalinity(avgSalinity / count);
                avgEnvFactor.setAmmoniaNitrogen(avgAmmoniaNitrogen / count);
                avgEnvFactor.setNitriteNitrogen(avgNitriteNitrogen / count);
            }
            
            // 计算环境因素影响系数
            double influenceCoefficient = 1.0;
            if (avgEnvFactor.getWaterTemperature() != null) {
                influenceCoefficient = calculateDensityInfluenceCoefficient(avgEnvFactor);
            }
            
            // 获取当前密度
            double currentDensity = realTimeDensity.getDensity();
            
            // 假设每天密度增长率为0.5%（实际应用中应基于历史数据和养殖品种生长模型计算）
            double dailyGrowthRate = 0.005;
            
            // 预测未来几天的密度变化
            LocalDateTime currentDate = LocalDateTime.now();
            for (int i = 0; i < days; i++) {
                Map<String, Object> prediction = new HashMap<>();
                LocalDateTime predictDate = currentDate.plusDays(i + 1);
                
                // 计算预测密度
                double predictedDensity = currentDensity * Math.pow(1 + dailyGrowthRate, i + 1);
                
                // 计算实际最大允许密度
                double actualMaxDensity = densityStandard.getMaxDensity() * influenceCoefficient;
                
                // 预测密度状态
                String densityStatus = "normal";
                String densityStatusDesc = "密度正常";
                if (predictedDensity > actualMaxDensity) {
                    densityStatus = "exceed";
                    densityStatusDesc = "密度超标";
                } else if (predictedDensity > actualMaxDensity * 0.85) {
                    densityStatus = "warning";
                    densityStatusDesc = "密度预警";
                }
                
                // 构建预测结果
                prediction.put("date", predictDate);
                prediction.put("predictedDensity", Math.round(predictedDensity * 100) / 100.0);
                prediction.put("maxAllowedDensity", Math.round(actualMaxDensity * 100) / 100.0);
                prediction.put("densityStatus", densityStatus);
                prediction.put("densityStatusDesc", densityStatusDesc);
                
                predictions.add(prediction);
            }
            
        } catch (Exception e) {
            // 预测失败，返回空列表
            return predictions;
        }
        
        return predictions;
    }
    
    @Override
    public List<BreedingDensity> queryBreedingDensity(Long areaId, String breedType, LocalDateTime startTime, LocalDateTime endTime) {
        QueryWrapper<BreedingDensity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        
        if (areaId != null) {
            queryWrapper.eq("area_id", areaId);
        }
        
        if (!ObjectUtils.isEmpty(breedType)) {
            queryWrapper.eq("breed_type", breedType);
        }
        
        if (startTime != null) {
            queryWrapper.ge("monitor_time", startTime);
        }
        
        if (endTime != null) {
            queryWrapper.le("monitor_time", endTime);
        }
        
        queryWrapper.orderByDesc("monitor_time");
        
        return breedingDensityMapper.selectList(queryWrapper);
    }
    
    @Override
    public Map<String, Object> analyzeDensityEnvironmentCorrelation(Long areaId, LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                result.put("success", false);
                result.put("message", "养殖区域不存在");
                return result;
            }
            
            // 获取该区域的密度数据
            QueryWrapper<BreedingDensity> densityQuery = new QueryWrapper<>();
            densityQuery.eq("area_id", areaId);
            densityQuery.eq("status", 1);
            if (startTime != null) {
                densityQuery.ge("monitor_time", startTime);
            }
            if (endTime != null) {
                densityQuery.le("monitor_time", endTime);
            }
            densityQuery.orderByAsc("monitor_time");
            List<BreedingDensity> densityList = breedingDensityMapper.selectList(densityQuery);
            
            if (densityList.isEmpty()) {
                result.put("success", false);
                result.put("message", "该时间段内没有密度数据");
                return result;
            }
            
            // 获取该区域的环境因素数据
            QueryWrapper<EnvironmentalFactor> envQuery = new QueryWrapper<>();
            envQuery.eq("area_id", areaId);
            envQuery.eq("status", 1);
            if (startTime != null) {
                envQuery.ge("monitor_time", startTime);
            }
            if (endTime != null) {
                envQuery.le("monitor_time", endTime);
            }
            envQuery.orderByAsc("monitor_time");
            List<EnvironmentalFactor> envList = environmentalFactorMapper.selectList(envQuery);
            
            if (envList.isEmpty()) {
                result.put("success", false);
                result.put("message", "该时间段内没有环境因素数据");
                return result;
            }
            
            // 计算相关性系数（简化实现，实际应用中应使用更精确的统计方法）
            Map<String, Double> correlations = new HashMap<>();
            
            // 水温与密度的相关性
            double waterTempCorr = calculateCorrelation(densityList, envList, "waterTemperature");
            correlations.put("waterTemperature", Math.round(waterTempCorr * 100) / 100.0);
            
            // 溶氧量与密度的相关性
            double doCorr = calculateCorrelation(densityList, envList, "dissolvedOxygen");
            correlations.put("dissolvedOxygen", Math.round(doCorr * 100) / 100.0);
            
            // pH值与密度的相关性
            double phCorr = calculateCorrelation(densityList, envList, "phValue");
            correlations.put("phValue", Math.round(phCorr * 100) / 100.0);
            
            // 氨氮与密度的相关性
            double ammoniaCorr = calculateCorrelation(densityList, envList, "ammoniaNitrogen");
            correlations.put("ammoniaNitrogen", Math.round(ammoniaCorr * 100) / 100.0);
            
            // 亚硝酸盐与密度的相关性
            double nitriteCorr = calculateCorrelation(densityList, envList, "nitriteNitrogen");
            correlations.put("nitriteNitrogen", Math.round(nitriteCorr * 100) / 100.0);
            
            // 盐度与密度的相关性
            double salinityCorr = calculateCorrelation(densityList, envList, "salinity");
            correlations.put("salinity", Math.round(salinityCorr * 100) / 100.0);
            
            // 构建结果
            result.put("success", true);
            result.put("areaId", areaId);
            result.put("areaName", area.getAreaName());
            result.put("correlations", correlations);
            result.put("message", "相关性分析完成");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "相关性分析失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 计算两个变量之间的相关性系数（简化实现）
     */
    private double calculateCorrelation(List<BreedingDensity> densityList, List<EnvironmentalFactor> envList, String envFieldName) {
        // 简化实现，实际应用中应使用皮尔逊相关系数或其他统计方法
        // 这里假设每个密度数据都有对应的环境数据，且时间戳对齐
        int minSize = Math.min(densityList.size(), envList.size());
        if (minSize < 2) {
            return 0.0;
        }
        
        // 计算平均值
        double avgDensity = 0.0;
        double avgEnv = 0.0;
        
        for (int i = 0; i < minSize; i++) {
            avgDensity += densityList.get(i).getDensity();
            avgEnv += getEnvFieldValue(envList.get(i), envFieldName);
        }
        
        avgDensity /= minSize;
        avgEnv /= minSize;
        
        // 计算协方差和标准差
        double covariance = 0.0;
        double varDensity = 0.0;
        double varEnv = 0.0;
        
        for (int i = 0; i < minSize; i++) {
            double densityDiff = densityList.get(i).getDensity() - avgDensity;
            double envDiff = getEnvFieldValue(envList.get(i), envFieldName) - avgEnv;
            
            covariance += densityDiff * envDiff;
            varDensity += densityDiff * densityDiff;
            varEnv += envDiff * envDiff;
        }
        
        if (varDensity == 0 || varEnv == 0) {
            return 0.0;
        }
        
        // 计算皮尔逊相关系数
        return covariance / Math.sqrt(varDensity * varEnv);
    }
    
    /**
     * 获取环境因素对象的指定字段值
     */
    private double getEnvFieldValue(EnvironmentalFactor env, String fieldName) {
        switch (fieldName) {
            case "waterTemperature":
                return env.getWaterTemperature() != null ? env.getWaterTemperature() : 0.0;
            case "dissolvedOxygen":
                return env.getDissolvedOxygen() != null ? env.getDissolvedOxygen() : 0.0;
            case "phValue":
                return env.getPhValue() != null ? env.getPhValue() : 0.0;
            case "ammoniaNitrogen":
                return env.getAmmoniaNitrogen() != null ? env.getAmmoniaNitrogen() : 0.0;
            case "nitriteNitrogen":
                return env.getNitriteNitrogen() != null ? env.getNitriteNitrogen() : 0.0;
            case "salinity":
                return env.getSalinity() != null ? env.getSalinity() : 0.0;
            default:
                return 0.0;
        }
    }
    
    @Override
    public List<Map<String, Object>> detectDensityAnomalies(Long areaId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Map<String, Object>> anomalies = new ArrayList<>();
        
        try {
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                return anomalies;
            }
            
            // 获取该区域的密度数据
            QueryWrapper<BreedingDensity> densityQuery = new QueryWrapper<>();
            densityQuery.eq("area_id", areaId);
            densityQuery.eq("status", 1);
            if (startTime != null) {
                densityQuery.ge("monitor_time", startTime);
            }
            if (endTime != null) {
                densityQuery.le("monitor_time", endTime);
            }
            densityQuery.orderByAsc("monitor_time");
            List<BreedingDensity> densityList = breedingDensityMapper.selectList(densityQuery);
            
            if (densityList.size() < 3) {
                return anomalies;
            }
            
            // 计算密度平均值和标准差
            double avgDensity = 0.0;
            for (BreedingDensity density : densityList) {
                avgDensity += density.getDensity();
            }
            avgDensity /= densityList.size();
            
            double stdDev = 0.0;
            for (BreedingDensity density : densityList) {
                double diff = density.getDensity() - avgDensity;
                stdDev += diff * diff;
            }
            stdDev = Math.sqrt(stdDev / densityList.size());
            
            // 使用3σ原则检测异常值
            double threshold = 3 * stdDev;
            
            for (BreedingDensity density : densityList) {
                double currentDensity = density.getDensity();
                if (Math.abs(currentDensity - avgDensity) > threshold) {
                    Map<String, Object> anomaly = new HashMap<>();
                    anomaly.put("id", density.getId());
                    anomaly.put("areaId", density.getAreaId());
                    anomaly.put("monitorTime", density.getMonitorTime());
                    anomaly.put("density", currentDensity);
                    anomaly.put("averageDensity", Math.round(avgDensity * 100) / 100.0);
                    anomaly.put("deviation", Math.round(Math.abs(currentDensity - avgDensity) * 100) / 100.0);
                    anomaly.put("threshold", Math.round(threshold * 100) / 100.0);
                    anomaly.put("status", currentDensity > avgDensity ? "too_high" : "too_low");
                    anomalies.add(anomaly);
                }
            }
            
        } catch (Exception e) {
            // 异常检测失败，返回空列表
            return anomalies;
        }
        
        return anomalies;
    }
    
    @Override
    public Map<String, Object> calculateOptimalDensity(Long areaId, EnvironmentalFactor environmentalFactor) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                result.put("success", false);
                result.put("message", "养殖区域不存在");
                return result;
            }
            
            // 如果没有提供环境因素，尝试从最新数据获取
            if (environmentalFactor == null) {
                QueryWrapper<EnvironmentalFactor> envQuery = new QueryWrapper<>();
                envQuery.eq("area_id", areaId);
                envQuery.eq("status", 1);
                envQuery.orderByDesc("monitor_time");
                envQuery.last("LIMIT 1");
                environmentalFactor = environmentalFactorMapper.selectOne(envQuery);
            }
            
            // 获取最新密度数据
            BreedingDensity realTimeDensity = getRealTimeDensity(areaId);
            String breedType = realTimeDensity != null ? realTimeDensity.getBreedType() : null;
            
            if (breedType == null) {
                result.put("success", false);
                result.put("message", "没有找到该区域的养殖品种信息");
                return result;
            }
            
            // 获取密度标准
            BreedDensityStandard densityStandard = getBreedDensityStandard(breedType, 2); // 默认使用成长期标准
            if (densityStandard == null) {
                result.put("success", false);
                result.put("message", "没有找到该养殖品种的密度标准");
                return result;
            }
            
            // 计算环境因素影响系数
            double influenceCoefficient = 1.0;
            if (environmentalFactor != null) {
                influenceCoefficient = calculateDensityInfluenceCoefficient(environmentalFactor);
            }
            
            // 计算最优密度（考虑环境因素的影响）
            double optimalDensity = densityStandard.getOptimalDensity() * influenceCoefficient;
            double minAllowedDensity = densityStandard.getMinDensity() * influenceCoefficient;
            double maxAllowedDensity = densityStandard.getMaxDensity() * influenceCoefficient;
            
            // 当前密度
            double currentDensity = realTimeDensity != null ? realTimeDensity.getDensity() : 0.0;
            
            // 密度调整建议
            List<String> suggestions = new ArrayList<>();
            if (currentDensity > maxAllowedDensity) {
                double reduceAmount = currentDensity - maxAllowedDensity;
                suggestions.add(String.format("当前密度超过最大允许值%.0f尾/立方米，建议立即减少%.0f尾/立方米", maxAllowedDensity, reduceAmount));
            } else if (currentDensity > optimalDensity * 1.1) {
                double reduceAmount = currentDensity - optimalDensity;
                suggestions.add(String.format("当前密度高于最优值，建议减少%.0f尾/立方米以达到最优密度%.0f尾/立方米", reduceAmount, optimalDensity));
            } else if (currentDensity < optimalDensity * 0.9) {
                double increaseAmount = optimalDensity - currentDensity;
                suggestions.add(String.format("当前密度低于最优值，建议增加%.0f尾/立方米以达到最优密度%.0f尾/立方米", increaseAmount, optimalDensity));
            } else {
                suggestions.add("当前密度在最优范围内，继续保持现有养殖管理措施");
            }
            
            // 构建结果
            result.put("success", true);
            result.put("areaId", areaId);
            result.put("areaName", area.getAreaName());
            result.put("breedType", breedType);
            result.put("optimalDensity", Math.round(optimalDensity * 100) / 100.0);
            result.put("minAllowedDensity", Math.round(minAllowedDensity * 100) / 100.0);
            result.put("maxAllowedDensity", Math.round(maxAllowedDensity * 100) / 100.0);
            result.put("currentDensity", Math.round(currentDensity * 100) / 100.0);
            result.put("densityInfluenceCoefficient", Math.round(influenceCoefficient * 100) / 100.0);
            result.put("environmentalFactor", environmentalFactor);
            result.put("suggestions", suggestions);
            result.put("message", "最优密度计算完成");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "最优密度计算失败：" + e.getMessage());
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> addTestDataAndGenerateSuggestions(Long areaId, Map<String, Object> testData) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证areaId
            if (areaId == null || areaId <= 0) {
                result.put("success", false);
                result.put("message", "养殖区域ID无效");
                return result;
            }
            
            // 获取养殖区域信息
            BreedingArea area = breedingAreaMapper.selectById(areaId);
            if (area == null) {
                result.put("success", false);
                result.put("message", "养殖区域不存在");
                return result;
            }
            
            // 获取实时密度数据
            BreedingDensity realTimeDensity = getRealTimeDensity(areaId);
            if (realTimeDensity == null) {
                result.put("success", false);
                result.put("message", "未找到该区域的实时密度数据");
                return result;
            }
            
            // 从测试数据中获取环境因素
            EnvironmentalFactor environmentalFactor = new EnvironmentalFactor();
            environmentalFactor.setAreaId(areaId);
            
            // 验证和设置水温
            Double waterTemperature = validateDoubleParameter(testData, "waterTemperature", 0.0, 40.0, 25.0);
            environmentalFactor.setWaterTemperature(waterTemperature);
            
            // 验证和设置溶氧量
            Double dissolvedOxygen = validateDoubleParameter(testData, "dissolvedOxygen", 0.0, 20.0, 6.0);
            environmentalFactor.setDissolvedOxygen(dissolvedOxygen);
            
            // 验证和设置pH值
            Double ph = validateDoubleParameter(testData, "ph", 0.0, 14.0, 7.5);
            environmentalFactor.setPhValue(ph);
            
            // 验证和设置盐度
            Double salinity = validateDoubleParameter(testData, "salinity", 0.0, 50.0, 30.0);
            environmentalFactor.setSalinity(salinity);
            
            // 验证和设置氨氮
            Double ammoniaNitrogen = validateDoubleParameter(testData, "ammoniaNitrogen", 0.0, 5.0, 0.2);
            environmentalFactor.setAmmoniaNitrogen(ammoniaNitrogen);
            
            // 验证和设置亚硝酸盐
            Double nitriteNitrogen = validateDoubleParameter(testData, "nitrite", 0.0, 2.0, 0.05);
            environmentalFactor.setNitriteNitrogen(nitriteNitrogen);
            
            environmentalFactor.setMonitorTime(LocalDateTime.now());
            environmentalFactor.setStatus(1);
            
            // 保存测试环境因素数据
            environmentalFactorMapper.insert(environmentalFactor);
            
            // 获取当前养殖数量
            Integer currentCount = validateIntegerParameter(testData, "currentCount", 0, Integer.MAX_VALUE, realTimeDensity.getCurrentCount());
            
            // 计算当前密度
            double currentDensity = currentCount / area.getArea();
            
            // 更新实时密度数据
            realTimeDensity.setCurrentCount(currentCount);
            realTimeDensity.setDensity(currentDensity);
            realTimeDensity.setMonitorTime(LocalDateTime.now());
            this.updateById(realTimeDensity);
            
            // 获取养殖品种的密度标准
            String breedType = realTimeDensity.getBreedType();
            BreedDensityStandard densityStandard = getBreedDensityStandard(breedType, 2); // 默认使用成长期标准
            if (densityStandard == null) {
                result.put("success", false);
                result.put("message", "未找到该养殖品种的密度标准");
                return result;
            }
            
            // 计算密度影响系数
            Double influenceCoefficient = calculateDensityInfluenceCoefficient(environmentalFactor);
            
            // 计算允许的密度范围
            double minAllowedDensity = densityStandard.getMinDensity() * influenceCoefficient;
            double maxAllowedDensity = densityStandard.getMaxDensity() * influenceCoefficient;
            double optimalDensity = densityStandard.getOptimalDensity() * influenceCoefficient;
            
            // 生成建议
            List<String> suggestions = new ArrayList<>();
            if (currentDensity > maxAllowedDensity) {
                double reduceAmount = currentDensity - maxAllowedDensity;
                suggestions.add(String.format("当前密度超过最大允许值%.0f尾/立方米，建议立即减少%.0f尾/立方米", maxAllowedDensity, reduceAmount));
            } else if (currentDensity > optimalDensity * 1.1) {
                double reduceAmount = currentDensity - optimalDensity;
                suggestions.add(String.format("当前密度高于最优值，建议减少%.0f尾/立方米以达到最优密度%.0f尾/立方米", reduceAmount, optimalDensity));
            } else if (currentDensity < optimalDensity * 0.9) {
                double increaseAmount = optimalDensity - currentDensity;
                suggestions.add(String.format("当前密度低于最优值，建议增加%.0f尾/立方米以达到最优密度%.0f尾/立方米", increaseAmount, optimalDensity));
            } else {
                suggestions.add("当前密度在最优范围内，继续保持现有养殖管理措施");
            }
            
            // 构建结果
            result.put("success", true);
            result.put("areaId", areaId);
            result.put("areaName", area.getAreaName());
            result.put("breedType", breedType);
            result.put("testData", testData);
            result.put("currentDensity", Math.round(currentDensity * 100) / 100.0);
            result.put("optimalDensity", Math.round(optimalDensity * 100) / 100.0);
            result.put("minAllowedDensity", Math.round(minAllowedDensity * 100) / 100.0);
            result.put("maxAllowedDensity", Math.round(maxAllowedDensity * 100) / 100.0);
            result.put("densityInfluenceCoefficient", Math.round(influenceCoefficient * 100) / 100.0);
            result.put("environmentalFactor", environmentalFactor);
            result.put("suggestions", suggestions);
            result.put("message", "添加测试数据并生成密度调整建议完成");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加测试数据并生成密度调整建议失败：" + e.getMessage());
        }
        
        return result;
    }
}
