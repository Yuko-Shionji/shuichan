package com.fjnd.aquaculture.industry.entity.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 苗种生产许可数据DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LarvaeLicenseDTO extends GovernmentDataDTO {
    /**
     * 许可证编号
     */
    private String licenseNumber;

    /**
     * 单位名称
     */
    private String unitName;

    /**
     * 法定代表人
     */
    private String legalRepresentative;

    /**
     * 联系电话
     */
    private String phoneNumber;

    /**
     * 生产地址
     */
    private String productionAddress;

    /**
     * 许可品种
     */
    private String licensedSpecies;

    /**
     * 生产规模（万尾）
     */
    private Integer productionScale;

    /**
     * 发证日期
     */
    private LocalDate issueDate;

    /**
     * 有效期开始日期
     */
    private LocalDate validStartDate;

    /**
     * 有效期结束日期
     */
    private LocalDate validEndDate;

    /**
     * 发证机关
     */
    private String issueAuthority;
}