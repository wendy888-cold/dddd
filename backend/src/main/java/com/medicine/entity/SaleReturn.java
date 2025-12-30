package com.medicine.entity;

import com.medicine.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售退货单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SaleReturn extends BaseEntity {
    private String returnNo;
    private Long saleOrderId;
    private Long customerId;
    private Long warehouseId;
    private BigDecimal totalAmount;
    private String status;
    private String reason;
    private String remark;
    private Long creatorId;
    private Long auditorId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    // 关联数据
    private String saleOrderNo;
    private String customerName;
    private String warehouseName;
    private String creatorName;
    private String auditorName;
    private List<SaleReturnItem> items;
}

