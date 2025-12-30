package com.medicine.entity;

import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysRole extends BaseEntity {
    private String roleCode;
    private String roleName;
    private String description;
    private Integer status;
}


