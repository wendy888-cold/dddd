package com.medicine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicine.entity.MedicineTrace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 药品溯源Mapper
 */
@Mapper
public interface MedicineTraceMapper extends BaseMapper<MedicineTrace> {
    List<MedicineTrace> selectByElectronicCode(@Param("electronicCode") String electronicCode);
}

