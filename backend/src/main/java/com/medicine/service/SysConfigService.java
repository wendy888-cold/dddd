package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.SysConfig;

/**
 * 系统参数服务接口
 */
public interface SysConfigService {
    PageResult<SysConfig> getConfigList(Integer page, Integer size);
    SysConfig getConfigByKey(String key);
    void saveConfig(SysConfig config);
    void updateConfig(SysConfig config);
    void deleteConfig(Long id);
}

