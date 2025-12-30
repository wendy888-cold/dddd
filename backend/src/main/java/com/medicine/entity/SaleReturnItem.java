package com.medicine.entity;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 销售退货明细实体
 */
@Data
public class SaleReturnItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long returnId;
    private Long medicineId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String electronicCode;
    private String remark;

    // 关联数据
    private String medicineName;
    private String medicineCode;
}

