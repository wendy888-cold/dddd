package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.SysConfig;
import com.medicine.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统参数管理控制器
 */
@RestController
@RequestMapping("/system/config")
public class SysConfigController {

    @Autowired
    private SysConfigService configService;

    @GetMapping("/list")
    public Result<PageResult<SysConfig>> getConfigList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<SysConfig> result = configService.getConfigList(page, size);
        return Result.success(result);
    }

    @GetMapping("/key/{key}")
    public Result<SysConfig> getConfigByKey(@PathVariable String key) {
        SysConfig config = configService.getConfigByKey(key);
        return Result.success(config);
    }

    @PostMapping
    public Result<Void> saveConfig(@RequestBody SysConfig config) {
        configService.saveConfig(config);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateConfig(@RequestBody SysConfig config) {
        configService.updateConfig(config);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteConfig(@PathVariable Long id) {
        configService.deleteConfig(id);
        return Result.success();
    }
}

