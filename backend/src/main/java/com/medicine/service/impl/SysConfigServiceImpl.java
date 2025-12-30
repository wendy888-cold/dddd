package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.SysConfig;
import com.medicine.mapper.SysConfigMapper;
import com.medicine.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 系统参数服务实现
 */
@Service
public class SysConfigServiceImpl implements SysConfigService {

    @Autowired
    private SysConfigMapper configMapper;

    @Override
    public PageResult<SysConfig> getConfigList(Integer page, Integer size) {
        Page<SysConfig> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getStatus, 1);
        wrapper.orderByDesc(SysConfig::getCreateTime);
        Page<SysConfig> configPage = configMapper.selectPage(pageParam, wrapper);
        
        return new PageResult<>(configPage.getTotal(), configPage.getRecords());
    }

    @Override
    public SysConfig getConfigByKey(String key) {
        return configMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>()
                        .eq(SysConfig::getConfigKey, key)
                        .eq(SysConfig::getStatus, 1)
        );
    }

    @Override
    public void saveConfig(SysConfig config) {
        SysConfig existConfig = configMapper.selectOne(
                new LambdaQueryWrapper<SysConfig>()
                        .eq(SysConfig::getConfigKey, config.getConfigKey())
        );
        if (existConfig != null) {
            throw new RuntimeException("参数键已存在");
        }
        configMapper.insert(config);
    }

    @Override
    public void updateConfig(SysConfig config) {
        SysConfig existConfig = configMapper.selectById(config.getId());
        if (existConfig == null) {
            throw new RuntimeException("参数不存在");
        }
        configMapper.updateById(config);
    }

    @Override
    public void deleteConfig(Long id) {
        configMapper.deleteById(id);
    }
}

