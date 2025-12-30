package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.Prescription;
import com.medicine.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 处方管理控制器
 */
@RestController
@RequestMapping("/prescription")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @GetMapping("/list")
    public Result<PageResult<Prescription>> getPrescriptionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String prescriptionNo,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String status) {
        PageResult<Prescription> result = prescriptionService.getPrescriptionList(page, size, prescriptionNo, customerId, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Prescription> getPrescriptionById(@PathVariable Long id) {
        Prescription prescription = prescriptionService.getPrescriptionById(id);
        return Result.success(prescription);
    }

    @PostMapping
    public Result<Void> savePrescription(@RequestBody Prescription prescription) {
        prescriptionService.savePrescription(prescription);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updatePrescription(@RequestBody Prescription prescription) {
        prescriptionService.updatePrescription(prescription);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePrescription(@PathVariable Long id) {
        prescriptionService.deletePrescription(id);
        return Result.success();
    }

    @PostMapping("/{id}/audit")
    public Result<Void> auditPrescription(
            @PathVariable Long id,
            @RequestParam Long auditorId,
            @RequestParam(required = false) String auditRemark,
            @RequestParam Boolean approved) {
        prescriptionService.auditPrescription(id, auditorId, auditRemark, approved);
        return Result.success();
    }
}

