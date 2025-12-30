package com.medicine.entity;

import lombok.Data;
import java.io.Serializable;

/**
 * 处方明细实体
 */
@Data
public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long prescriptionId;
    private Long medicineId;
    private Integer quantity;
    private String usage;
    private String frequency;
    private String duration;
    private String remark;

    // 关联数据
    private String medicineName;
    private String medicineCode;
    private String specification;
}

