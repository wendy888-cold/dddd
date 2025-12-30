package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.MedicineTrace;
import com.medicine.mapper.MedicineTraceMapper;
import com.medicine.service.MedicineTraceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 药品溯源服务实现
 */
@Service
public class MedicineTraceServiceImpl implements MedicineTraceService {

    @Autowired
    private MedicineTraceMapper traceMapper;

    @Override
    public PageResult<MedicineTrace> getTraceList(Integer page, Integer size, String electronicCode, Long medicineId) {
        Page<MedicineTrace> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<MedicineTrace> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(electronicCode)) {
            wrapper.eq(MedicineTrace::getElectronicCode, electronicCode);
        }
        if (medicineId != null) {
            wrapper.eq(MedicineTrace::getMedicineId, medicineId);
        }
        
        wrapper.orderByDesc(MedicineTrace::getOperationTime);
        Page<MedicineTrace> tracePage = traceMapper.selectPage(pageParam, wrapper);
        
        return new PageResult<>(tracePage.getTotal(), tracePage.getRecords());
    }

    @Override
    public List<MedicineTrace> getTraceByElectronicCode(String electronicCode) {
        return traceMapper.selectByElectronicCode(electronicCode);
    }
}

