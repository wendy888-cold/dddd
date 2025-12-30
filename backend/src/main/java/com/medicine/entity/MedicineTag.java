package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 药品标签实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MedicineTag extends BaseEntity {
    private String tagName;
    private String tagCode;
    private String tagType;
    private String color;
    private Integer status;
}


