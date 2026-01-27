package com.fjnd.aquaculture.marine.service;

import com.fjnd.aquaculture.marine.supervision.entity.ProhibitedArea;
import com.fjnd.aquaculture.marine.entity.dto.ProhibitedAreaDTO;
import com.fjnd.aquaculture.marine.entity.dto.PolicyClauseDTO;
import com.fjnd.aquaculture.marine.entity.dto.CoordinateDTO;
import com.fjnd.aquaculture.marine.entity.dto.IllegalBreedingPolicyDTO;

import java.util.List;
import java.util.Map;

/**
 * 禁养区管理服务接口
 * 用于按《宁德市海上养殖综合整治方案》配置禁养区矢量图和违规养殖自动关联政策条款
 */
public interface ProhibitedAreaService {

    /**
     * 添加禁养区
     * @param prohibitedAreaDTO 禁养区DTO
     * @return 禁养区实体
     */
    ProhibitedArea addProhibitedArea(ProhibitedAreaDTO prohibitedAreaDTO);

    /**
     * 更新禁养区
     * @param id 禁养区ID
     * @param prohibitedAreaDTO 禁养区DTO
     * @return 禁养区实体
     */
    ProhibitedArea updateProhibitedArea(Long id, ProhibitedAreaDTO prohibitedAreaDTO);

    /**
     * 删除禁养区
     * @param id 禁养区ID
     * @return 是否删除成功
     */
    Boolean deleteProhibitedArea(Long id);

    /**
     * 批量删除禁养区
     * @param ids 禁养区ID列表
     * @return 删除结果
     */
    Map<String, Object> batchDeleteProhibitedAreas(List<Long> ids);

    /**
     * 根据ID查询禁养区
     * @param id 禁养区ID
     * @return 禁养区实体
     */
    ProhibitedArea getProhibitedAreaById(Long id);

    /**
     * 查询所有禁养区
     * @return 禁养区列表
     */
    List<ProhibitedArea> getAllProhibitedAreas();

    /**
     * 分页查询禁养区
     * @param params 查询参数
     * @return 分页结果
     */
    Map<String, Object> pageQueryProhibitedAreas(Map<String, Object> params);

    /**
     * 导入禁养区矢量图数据
     * @param filePath 矢量图文件路径
     * @return 导入结果
     */
    Map<String, Object> importProhibitedAreaVectorData(String filePath);

    /**
     * 导出禁养区矢量图数据
     * @param params 导出参数
     * @return 导出文件路径
     */
    String exportProhibitedAreaVectorData(Map<String, Object> params);

    /**
     * 验证坐标是否在禁养区内
     * @param coordinateDTO 坐标DTO
     * @return 验证结果
     */
    Map<String, Object> validateCoordinateInProhibitedArea(CoordinateDTO coordinateDTO);

    /**
     * 批量验证坐标是否在禁养区内
     * @param coordinateDTOs 坐标DTO列表
     * @return 批量验证结果
     */
    List<Map<String, Object>> batchValidateCoordinates(List<CoordinateDTO> coordinateDTOs);

    /**
     * 获取禁养区统计信息
     * @return 统计信息
     */
    Map<String, Object> getProhibitedAreaStatistics();

    /**
     * 添加政策条款
     * @param policyClauseDTO 政策条款DTO
     * @return 政策条款ID
     */
    Long addPolicyClause(PolicyClauseDTO policyClauseDTO);

    /**
     * 更新政策条款
     * @param id 政策条款ID
     * @param policyClauseDTO 政策条款DTO
     * @return 是否更新成功
     */
    Boolean updatePolicyClause(Long id, PolicyClauseDTO policyClauseDTO);

    /**
     * 根据违规类型获取关联的政策条款
     * @param illegalType 违规类型
     * @return 政策条款列表
     */
    List<PolicyClauseDTO> getPolicyClausesByIllegalType(Integer illegalType);

    /**
     * 关联违规养殖与政策条款
     * @param illegalBreedingPolicyDTO 违规养殖政策关联DTO
     * @return 关联结果
     */
    Map<String, Object> linkIllegalBreedingWithPolicy(IllegalBreedingPolicyDTO illegalBreedingPolicyDTO);

    /**
     * 根据禁养区类型获取关联的政策条款
     * @param areaType 禁养区类型
     * @return 政策条款列表
     */
    List<PolicyClauseDTO> getPolicyClausesByAreaType(Integer areaType);
}