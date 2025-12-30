package com.medicine.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 药品导入DTO
 */
@Data
public class MedicineImportDTO {
    @ExcelProperty(index = 0, value = "药品编码")
    private String medicineCode;

    @ExcelProperty(index = 1, value = "药品名称")
    private String medicineName;

    @ExcelProperty(index = 2, value = "批准文号")
    private String approvalNumber;

    @ExcelProperty(index = 3, value = "规格")
    private String specification;

    @ExcelProperty(index = 4, value = "剂型")
    private String dosageForm;

    @ExcelProperty(index = 5, value = "生产厂家")
    private String manufacturer;

    @ExcelProperty(index = 6, value = "售价")
    private String salePrice;

    @ExcelProperty(index = 7, value = "单位")
    private String unit;

    @ExcelProperty(index = 8, value = "库存单位")
    private String stockUnit;

    @ExcelProperty(index = 9, value = "适用症")
    private String indication;

    @ExcelProperty(index = 10, value = "药品描述")
    private String description;

    @ExcelProperty(index = 11, value = "药品图片URL")
    private String image;
}

