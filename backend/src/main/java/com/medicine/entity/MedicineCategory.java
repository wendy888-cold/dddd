package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 药品分类实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MedicineCategory extends BaseEntity {
    private String categoryName;
    private String categoryCode;
    private Long parentId;
    private Integer sortOrder;
    private Integer status;
}


