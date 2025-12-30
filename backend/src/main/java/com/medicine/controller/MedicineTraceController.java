package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.MedicineTrace;
import com.medicine.service.MedicineTraceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 药品溯源管理控制器
 */
@RestController
@RequestMapping("/medicine/trace")
public class MedicineTraceController {

    @Autowired
    private MedicineTraceService traceService;

    @GetMapping("/list")
    public Result<PageResult<MedicineTrace>> getTraceList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String electronicCode,
            @RequestParam(required = false) Long medicineId) {
        PageResult<MedicineTrace> result = traceService.getTraceList(page, size, electronicCode, medicineId);
        return Result.success(result);
    }

    @GetMapping("/code/{electronicCode}")
    public Result<List<MedicineTrace>> getTraceByElectronicCode(@PathVariable String electronicCode) {
        List<MedicineTrace> result = traceService.getTraceByElectronicCode(electronicCode);
        return Result.success(result);
    }
}

