package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统字典实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysDict extends BaseEntity {
    private String dictType;
    private String dictCode;
    private String dictName;
    private String dictValue;
    private Integer sortOrder;
    private Integer status;
    private String remark;
}

