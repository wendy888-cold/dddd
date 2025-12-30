package com.medicine.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.SysLoginLog;
import com.medicine.mapper.SysLoginLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 登录日志控制器
 */
@RestController
@RequestMapping("/system/loginLog")
public class SysLoginLogController {

    @Autowired
    private SysLoginLogMapper loginLogMapper;

    @GetMapping("/list")
    public Result<PageResult<SysLoginLog>> getLoginLogList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username) {
        Page<SysLoginLog> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<>();
        
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysLoginLog::getUsername, username);
        }
        
        wrapper.orderByDesc(SysLoginLog::getLoginTime);
        Page<SysLoginLog> logPage = loginLogMapper.selectPage(pageParam, wrapper);
        
        return Result.success(new PageResult<>(logPage.getTotal(), logPage.getRecords()));
    }
}


