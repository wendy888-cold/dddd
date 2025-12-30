package com.medicine.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 冷链药品温湿度记录实体
 */
@Data
public class ColdChainRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long stockId;
    private BigDecimal temperature;
    private BigDecimal humidity;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordTime;

    private Long recorderId;
    private String remark;

    // 关联数据
    private String medicineName;
    private String batchNumber;
}


