package com.fjnd.aquaculture.marine.supervision.service;

import java.util.List;
import java.util.Map;

/**
 * 海漂垃圾治理Service
 */
public interface TrashManagementService {

    /**
     * 获取海漂垃圾现状数据
     */
    Map<String, Object> getTrashStatusData(String area, String startDate, String endDate);

    /**
     * 获取治理措施
     */
    List<Map<String, Object>> getMeasures();

    /**
     * 获取治理技术
     */
    List<Map<String, Object>> getTechniques();

    /**
     * 获取成功案例
     */
    List<Map<String, Object>> getSuccessCases();

    /**
     * 获取志愿者统计
     */
    Map<String, Object> getVolunteerStats();

    /**
     * 获取新闻资讯列表
     */
    Map<String, Object> getNewsList(Integer pageNum, Integer pageSize);

    /**
     * 获取政策法规列表
     */
    Map<String, Object> getPolicies(Integer pageNum, Integer pageSize);

    /**
     * 获取科研进展列表
     */
    Map<String, Object> getResearchList(Integer pageNum, Integer pageSize);
}