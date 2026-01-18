package com.fjnd.aquaculture.emergency.management.service;

import com.fjnd.aquaculture.emergency.management.entity.DiseaseDisposal;

import java.util.List;
import java.util.Map;

/**
 * 病害处置服务接口
 */
public interface DiseaseDisposalService {

    /**
     * 创建病害处置记录
     * @param diseaseDisposal 病害处置信息
     * @return 处置记录ID
     */
    Long createDiseaseDisposal(DiseaseDisposal diseaseDisposal);

    /**
     * 获取病害处置记录详情
     * @param id 处置记录ID
     * @return 病害处置详情
     */
    DiseaseDisposal getDiseaseDisposal(Long id);

    /**
     * 更新病害处置记录
     * @param diseaseDisposal 病害处置信息
     * @return 是否更新成功
     */
    Boolean updateDiseaseDisposal(DiseaseDisposal diseaseDisposal);

    /**
     * 查询病害处置记录列表
     * @param params 查询参数
     * @return 病害处置记录列表
     */
    List<DiseaseDisposal> listDiseaseDisposals(Map<String, Object> params);

    /**
     * 获取病害处置建议
     * @param diseaseType 病害类型
     * @return 病害处置建议
     */
    Map<String, Object> getDiseaseDisposalSuggestions(String diseaseType);
}
