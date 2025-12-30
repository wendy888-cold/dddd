package com.medicine.entity;

import com.medicine.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报损报溢实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StockAdjustment extends BaseEntity {
    private String adjustmentNo;
    private Long warehouseId;
    private String adjustmentType;
    private BigDecimal totalAmount;
    private String status;
    private String reason;
    private String remark;
    private Long creatorId;
    private Long auditorId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    // 关联数据
    private String warehouseName;
    private String creatorName;
    private String auditorName;
    private List<StockAdjustmentItem> items;
}


