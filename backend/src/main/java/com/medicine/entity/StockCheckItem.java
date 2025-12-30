package com.medicine.entity;

import lombok.Data;
import java.io.Serializable;

/**
 * 库存盘点明细实体
 */
@Data
public class StockCheckItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long checkId;
    private Long stockId;
    private Integer bookQuantity;
    private Integer actualQuantity;
    private Integer difference;
    private String remark;

    // 关联数据
    private String medicineName;
    private String batchNumber;
}


