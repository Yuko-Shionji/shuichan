package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.ProhibitedArea;
import com.fjnd.aquaculture.marine.supervision.mapper.ProhibitedAreaMapper;
import com.fjnd.aquaculture.marine.supervision.service.IProhibitedAreaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 禁养区Service实现类
 */
@Service
public class ProhibitedAreaServiceImpl extends ServiceImpl<ProhibitedAreaMapper, ProhibitedArea> implements IProhibitedAreaService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<ProhibitedArea> getAllProhibitedAreas() {
        return baseMapper.selectList(null);
    }

    @Override
    public ProhibitedArea getProhibitedAreaById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<ProhibitedArea> getProhibitedAreasByType(Integer areaType) {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("area_type", areaType);
        return baseMapper.selectByMap(queryParams);
    }

    @Override
    public List<ProhibitedArea> getProhibitedAreasByStatus(Integer status) {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("status", status);
        return baseMapper.selectByMap(queryParams);
    }

    @Override
    public boolean addProhibitedArea(ProhibitedArea area) {
        // 计算禁养区面积
        calculateArea(area);
        
        area.setCreateTime(LocalDateTime.now());
        area.setUpdateTime(LocalDateTime.now());
        return baseMapper.insert(area) > 0;
    }

    @Override
    public boolean updateProhibitedArea(ProhibitedArea area) {
        // 计算禁养区面积
        calculateArea(area);
        
        area.setUpdateTime(LocalDateTime.now());
        return baseMapper.updateById(area) > 0;
    }

    @Override
    public boolean deleteProhibitedArea(Long id) {
        return baseMapper.deleteById(id) > 0;
    }

    @Override
    public Map<String, Object> checkLocationInProhibitedArea(Double longitude, Double latitude) {
        Map<String, Object> result = new HashMap<>();
        result.put("inProhibitedArea", false);
        result.put("prohibitedArea", null);
        
        // 获取所有有效禁养区
        List<ProhibitedArea> validAreas = getProhibitedAreasByStatus(1);
        
        for (ProhibitedArea area : validAreas) {
            // 解析边界坐标
            List<Map<String, Double>> coordinates = parseCoordinates(area.getBoundaryCoordinates());
            if (coordinates != null && !coordinates.isEmpty()) {
                // 检查点是否在多边形内
                boolean isInside = isPointInPolygon(longitude, latitude, coordinates);
                if (isInside) {
                    result.put("inProhibitedArea", true);
                    result.put("prohibitedArea", area);
                    break;
                }
            }
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getProhibitedAreaTypeStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取所有禁养区
        List<ProhibitedArea> allAreas = getAllProhibitedAreas();
        
        // 类型统计
        Map<Integer, Integer> typeCountMap = new HashMap<>();
        Map<Integer, Double> typeAreaMap = new HashMap<>();
        
        for (ProhibitedArea area : allAreas) {
            Integer type = area.getAreaType();
            
            // 计数统计
            typeCountMap.put(type, typeCountMap.getOrDefault(type, 0) + 1);
            
            // 面积统计
            Double areaSize = area.getArea() != null ? area.getArea() : 0.0;
            typeAreaMap.put(type, typeAreaMap.getOrDefault(type, 0.0) + areaSize);
        }
        
        statistics.put("typeCountMap", typeCountMap);
        statistics.put("typeAreaMap", typeAreaMap);
        statistics.put("totalCount", allAreas.size());
        
        // 计算总面积
        double totalArea = allAreas.stream()
                .mapToDouble(area -> area.getArea() != null ? area.getArea() : 0.0)
                .sum();
        statistics.put("totalArea", totalArea);
        
        return statistics;
    }

    @Override
    public Map<String, Object> getProhibitedAreaSizeStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取所有禁养区
        List<ProhibitedArea> allAreas = getAllProhibitedAreas();
        
        // 按面积大小分组统计
        Map<String, Integer> sizeCountMap = new HashMap<>();
        Map<String, Double> sizeAreaMap = new HashMap<>();
        
        for (ProhibitedArea area : allAreas) {
            Double areaSize = area.getArea() != null ? area.getArea() : 0.0;
            String sizeRange;
            
            if (areaSize < 10000) {
                sizeRange = "小于1公顷";
            } else if (areaSize < 100000) {
                sizeRange = "1-10公顷";
            } else if (areaSize < 1000000) {
                sizeRange = "10-100公顷";
            } else {
                sizeRange = "大于100公顷";
            }
            
            // 计数统计
            sizeCountMap.put(sizeRange, sizeCountMap.getOrDefault(sizeRange, 0) + 1);
            
            // 面积统计
            sizeAreaMap.put(sizeRange, sizeAreaMap.getOrDefault(sizeRange, 0.0) + areaSize);
        }
        
        statistics.put("sizeCountMap", sizeCountMap);
        statistics.put("sizeAreaMap", sizeAreaMap);
        
        return statistics;
    }

    @Override
    public List<ProhibitedArea> getProhibitedAreasByAdministrativeDivision(String administrativeDivision) {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("administrative_division", administrativeDivision);
        return baseMapper.selectByMap(queryParams);
    }

    /**
     * 计算禁养区面积
     * @param area 禁养区信息
     */
    private void calculateArea(ProhibitedArea area) {
        String coordinatesJson = area.getBoundaryCoordinates();
        if (coordinatesJson != null && !coordinatesJson.isEmpty()) {
            List<Map<String, Double>> coordinates = parseCoordinates(coordinatesJson);
            if (coordinates != null && coordinates.size() >= 3) {
                // 使用多边形面积计算公式计算面积
                double areaSize = calculatePolygonArea(coordinates);
                area.setArea(areaSize);
            }
        }
    }

    /**
     * 解析边界坐标JSON
     * @param coordinatesJson 边界坐标JSON字符串
     * @return 坐标列表
     */
    private List<Map<String, Double>> parseCoordinates(String coordinatesJson) {
        try {
            return objectMapper.readValue(coordinatesJson, new TypeReference<List<Map<String, Double>>>() {});
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 计算多边形面积
     * @param coordinates 多边形顶点坐标列表
     * @return 多边形面积（平方米）
     */
    private double calculatePolygonArea(List<Map<String, Double>> coordinates) {
        int n = coordinates.size();
        double area = 0.0;

        for (int i = 0; i < n; i++) {
            Map<String, Double> p1 = coordinates.get(i);
            Map<String, Double> p2 = coordinates.get((i + 1) % n);
            
            double lon1 = p1.get("longitude");
            double lat1 = p1.get("latitude");
            double lon2 = p2.get("longitude");
            double lat2 = p2.get("latitude");
            
            area += (lon2 + lon1) * (lat2 - lat1);
        }

        return Math.abs(area) / 2.0 * 1000000.0; // 转换为平方米
    }

    /**
     * 判断点是否在多边形内（射线法）
     * @param longitude 点的经度
     * @param latitude 点的纬度
     * @param coordinates 多边形顶点坐标列表
     * @return 是否在多边形内
     */
    private boolean isPointInPolygon(double longitude, double latitude, List<Map<String, Double>> coordinates) {
        int n = coordinates.size();
        boolean inside = false;

        for (int i = 0, j = n - 1; i < n; j = i++) {
            Map<String, Double> pi = coordinates.get(i);
            Map<String, Double> pj = coordinates.get(j);
            
            double xi = pi.get("longitude");
            double yi = pi.get("latitude");
            double xj = pj.get("longitude");
            double yj = pj.get("latitude");
            
            boolean intersect = ((yi > latitude) != (yj > latitude)) &&
                    (longitude < (xj - xi) * (latitude - yi) / (yj - yi) + xi);
            
            if (intersect) {
                inside = !inside;
            }
        }

        return inside;
    }
}
