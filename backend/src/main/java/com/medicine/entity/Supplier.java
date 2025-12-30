package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 供应商实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Supplier extends BaseEntity {
    private String supplierCode;
    private String supplierName;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String businessLicense;
    private String businessLicenseFile;
    private String drugLicense;
    private String drugLicenseFile;
    private Integer status;
}


