package com.fjnd.aquaculture.traceability.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.traceability.entity.ProductGrade;
import com.fjnd.aquaculture.traceability.entity.vo.ProductTraceabilityVO;

import java.util.List;
import java.util.Map;

/**
 * 产品分级服务接口
 */
public interface ProductGradeService extends IService<ProductGrade> {
    
    /**
     * 根据产品ID查询产品分级信息
     * @param productId 产品ID
     * @return 产品分级信息
     */
    ProductGrade queryByProductId(String productId);
    
    /**
     * 根据溯源码查询产品信息
     * @param traceabilityCode 溯源码
     * @return 产品分级信息
     */
    ProductGrade queryByTraceabilityCode(String traceabilityCode);
    
    /**
     * 生成产品溯源码
     * @param productId 产品ID
     * @param areaId 养殖区域ID
     * @return 溯源码
     */
    String generateTraceabilityCode(String productId, String areaId);
    
    /**
     * 记录产品分级信息
     * @param productGrade 产品分级信息
     * @return 是否记录成功
     */
    Boolean recordProductGrade(ProductGrade productGrade);
    
    /**
     * 查询全流程溯源信息
     * @param traceabilityCode 溯源码
     * @return 全流程溯源信息
     */
    Map<String, Object> queryFullTraceability(String traceabilityCode);
    
    /**
     * 查询养殖区域的产品信息
     * @param areaId 养殖区域ID
     * @return 产品列表
     */
    List<ProductGrade> queryByAreaId(String areaId);
}
