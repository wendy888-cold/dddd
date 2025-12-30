package com.medicine.entity;

import lombok.Data;
import java.io.Serializable;

/**
 * 库存调拨明细实体
 */
@Data
public class StockTransferItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long transferId;
    private Long stockId;
    private Integer quantity;
    private String remark;

    // 关联数据
    private String medicineName;
    private String batchNumber;
}


