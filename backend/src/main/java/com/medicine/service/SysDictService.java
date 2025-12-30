package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.SysDict;
import java.util.List;

/**
 * 系统字典服务接口
 */
public interface SysDictService {
    PageResult<SysDict> getDictList(Integer page, Integer size, String dictType);
    List<SysDict> getDictByType(String dictType);
    void saveDict(SysDict dict);
    void updateDict(SysDict dict);
    void deleteDict(Long id);
}

