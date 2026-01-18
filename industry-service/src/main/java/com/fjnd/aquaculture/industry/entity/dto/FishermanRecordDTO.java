package com.fjnd.aquaculture.industry.entity.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 养殖户备案数据DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FishermanRecordDTO extends GovernmentDataDTO {
    /**
     * 养殖户姓名
     */
    private String fishermanName;

    /**
     * 身份证号码
     */
    private String idCardNumber;

    /**
     * 联系电话
     */
    private String phoneNumber;

    /**
     * 养殖区域ID
     */
    private String areaId;

    /**
     * 养殖区域名称
     */
    private String areaName;

    /**
     * 养殖品种
     */
    private String breedingSpecies;

    /**
     * 养殖规模（平方米）
     */
    private Double breedingScale;

    /**
     * 备案日期
     */
    private LocalDate recordDate;

    /**
     * 备案编号
     */
    private String recordNumber;

    /**
     * 所属乡镇
     */
    private String town;

    /**
     * 所属村
     */
    private String village;
}