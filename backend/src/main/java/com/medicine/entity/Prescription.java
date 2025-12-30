package com.medicine.entity;

import com.medicine.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 处方实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Prescription extends BaseEntity {
    private String prescriptionNo;
    private Long customerId;
    private String doctorName;
    private String hospitalName;
    private String diagnosis;
    private String status;
    private Long auditorId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;
    
    private String auditRemark;
    private Long creatorId;

    // 关联数据
    private String customerName;
    private String auditorName;
    private String creatorName;
    private List<PrescriptionItem> items;
}

