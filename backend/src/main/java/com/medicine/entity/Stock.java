package com.medicine.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存实体
 */
@Data
public class Stock implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long warehouseId;
    private Long medicineId;
    private String batchNumber;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;
    
    private Integer quantity;
    private Integer availableQuantity;
    private Integer lockedQuantity;
    private Integer isExpired;
    private Integer isNearExpiry;
    private BigDecimal temperature;
    private BigDecimal humidity;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}


