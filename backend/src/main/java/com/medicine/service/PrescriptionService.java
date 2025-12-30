package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.Prescription;

/**
 * 处方服务接口
 */
public interface PrescriptionService {
    PageResult<Prescription> getPrescriptionList(Integer page, Integer size, String prescriptionNo, Long customerId, String status);
    Prescription getPrescriptionById(Long id);
    void savePrescription(Prescription prescription);
    void updatePrescription(Prescription prescription);
    void deletePrescription(Long id);
    void auditPrescription(Long id, Long auditorId, String auditRemark, Boolean approved);
}

