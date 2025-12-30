package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.Medicine;
import com.medicine.entity.Prescription;
import com.medicine.entity.PrescriptionItem;
import com.medicine.mapper.MedicineMapper;
import com.medicine.mapper.MedicineTagMapper;
import com.medicine.mapper.PrescriptionItemMapper;
import com.medicine.mapper.PrescriptionMapper;
import com.medicine.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 处方服务实现
 */
@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private PrescriptionItemMapper prescriptionItemMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Override
    public PageResult<Prescription> getPrescriptionList(Integer page, Integer size, String prescriptionNo, Long customerId, String status) {
        Page<Prescription> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Prescription::getDeleted, 0);
        
        if (StringUtils.hasText(prescriptionNo)) {
            wrapper.like(Prescription::getPrescriptionNo, prescriptionNo);
        }
        if (customerId != null) {
            wrapper.eq(Prescription::getCustomerId, customerId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Prescription::getStatus, status);
        }
        
        wrapper.orderByDesc(Prescription::getCreateTime);
        Page<Prescription> prescriptionPage = prescriptionMapper.selectPage(pageParam, wrapper);
        
        // 填充关联数据
        prescriptionPage.getRecords().forEach(prescription -> {
            List<PrescriptionItem> items = prescriptionItemMapper.selectByPrescriptionId(prescription.getId());
            prescription.setItems(items);
        });
        
        return new PageResult<>(prescriptionPage.getTotal(), prescriptionPage.getRecords());
    }

    @Override
    public Prescription getPrescriptionById(Long id) {
        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        List<PrescriptionItem> items = prescriptionItemMapper.selectByPrescriptionId(id);
        prescription.setItems(items);
        return prescription;
    }

    @Override
    @Transactional
    public void savePrescription(Prescription prescription) {
        // 生成处方编号
        if (prescription.getPrescriptionNo() == null || prescription.getPrescriptionNo().isEmpty()) {
            prescription.setPrescriptionNo("RX" + System.currentTimeMillis());
        }
        prescription.setStatus("PENDING");
        prescriptionMapper.insert(prescription);
        
        // 保存明细
        if (prescription.getItems() != null && !prescription.getItems().isEmpty()) {
            for (PrescriptionItem item : prescription.getItems()) {
                item.setPrescriptionId(prescription.getId());
                prescriptionItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void updatePrescription(Prescription prescription) {
        Prescription existPrescription = prescriptionMapper.selectById(prescription.getId());
        if (existPrescription == null) {
            throw new RuntimeException("处方不存在");
        }
        
        // 只有待审核状态才能修改
        if (!"PENDING".equals(existPrescription.getStatus())) {
            throw new RuntimeException("只有待审核状态的处方才能修改");
        }
        
        prescriptionMapper.updateById(prescription);
        
        // 更新明细
        if (prescription.getItems() != null) {
            // 删除旧明细
            prescriptionItemMapper.delete(
                    new LambdaQueryWrapper<PrescriptionItem>()
                            .eq(PrescriptionItem::getPrescriptionId, prescription.getId())
            );
            // 插入新明细
            for (PrescriptionItem item : prescription.getItems()) {
                item.setPrescriptionId(prescription.getId());
                prescriptionItemMapper.insert(item);
            }
        }
    }

    @Override
    public void deletePrescription(Long id) {
        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        // 只有待审核状态才能删除
        if (!"PENDING".equals(prescription.getStatus())) {
            throw new RuntimeException("只有待审核状态的处方才能删除");
        }
        prescriptionMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void auditPrescription(Long id, Long auditorId, String auditRemark, Boolean approved) {
        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        
        if (!"PENDING".equals(prescription.getStatus())) {
            throw new RuntimeException("只能审核待审核状态的处方");
        }
        
        // 基础合规性校验
        if (approved) {
            List<PrescriptionItem> items = prescriptionItemMapper.selectByPrescriptionId(id);
            for (PrescriptionItem item : items) {
                Medicine medicine = medicineMapper.selectById(item.getMedicineId());
                if (medicine != null) {
                    // 检查是否为处方药（这里简化处理，实际应该查询标签关联表）
                    // 如果是处方药，必须关联处方
                    // 这里可以添加更复杂的校验逻辑
                }
            }
        }
        
        prescription.setAuditorId(auditorId);
        prescription.setAuditTime(LocalDateTime.now());
        prescription.setAuditRemark(auditRemark);
        prescription.setStatus(approved ? "APPROVED" : "REJECTED");
        
        prescriptionMapper.updateById(prescription);
    }
}

