package com.medicine.entity;

import com.medicine.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存调拨实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StockTransfer extends BaseEntity {
    private String transferNo;
    private Long fromWarehouseId;
    private Long toWarehouseId;
    private String status;
    private String remark;
    private Long creatorId;
    private Long auditorId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    // 关联数据
    private String fromWarehouseName;
    private String toWarehouseName;
    private String creatorName;
    private String auditorName;
    private List<StockTransferItem> items;
}


