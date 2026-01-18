package com.fjnd.aquaculture.marine.service.impl;

import com.alibaba.fastjson.JSON;
import com.fjnd.aquaculture.marine.supervision.entity.ProhibitedArea;
import com.fjnd.aquaculture.marine.entity.dto.CoordinateDTO;
import com.fjnd.aquaculture.marine.entity.dto.IllegalBreedingPolicyDTO;
import com.fjnd.aquaculture.marine.entity.dto.PolicyClauseDTO;
import com.fjnd.aquaculture.marine.entity.dto.ProhibitedAreaDTO;
import com.fjnd.aquaculture.marine.service.ProhibitedAreaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 禁养区管理服务实现类
 * 用于按《宁德市海上养殖综合整治方案》配置禁养区矢量图和违规养殖自动关联政策条款
 */
@Service
public class ProhibitedAreaServiceImpl implements ProhibitedAreaService {

    private static final Logger log = LoggerFactory.getLogger(ProhibitedAreaServiceImpl.class);

    // 模拟数据库存储禁养区数据
    private static final Map<Long, ProhibitedArea> PROHIBITED_AREAS = new ConcurrentHashMap<>();
    
    // 模拟数据库存储政策条款数据
    private static final Map<Long, PolicyClauseDTO> POLICY_CLAUSES = new ConcurrentHashMap<>();
    
    // 违规养殖与政策条款关联关系
    private static final Map<Long, List<Long>> ILLEGAL_BREEDING_POLICY_RELATIONS = new ConcurrentHashMap<>();
    
    // 自增ID
    private static Long nextId = 1L;
    private static Long nextPolicyClauseId = 1L;

    // 静态初始化一些模拟数据
    static {
        // 初始化禁养区数据
        initProhibitedAreas();
        
        // 初始化政策条款数据
        initPolicyClauses();
    }

    @Override
    public ProhibitedArea addProhibitedArea(ProhibitedAreaDTO prohibitedAreaDTO) {
        log.info("添加禁养区：{}", prohibitedAreaDTO);
        
        try {
            ProhibitedArea prohibitedArea = new ProhibitedArea();
            Long id = nextId++;
            prohibitedArea.setId(id);
            prohibitedArea.setAreaName(prohibitedAreaDTO.getAreaName());
            prohibitedArea.setAreaType(prohibitedAreaDTO.getAreaType());
            prohibitedArea.setBoundaryCoordinates(prohibitedAreaDTO.getBoundaryCoordinates());
            prohibitedArea.setArea(prohibitedAreaDTO.getArea());
            prohibitedArea.setStatus(prohibitedAreaDTO.getStatus() != null ? prohibitedAreaDTO.getStatus() : 1);
            prohibitedArea.setDescription(prohibitedAreaDTO.getRemarks() != null ? prohibitedAreaDTO.getRemarks() : prohibitedAreaDTO.getAreaName());
            prohibitedArea.setCreateBy(prohibitedAreaDTO.getCreateBy() != null ? prohibitedAreaDTO.getCreateBy() : "admin");
            prohibitedArea.setUpdateBy(prohibitedAreaDTO.getUpdateBy() != null ? prohibitedAreaDTO.getUpdateBy() : "admin");
            prohibitedArea.setCreateTime(LocalDateTime.now());
            prohibitedArea.setUpdateTime(LocalDateTime.now());
            
            PROHIBITED_AREAS.put(id, prohibitedArea);
            log.info("添加禁养区成功，ID：{}", id);
            
            return prohibitedArea;
        } catch (Exception e) {
            log.error("添加禁养区失败：{}", e.getMessage(), e);
            throw new RuntimeException("添加禁养区失败：" + e.getMessage());
        }
    }

    @Override
    public ProhibitedArea updateProhibitedArea(Long id, ProhibitedAreaDTO prohibitedAreaDTO) {
        log.info("更新禁养区，ID：{}，数据：{}", id, prohibitedAreaDTO);
        
        try {
            ProhibitedArea prohibitedArea = PROHIBITED_AREAS.get(id);
            if (prohibitedArea == null) {
                throw new RuntimeException("禁养区不存在，ID：" + id);
            }
            
            prohibitedArea.setAreaName(prohibitedAreaDTO.getAreaName());
            prohibitedArea.setAreaType(prohibitedAreaDTO.getAreaType());
            prohibitedArea.setBoundaryCoordinates(prohibitedAreaDTO.getBoundaryCoordinates());
            prohibitedArea.setArea(prohibitedAreaDTO.getArea());
            prohibitedArea.setStatus(prohibitedAreaDTO.getStatus());
            prohibitedArea.setDescription(prohibitedAreaDTO.getRemarks() != null ? prohibitedAreaDTO.getRemarks() : prohibitedAreaDTO.getAreaName());
            prohibitedArea.setUpdateBy(prohibitedAreaDTO.getUpdateBy() != null ? prohibitedAreaDTO.getUpdateBy() : "admin");
            prohibitedArea.setUpdateTime(LocalDateTime.now());
            
            PROHIBITED_AREAS.put(id, prohibitedArea);
            log.info("更新禁养区成功，ID：{}", id);
            
            return prohibitedArea;
        } catch (Exception e) {
            log.error("更新禁养区失败，ID：{}，原因：{}", id, e.getMessage(), e);
            throw new RuntimeException("更新禁养区失败：" + e.getMessage());
        }
    }

    @Override
    public Boolean deleteProhibitedArea(Long id) {
        log.info("删除禁养区，ID：{}", id);
        
        try {
            ProhibitedArea removed = PROHIBITED_AREAS.remove(id);
            log.info("删除禁养区成功，ID：{}", id);
            return removed != null;
        } catch (Exception e) {
            log.error("删除禁养区失败，ID：{}，原因：{}", id, e.getMessage(), e);
            throw new RuntimeException("删除禁养区失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> batchDeleteProhibitedAreas(List<Long> ids) {
        log.info("批量删除禁养区，IDs：{}", ids);
        
        try {
            int successCount = 0;
            List<Long> failedIds = new ArrayList<>();
            
            for (Long id : ids) {
                if (deleteProhibitedArea(id)) {
                    successCount++;
                } else {
                    failedIds.add(id);
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("totalCount", ids.size());
            result.put("successCount", successCount);
            result.put("failedCount", failedIds.size());
            result.put("failedIds", failedIds);
            
            log.info("批量删除禁养区完成，成功{}个，失败{}个", successCount, failedIds.size());
            return result;
        } catch (Exception e) {
            log.error("批量删除禁养区失败：{}", e.getMessage(), e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "批量删除失败：" + e.getMessage());
            return result;
        }
    }

    @Override
    public ProhibitedArea getProhibitedAreaById(Long id) {
        log.info("根据ID查询禁养区，ID：{}", id);
        return PROHIBITED_AREAS.get(id);
    }

    @Override
    public List<ProhibitedArea> getAllProhibitedAreas() {
        log.info("查询所有禁养区");
        return new ArrayList<>(PROHIBITED_AREAS.values());
    }

    @Override
    public Map<String, Object> pageQueryProhibitedAreas(Map<String, Object> params) {
        log.info("分页查询禁养区，参数：{}", params);
        
        List<ProhibitedArea> allAreas = new ArrayList<>(PROHIBITED_AREAS.values());
        
        // 分页参数
        Integer page = (Integer) params.getOrDefault("page", 1);
        Integer pageSize = (Integer) params.getOrDefault("pageSize", 10);
        
        // 计算分页
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, allAreas.size());
        
        List<ProhibitedArea> pageData = allAreas.subList(start, end);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", allAreas.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("data", pageData);
        
        return result;
    }

    @Override
    public Map<String, Object> importProhibitedAreaVectorData(String filePath) {
        log.info("导入禁养区矢量图数据，文件路径：{}", filePath);
        
        // 模拟导入功能
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("importedCount", 10);
        result.put("message", "禁养区矢量图数据导入成功");
        
        return result;
    }

    @Override
    public String exportProhibitedAreaVectorData(Map<String, Object> params) {
        log.info("导出禁养区矢量图数据，参数：{}", params);
        
        // 模拟导出功能
        String exportFilePath = "/data/export/prohibited_area_vector_data_" + System.currentTimeMillis() + ".shp";
        log.info("禁养区矢量图数据导出成功，文件路径：{}", exportFilePath);
        
        return exportFilePath;
    }

    @Override
    public Map<String, Object> validateCoordinateInProhibitedArea(CoordinateDTO coordinateDTO) {
        log.info("验证坐标是否在禁养区内，坐标：{}", coordinateDTO);
        
        try {
            Double longitude = coordinateDTO.getLongitude();
            Double latitude = coordinateDTO.getLatitude();
            
            // 检查所有有效禁养区
            List<ProhibitedArea> validAreas = new ArrayList<>();
            for (ProhibitedArea area : PROHIBITED_AREAS.values()) {
                if (area.getStatus() == 1) {
                    // 解析边界坐标
                    List<CoordinateDTO> boundaryCoordinates = parseBoundaryCoordinates(area.getBoundaryCoordinates());
                    
                    // 判断坐标是否在禁养区内
                    if (isPointInPolygon(longitude, latitude, boundaryCoordinates)) {
                        validAreas.add(area);
                    }
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            if (!validAreas.isEmpty()) {
                result.put("inProhibitedArea", true);
                result.put("prohibitedAreas", validAreas);
                result.put("message", "该坐标位于禁养区内");
                
                // 自动关联政策条款
                List<PolicyClauseDTO> associatedPolicies = new ArrayList<>();
                for (ProhibitedArea area : validAreas) {
                    associatedPolicies.addAll(getPolicyClausesByIllegalType(1)); // 1-禁养区养殖
                }
                result.put("associatedPolicies", associatedPolicies);
            } else {
                result.put("inProhibitedArea", false);
                result.put("message", "该坐标不在禁养区内");
            }
            
            return result;
        } catch (Exception e) {
            log.error("验证坐标是否在禁养区内失败：{}", e.getMessage(), e);
            Map<String, Object> result = new HashMap<>();
            result.put("inProhibitedArea", false);
            result.put("success", false);
            result.put("message", "验证失败：" + e.getMessage());
            return result;
        }
    }

    @Override
    public List<Map<String, Object>> batchValidateCoordinates(List<CoordinateDTO> coordinateDTOs) {
        log.info("批量验证坐标是否在禁养区内，坐标数量：{}", coordinateDTOs.size());
        
        List<Map<String, Object>> results = new ArrayList<>();
        for (CoordinateDTO coordinateDTO : coordinateDTOs) {
            results.add(validateCoordinateInProhibitedArea(coordinateDTO));
        }
        
        return results;
    }

    @Override
    public Map<String, Object> getProhibitedAreaStatistics() {
        log.info("获取禁养区统计信息");
        
        // 模拟统计信息
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCount", PROHIBITED_AREAS.size());
        statistics.put("validCount", PROHIBITED_AREAS.values().stream().filter(a -> a.getStatus() == 1).count());
        statistics.put("invalidCount", PROHIBITED_AREAS.values().stream().filter(a -> a.getStatus() == 0).count());
        statistics.put("totalArea", PROHIBITED_AREAS.values().stream().mapToDouble(a -> a.getArea() != null ? a.getArea() : 0).sum());
        
        // 按类型统计
        Map<Integer, Long> typeStatistics = new HashMap<>();
        for (ProhibitedArea area : PROHIBITED_AREAS.values()) {
            typeStatistics.put(area.getAreaType(), typeStatistics.getOrDefault(area.getAreaType(), 0L) + 1);
        }
        statistics.put("typeStatistics", typeStatistics);
        
        return statistics;
    }

    @Override
    public Long addPolicyClause(PolicyClauseDTO policyClauseDTO) {
        log.info("添加政策条款：{}", policyClauseDTO);
        
        try {
            Long id = nextPolicyClauseId++;
            policyClauseDTO.setValidStartDate(LocalDateTime.now());
            policyClauseDTO.setValidEndDate(LocalDateTime.now().plusYears(5));
            policyClauseDTO.setStatus(1);
            policyClauseDTO.setCreateTime(LocalDateTime.now());
            policyClauseDTO.setUpdateTime(LocalDateTime.now());
            
            POLICY_CLAUSES.put(id, policyClauseDTO);
            log.info("添加政策条款成功，ID：{}", id);
            
            return id;
        } catch (Exception e) {
            log.error("添加政策条款失败：{}", e.getMessage(), e);
            throw new RuntimeException("添加政策条款失败：" + e.getMessage());
        }
    }

    @Override
    public Boolean updatePolicyClause(Long id, PolicyClauseDTO policyClauseDTO) {
        log.info("更新政策条款，ID：{}，数据：{}", id, policyClauseDTO);
        
        try {
            if (!POLICY_CLAUSES.containsKey(id)) {
                throw new RuntimeException("政策条款不存在，ID：" + id);
            }
            
            PolicyClauseDTO existingClause = POLICY_CLAUSES.get(id);
            existingClause.setPolicyTitle(policyClauseDTO.getPolicyTitle());
            existingClause.setPolicyNumber(policyClauseDTO.getPolicyNumber());
            existingClause.setClauseNumber(policyClauseDTO.getClauseNumber());
            existingClause.setClauseContent(policyClauseDTO.getClauseContent());
            existingClause.setApplicableIllegalType(policyClauseDTO.getApplicableIllegalType());
            existingClause.setApplicableAreaType(policyClauseDTO.getApplicableAreaType());
            existingClause.setPenaltyMeasures(policyClauseDTO.getPenaltyMeasures());
            existingClause.setValidStartDate(policyClauseDTO.getValidStartDate());
            existingClause.setValidEndDate(policyClauseDTO.getValidEndDate());
            existingClause.setStatus(policyClauseDTO.getStatus());
            existingClause.setRemarks(policyClauseDTO.getRemarks());
            existingClause.setUpdateTime(LocalDateTime.now());
            
            POLICY_CLAUSES.put(id, existingClause);
            log.info("更新政策条款成功，ID：{}", id);
            
            return true;
        } catch (Exception e) {
            log.error("更新政策条款失败，ID：{}，原因：{}", id, e.getMessage(), e);
            throw new RuntimeException("更新政策条款失败：" + e.getMessage());
        }
    }

    @Override
    public List<PolicyClauseDTO> getPolicyClausesByIllegalType(Integer illegalType) {
        log.info("根据违规类型获取关联的政策条款，违规类型：{}", illegalType);
        
        List<PolicyClauseDTO> result = new ArrayList<>();
        for (PolicyClauseDTO clause : POLICY_CLAUSES.values()) {
            if (clause.getApplicableIllegalType().equals(illegalType) && clause.getStatus() == 1) {
                result.add(clause);
            }
        }
        
        return result;
    }

    @Override
    public Map<String, Object> linkIllegalBreedingWithPolicy(IllegalBreedingPolicyDTO illegalBreedingPolicyDTO) {
        log.info("关联违规养殖与政策条款：{}", illegalBreedingPolicyDTO);
        
        try {
            Long illegalBreedingId = illegalBreedingPolicyDTO.getIllegalBreedingId();
            List<Long> policyClauseIds = illegalBreedingPolicyDTO.getPolicyClauseIds();
            
            // 保存关联关系
            ILLEGAL_BREEDING_POLICY_RELATIONS.put(illegalBreedingId, policyClauseIds);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "违规养殖与政策条款关联成功");
            result.put("illegalBreedingId", illegalBreedingId);
            result.put("linkedPolicyClauseIds", policyClauseIds);
            
            // 自动获取关联的政策条款
            List<PolicyClauseDTO> linkedPolicies = new ArrayList<>();
            for (Long clauseId : policyClauseIds) {
                if (POLICY_CLAUSES.containsKey(clauseId)) {
                    linkedPolicies.add(POLICY_CLAUSES.get(clauseId));
                }
            }
            result.put("linkedPolicies", linkedPolicies);
            
            log.info("违规养殖与政策条款关联成功，违规养殖ID：{}，关联政策条款数：{}", illegalBreedingId, policyClauseIds.size());
            return result;
        } catch (Exception e) {
            log.error("关联违规养殖与政策条款失败：{}", e.getMessage(), e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "关联失败：" + e.getMessage());
            return result;
        }
    }

    @Override
    public List<PolicyClauseDTO> getPolicyClausesByAreaType(Integer areaType) {
        log.info("根据禁养区类型获取关联的政策条款，禁养区类型：{}", areaType);
        
        List<PolicyClauseDTO> result = new ArrayList<>();
        for (PolicyClauseDTO clause : POLICY_CLAUSES.values()) {
            if (clause.getApplicableAreaType().equals(areaType) && clause.getStatus() == 1) {
                result.add(clause);
            }
        }
        
        return result;
    }

    // ------------------- 私有辅助方法 -------------------

    /**
     * 解析边界坐标JSON字符串
     */
    private List<CoordinateDTO> parseBoundaryCoordinates(String boundaryCoordinates) {
        try {
            return JSON.parseArray(boundaryCoordinates, CoordinateDTO.class);
        } catch (Exception e) {
            log.error("解析边界坐标失败：{}，原始坐标：{}", e.getMessage(), boundaryCoordinates, e);
            return new ArrayList<>();
        }
    }

    /**
     * 判断点是否在多边形内（射线法）
     */
    private Boolean isPointInPolygon(Double longitude, Double latitude, List<CoordinateDTO> polygon) {
        if (polygon == null || polygon.size() < 3) {
            return false;
        }
        
        int intersectCount = 0;
        int vertexCount = polygon.size();
        
        CoordinateDTO p1, p2;
        CoordinateDTO p = new CoordinateDTO();
        p.setLongitude(longitude);
        p.setLatitude(latitude);
        
        p1 = polygon.get(0);
        for (int i = 1; i <= vertexCount; i++) {
            if (p.getLongitude().equals(p1.getLongitude()) && p.getLatitude().equals(p1.getLatitude())) {
                return true; // 点在多边形顶点上
            }
            
            p2 = polygon.get(i % vertexCount);
            if (p.getLatitude() > Math.min(p1.getLatitude(), p2.getLatitude()) && 
                p.getLatitude() <= Math.max(p1.getLatitude(), p2.getLatitude()) && 
                p.getLongitude() <= Math.max(p1.getLongitude(), p2.getLongitude()) && 
                p1.getLatitude() != p2.getLatitude()) {
                
                double x = (p.getLatitude() - p1.getLatitude()) * (p2.getLongitude() - p1.getLongitude()) / 
                          (p2.getLatitude() - p1.getLatitude()) + p1.getLongitude();
                if (x == p.getLongitude()) {
                    return true; // 点在多边形边上
                }
                if (p.getLongitude() < x) {
                    intersectCount++;
                }
            }
            p1 = p2;
        }
        
        return intersectCount % 2 != 0;
    }

    /**
     * 初始化禁养区数据
     */
    private static void initProhibitedAreas() {
        // 创建第一个禁养区：自然保护区
        ProhibitedArea area1 = new ProhibitedArea();
        area1.setId(nextId++);
        area1.setAreaName("三都澳自然保护区");
        area1.setAreaType(1); // 1-自然保护区
        area1.setBoundaryCoordinates("[{\"longitude\":119.6463,\"latitude\":26.5871},{\"longitude\":119.6578,\"latitude\":26.5871},{\"longitude\":119.6578,\"latitude\":26.5756},{\"longitude\":119.6463,\"latitude\":26.5756}]");
        area1.setArea(500000.0);
        area1.setStatus(1);
        area1.setDescription("自然保护区核心区、缓冲区");
        PROHIBITED_AREAS.put(area1.getId(), area1);
        
        // 创建第二个禁养区：水源保护区
        ProhibitedArea area2 = new ProhibitedArea();
        area2.setId(nextId++);
        area2.setAreaName("宁德市水源保护区");
        area2.setAreaType(2); // 2-水源保护区
        area2.setBoundaryCoordinates("[{\"longitude\":119.5563,\"latitude\":26.6571},{\"longitude\":119.5678,\"latitude\":26.6571},{\"longitude\":119.5678,\"latitude\":26.6456},{\"longitude\":119.5563,\"latitude\":26.6456}]");
        area2.setArea(300000.0);
        area2.setStatus(1);
        area2.setDescription("饮用水水源保护区");
        PROHIBITED_AREAS.put(area2.getId(), area2);
        
        // 创建第三个禁养区：航道
        ProhibitedArea area3 = new ProhibitedArea();
        area3.setId(nextId++);
        area3.setAreaName("三都澳主航道");
        area3.setAreaType(3); // 3-航道
        area3.setBoundaryCoordinates("[{\"longitude\":119.6863,\"latitude\":26.6071},{\"longitude\":119.7278,\"latitude\":26.6071},{\"longitude\":119.7278,\"latitude\":26.5956},{\"longitude\":119.6863,\"latitude\":26.5956}]");
        area3.setArea(800000.0);
        area3.setStatus(1);
        area3.setDescription("主航道区域");
        PROHIBITED_AREAS.put(area3.getId(), area3);
    }

    /**
     * 初始化政策条款数据
     */
    private static void initPolicyClauses() {
        // 《宁德市海上养殖综合整治方案》相关条款
        PolicyClauseDTO clause1 = new PolicyClauseDTO();
        clause1.setPolicyTitle("宁德市海上养殖综合整治方案");
        clause1.setPolicyNumber("宁政文〔2023〕1号");
        clause1.setClauseNumber("第三条第(一)款");
        clause1.setClauseContent("禁止在自然保护区核心区、缓冲区进行任何形式的养殖活动");
        clause1.setApplicableIllegalType(1); // 1-禁养区养殖
        clause1.setApplicableAreaType(1); // 1-自然保护区
        clause1.setPenaltyMeasures("限期拆除养殖设施，并处以5000-20000元罚款");
        clause1.setValidStartDate(LocalDateTime.of(2023, 1, 1, 0, 0, 0));
        clause1.setValidEndDate(LocalDateTime.of(2028, 12, 31, 23, 59, 59));
        clause1.setStatus(1);
        clause1.setCreateTime(LocalDateTime.now());
        clause1.setUpdateTime(LocalDateTime.now());
        POLICY_CLAUSES.put(nextPolicyClauseId++, clause1);
        
        PolicyClauseDTO clause2 = new PolicyClauseDTO();
        clause2.setPolicyTitle("宁德市海上养殖综合整治方案");
        clause2.setPolicyNumber("宁政文〔2023〕1号");
        clause2.setClauseNumber("第三条第(二)款");
        clause2.setClauseContent("禁止在饮用水水源保护区进行养殖活动");
        clause2.setApplicableIllegalType(1); // 1-禁养区养殖
        clause2.setApplicableAreaType(2); // 2-水源保护区
        clause2.setPenaltyMeasures("限期拆除养殖设施，并处以10000-30000元罚款");
        clause2.setValidStartDate(LocalDateTime.of(2023, 1, 1, 0, 0, 0));
        clause2.setValidEndDate(LocalDateTime.of(2028, 12, 31, 23, 59, 59));
        clause2.setStatus(1);
        clause2.setCreateTime(LocalDateTime.now());
        clause2.setUpdateTime(LocalDateTime.now());
        POLICY_CLAUSES.put(nextPolicyClauseId++, clause2);
        
        PolicyClauseDTO clause3 = new PolicyClauseDTO();
        clause3.setPolicyTitle("宁德市海上养殖综合整治方案");
        clause3.setPolicyNumber("宁政文〔2023〕1号");
        clause3.setClauseNumber("第三条第(三)款");
        clause3.setClauseContent("禁止在航道范围内进行养殖活动，确保航道畅通");
        clause3.setApplicableIllegalType(1); // 1-禁养区养殖
        clause3.setApplicableAreaType(3); // 3-航道
        clause3.setPenaltyMeasures("限期拆除养殖设施，并处以20000-50000元罚款");
        clause3.setValidStartDate(LocalDateTime.of(2023, 1, 1, 0, 0, 0));
        clause3.setValidEndDate(LocalDateTime.of(2028, 12, 31, 23, 59, 59));
        clause3.setStatus(1);
        clause3.setCreateTime(LocalDateTime.now());
        clause3.setUpdateTime(LocalDateTime.now());
        POLICY_CLAUSES.put(nextPolicyClauseId++, clause3);
    }
}