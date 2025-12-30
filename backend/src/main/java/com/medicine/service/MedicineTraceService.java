package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.MedicineTrace;
import java.util.List;

/**
 * 药品溯源服务接口
 */
public interface MedicineTraceService {
    PageResult<MedicineTrace> getTraceList(Integer page, Integer size, String electronicCode, Long medicineId);
    List<MedicineTrace> getTraceByElectronicCode(String electronicCode);
}

