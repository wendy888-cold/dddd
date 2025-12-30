package com.medicine.entity;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 销售单明细实体
 */
@Data
public class SaleOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long orderId;
    private Long medicineId;
    private Long stockId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String batchNumber;
    private String electronicCode;
    private String remark;

    // 关联数据
    private String medicineName;
    private String medicineCode;
    private String specification;
}

