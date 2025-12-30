package com.medicine.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.medicine.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;
import java.util.List;

/**
 * 库存盘点实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StockCheck extends BaseEntity {
    private String checkNo;
    private Long warehouseId;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkDate;
    
    private String checkType;
    private String status;
    private Integer totalProfit;
    private Integer totalLoss;
    private String remark;
    private Long creatorId;

    // 关联数据
    private String warehouseName;
    private String creatorName;
    private List<StockCheckItem> items;
}


