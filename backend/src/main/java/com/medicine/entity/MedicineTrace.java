package com.medicine.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 药品溯源记录实体
 */
@Data
public class MedicineTrace implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String electronicCode;
    private Long medicineId;
    private String traceType;
    private String fromNode;
    private String toNode;
    private Long warehouseId;
    private String batchNumber;
    private Integer quantity;
    private Long operatorId;
    private String operatorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operationTime;

    private String remark;

    // 关联数据
    private String medicineName;
    private String warehouseName;
}

