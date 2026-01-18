package com.fjnd.aquaculture.traceability.entity;

import com.fjnd.aquaculture.common.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 养殖记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_breeding_record")
public class BreedingRecord extends BaseEntity {

    /**
     * 记录编号
     */
    private String recordNo;

    /**
     * 养殖区域ID
     */
    private String areaId;

    /**
     * 记录类型
     */
    private String recordType;

    /**
     * 记录内容
     */
    private String recordContent;

    /**
     * 记录时间
     */
    private LocalDateTime recordTime;

    /**
     * 记录人
     */
    private String recorder;

    /**
     * 附件URL
     */
    private String attachmentUrl;

    /**
     * 备注
     */
    private String remark;
}
