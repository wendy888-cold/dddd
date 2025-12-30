package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.SysDict;
import com.medicine.mapper.SysDictMapper;
import com.medicine.service.SysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 系统字典服务实现
 */
@Service
public class SysDictServiceImpl implements SysDictService {

    @Autowired
    private SysDictMapper dictMapper;

    @Override
    public PageResult<SysDict> getDictList(Integer page, Integer size, String dictType) {
        Page<SysDict> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDeleted, 0);
        
        if (StringUtils.hasText(dictType)) {
            wrapper.eq(SysDict::getDictType, dictType);
        }
        
        wrapper.orderByAsc(SysDict::getSortOrder);
        Page<SysDict> dictPage = dictMapper.selectPage(pageParam, wrapper);
        
        return new PageResult<>(dictPage.getTotal(), dictPage.getRecords());
    }

    @Override
    public List<SysDict> getDictByType(String dictType) {
        return dictMapper.selectByDictType(dictType);
    }

    @Override
    public void saveDict(SysDict dict) {
        SysDict existDict = dictMapper.selectOne(
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getDictType, dict.getDictType())
                        .eq(SysDict::getDictCode, dict.getDictCode())
                        .eq(SysDict::getDeleted, 0)
        );
        if (existDict != null) {
            throw new RuntimeException("字典编码已存在");
        }
        dictMapper.insert(dict);
    }

    @Override
    public void updateDict(SysDict dict) {
        SysDict existDict = dictMapper.selectById(dict.getId());
        if (existDict == null) {
            throw new RuntimeException("字典不存在");
        }
        dictMapper.updateById(dict);
    }

    @Override
    public void deleteDict(Long id) {
        dictMapper.deleteById(id);
    }
}

