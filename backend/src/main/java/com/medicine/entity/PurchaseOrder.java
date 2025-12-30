package com.medicine.entity;

import com.medicine.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PurchaseOrder extends BaseEntity {
    private String orderNo;
    private Long supplierId;
    private Long warehouseId;
    private BigDecimal totalAmount;
    private String status;
    private String remark;
    private Long creatorId;
    private Long auditorId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    private String auditRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime receiveTime;

    // 关联数据
    private String supplierName;
    private String warehouseName;
    private String creatorName;
    private String auditorName;
    private List<PurchaseOrderItem> items;
}


