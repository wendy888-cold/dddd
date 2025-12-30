package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 药品实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Medicine extends BaseEntity {
    private String medicineCode;
    private String medicineName;
    private String approvalNumber;
    private String specification;
    private String dosageForm;
    private String manufacturer;
    private Long categoryId;
    private BigDecimal salePrice;
    private String unit;
    private String stockUnit;
    private String description;
    private String indication;
    private String image;
    private Integer status;
}


