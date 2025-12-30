package com.medicine.entity;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 报损报溢明细实体
 */
@Data
public class StockAdjustmentItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long adjustmentId;
    private Long stockId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String remark;

    // 关联数据
    private String medicineName;
    private String batchNumber;
}


