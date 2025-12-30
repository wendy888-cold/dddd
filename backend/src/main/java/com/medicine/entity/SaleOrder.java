package com.medicine.entity;

import com.medicine.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SaleOrder extends BaseEntity {
    private String orderNo;
    private Long customerId;
    private Long prescriptionId;
    private Long warehouseId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal actualAmount;
    private String priceType;
    private String status;
    private String remark;
    private Long creatorId;
    private Long outboundUserId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime outboundTime;

    // 关联数据
    private String customerName;
    private String prescriptionNo;
    private String warehouseName;
    private String creatorName;
    private String outboundUserName;
    private List<SaleOrderItem> items;
}

