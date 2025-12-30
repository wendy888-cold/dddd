package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * 客户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Customer extends BaseEntity {
    private String customerCode;
    private String customerName;
    private String customerType;
    private String idCard;
    private String phone;
    private String address;
    private Integer isMember;
    private String memberLevel;
    private BigDecimal memberDiscount;
    private Integer status;
}

