package com.medicine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicine.entity.SysDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统字典Mapper
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
    List<SysDict> selectByDictType(@Param("dictType") String dictType);
}

