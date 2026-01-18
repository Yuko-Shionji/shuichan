package com.fjnd.aquaculture.industry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjnd.aquaculture.industry.entity.FinancialInsurance;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 金融保险Mapper接口
 */
@Mapper
public interface FinancialInsuranceMapper extends BaseMapper<FinancialInsurance> {

    /**
     * 根据服务类型查询金融保险服务
     */
    List<FinancialInsurance> selectByServiceType(String serviceType);

    /**
     * 查询热门金融保险服务
     */
    List<FinancialInsurance> selectHotServices();
}
