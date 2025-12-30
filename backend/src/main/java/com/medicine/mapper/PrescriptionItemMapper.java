package com.medicine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicine.entity.PrescriptionItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 处方明细Mapper
 */
@Mapper
public interface PrescriptionItemMapper extends BaseMapper<PrescriptionItem> {
    List<PrescriptionItem> selectByPrescriptionId(@Param("prescriptionId") Long prescriptionId);
}

