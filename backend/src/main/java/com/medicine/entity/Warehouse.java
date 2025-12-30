package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 仓库实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Warehouse extends BaseEntity {
    private String warehouseCode;
    private String warehouseName;
    private String address;
    private Long managerId;
    private String phone;
    private Integer status;
}


