package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.Medicine;

/**
 * 药品服务接口
 */
public interface MedicineService {
    PageResult<Medicine> getMedicineList(Integer page, Integer size, String medicineName, String approvalNumber, String manufacturer);
    Medicine getMedicineById(Long id);
    void saveMedicine(Medicine medicine);
    void updateMedicine(Medicine medicine);
    void deleteMedicine(Long id);
    void importFromExcel(java.io.InputStream inputStream);
    void exportToExcel(java.io.OutputStream outputStream);
}

