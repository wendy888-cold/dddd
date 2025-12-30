package com.medicine.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.dto.MedicineImportDTO;
import com.medicine.entity.Medicine;
import com.medicine.mapper.MedicineMapper;
import com.medicine.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 药品服务实现
 */
@Service
public class MedicineServiceImpl implements MedicineService {

    @Autowired
    private MedicineMapper medicineMapper;

    @Override
    public PageResult<Medicine> getMedicineList(Integer page, Integer size, String medicineName, String approvalNumber, String manufacturer) {
        Page<Medicine> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Medicine> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Medicine::getDeleted, 0);
        
        if (StringUtils.hasText(medicineName)) {
            wrapper.like(Medicine::getMedicineName, medicineName);
        }
        if (StringUtils.hasText(approvalNumber)) {
            wrapper.like(Medicine::getApprovalNumber, approvalNumber);
        }
        if (StringUtils.hasText(manufacturer)) {
            wrapper.like(Medicine::getManufacturer, manufacturer);
        }
        
        wrapper.orderByDesc(Medicine::getCreateTime);
        Page<Medicine> medicinePage = medicineMapper.selectPage(pageParam, wrapper);
        
        return new PageResult<>(medicinePage.getTotal(), medicinePage.getRecords());
    }

    @Override
    public Medicine getMedicineById(Long id) {
        Medicine medicine = medicineMapper.selectById(id);
        if (medicine == null) {
            throw new RuntimeException("药品不存在");
        }
        return medicine;
    }

    @Override
    public void saveMedicine(Medicine medicine) {
        // 验证必填字段
        if (!StringUtils.hasText(medicine.getMedicineCode())) {
            throw new RuntimeException("药品编码不能为空");
        }
        if (!StringUtils.hasText(medicine.getMedicineName())) {
            throw new RuntimeException("药品名称不能为空");
        }
        
        // 检查药品编码是否已存在
        Medicine existMedicine = medicineMapper.selectOne(
                new LambdaQueryWrapper<Medicine>()
                        .eq(Medicine::getMedicineCode, medicine.getMedicineCode())
                        .eq(Medicine::getDeleted, 0)
        );
        if (existMedicine != null) {
            throw new RuntimeException("药品编码已存在");
        }
        
        // 验证价格
        if (medicine.getSalePrice() == null || medicine.getSalePrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new RuntimeException("售价不能为空且必须大于等于0");
        }
        
        // 验证单位
        if (!StringUtils.hasText(medicine.getUnit())) {
            throw new RuntimeException("单位不能为空");
        }
        if (!StringUtils.hasText(medicine.getStockUnit())) {
            throw new RuntimeException("库存单位不能为空");
        }
        
        // 设置默认状态
        if (medicine.getStatus() == null) {
            medicine.setStatus(1);
        }
        
        medicineMapper.insert(medicine);
    }

    @Override
    public void updateMedicine(Medicine medicine) {
        if (medicine.getId() == null) {
            throw new RuntimeException("药品ID不能为空");
        }
        
        Medicine existMedicine = medicineMapper.selectById(medicine.getId());
        if (existMedicine == null || existMedicine.getDeleted() == 1) {
            throw new RuntimeException("药品不存在");
        }
        
        // 验证必填字段
        if (!StringUtils.hasText(medicine.getMedicineCode())) {
            throw new RuntimeException("药品编码不能为空");
        }
        if (!StringUtils.hasText(medicine.getMedicineName())) {
            throw new RuntimeException("药品名称不能为空");
        }
        
        // 检查药品编码是否被其他药品使用（排除当前药品）
        Medicine existMedicineByCode = medicineMapper.selectOne(
                new LambdaQueryWrapper<Medicine>()
                        .eq(Medicine::getMedicineCode, medicine.getMedicineCode())
                        .ne(Medicine::getId, medicine.getId())
                        .eq(Medicine::getDeleted, 0)
        );
        if (existMedicineByCode != null) {
            throw new RuntimeException("药品编码已被其他药品使用");
        }
        
        // 验证价格
        if (medicine.getSalePrice() == null || medicine.getSalePrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new RuntimeException("售价不能为空且必须大于等于0");
        }
        
        // 验证单位
        if (!StringUtils.hasText(medicine.getUnit())) {
            throw new RuntimeException("单位不能为空");
        }
        if (!StringUtils.hasText(medicine.getStockUnit())) {
            throw new RuntimeException("库存单位不能为空");
        }
        
        
        medicineMapper.updateById(medicine);
    }

    @Override
    public void deleteMedicine(Long id) {
        medicineMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void importFromExcel(InputStream inputStream) {
        List<String> errorMessages = new ArrayList<>();
        final int[] successCount = {0};
        final int[] failCount = {0};
        
        EasyExcel.read(inputStream, MedicineImportDTO.class, new ReadListener<MedicineImportDTO>() {
            @Override
            public void invoke(MedicineImportDTO data, AnalysisContext context) {
                try {
                    // 跳过空行
                    if (data.getMedicineCode() == null || data.getMedicineCode().trim().isEmpty()) {
                        return;
                    }
                    
                    // 转换为Medicine实体
                    Medicine medicine = new Medicine();
                    medicine.setMedicineCode(data.getMedicineCode().trim());
                    medicine.setMedicineName(data.getMedicineName() != null ? data.getMedicineName().trim() : "");
                    medicine.setApprovalNumber(data.getApprovalNumber() != null ? data.getApprovalNumber().trim() : null);
                    medicine.setSpecification(data.getSpecification() != null ? data.getSpecification().trim() : null);
                    medicine.setDosageForm(data.getDosageForm() != null ? data.getDosageForm().trim() : null);
                    medicine.setManufacturer(data.getManufacturer() != null ? data.getManufacturer().trim() : null);
                    // 转换售价：支持字符串和数字格式
                    BigDecimal salePrice = BigDecimal.ZERO;
                    if (data.getSalePrice() != null && !data.getSalePrice().trim().isEmpty()) {
                        try {
                            salePrice = new BigDecimal(data.getSalePrice().trim().replaceAll(",", ""));
                        } catch (NumberFormatException e) {
                            failCount[0]++;
                            errorMessages.add("第" + (context.readRowHolder().getRowIndex() + 1) + "行：售价格式不正确，请输入数字");
                            return;
                        }
                    }
                    medicine.setSalePrice(salePrice);
                    medicine.setUnit(data.getUnit() != null && !data.getUnit().trim().isEmpty() ? data.getUnit().trim() : "盒");
                    medicine.setStockUnit(data.getStockUnit() != null && !data.getStockUnit().trim().isEmpty() ? data.getStockUnit().trim() : "盒");
                    medicine.setIndication(data.getIndication() != null ? data.getIndication().trim() : null);
                    medicine.setDescription(data.getDescription() != null ? data.getDescription().trim() : null);
                    medicine.setImage(data.getImage() != null ? data.getImage().trim() : null);
                    medicine.setStatus(1);
                    
                    // 检查药品编码是否已存在
                    Medicine existMedicine = medicineMapper.selectOne(
                            new LambdaQueryWrapper<Medicine>()
                                    .eq(Medicine::getMedicineCode, medicine.getMedicineCode())
                                    .eq(Medicine::getDeleted, 0)
                    );
                    
                    if (existMedicine != null) {
                        failCount[0]++;
                        errorMessages.add("第" + (context.readRowHolder().getRowIndex() + 1) + "行：药品编码 " + medicine.getMedicineCode() + " 已存在");
                        return;
                    }
                    
                    // 验证必填字段
                    if (!StringUtils.hasText(medicine.getMedicineName())) {
                        failCount[0]++;
                        errorMessages.add("第" + (context.readRowHolder().getRowIndex() + 1) + "行：药品名称不能为空");
                        return;
                    }
                    
                    // 保存药品
                    medicineMapper.insert(medicine);
                    successCount[0]++;
                } catch (Exception e) {
                    failCount[0]++;
                    errorMessages.add("第" + (context.readRowHolder().getRowIndex() + 1) + "行：导入失败 - " + e.getMessage());
                }
            }
            
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                // 所有数据读取完成
            }
        }).sheet().doRead();
        
        // 如果有错误，抛出异常
        if (failCount[0] > 0) {
            String errorMsg = String.format("导入完成：成功 %d 条，失败 %d 条。失败详情：%s", 
                    successCount[0], failCount[0], String.join("; ", errorMessages));
            throw new RuntimeException(errorMsg);
        }
        
        if (successCount[0] == 0) {
            throw new RuntimeException("没有成功导入任何数据，请检查Excel文件格式");
        }
    }

    @Override
    public void exportToExcel(OutputStream outputStream) {
        // 获取所有药品数据
        List<Medicine> medicines = medicineMapper.selectList(
                new LambdaQueryWrapper<Medicine>()
                        .eq(Medicine::getDeleted, 0)
                        .orderByDesc(Medicine::getCreateTime)
        );
        
        // 转换为导出DTO
        List<MedicineImportDTO> exportData = new ArrayList<>();
        for (Medicine medicine : medicines) {
            MedicineImportDTO dto = new MedicineImportDTO();
            dto.setMedicineCode(medicine.getMedicineCode());
            dto.setMedicineName(medicine.getMedicineName());
            dto.setApprovalNumber(medicine.getApprovalNumber());
            dto.setSpecification(medicine.getSpecification());
            dto.setDosageForm(medicine.getDosageForm());
            dto.setManufacturer(medicine.getManufacturer());
            dto.setSalePrice(medicine.getSalePrice() != null ? medicine.getSalePrice().toString() : "0");
            dto.setUnit(medicine.getUnit());
            dto.setStockUnit(medicine.getStockUnit());
            dto.setIndication(medicine.getIndication());
            dto.setDescription(medicine.getDescription());
            dto.setImage(medicine.getImage());
            exportData.add(dto);
        }
        
        // 写入Excel
        EasyExcel.write(outputStream, MedicineImportDTO.class).sheet("药品数据").doWrite(exportData);
    }
}


