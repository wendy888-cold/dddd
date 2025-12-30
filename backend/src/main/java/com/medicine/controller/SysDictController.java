package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.SysDict;
import com.medicine.service.SysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统字典管理控制器
 */
@RestController
@RequestMapping("/system/dict")
public class SysDictController {

    @Autowired
    private SysDictService dictService;

    @GetMapping("/list")
    public Result<PageResult<SysDict>> getDictList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String dictType) {
        PageResult<SysDict> result = dictService.getDictList(page, size, dictType);
        return Result.success(result);
    }

    @GetMapping("/type/{dictType}")
    public Result<List<SysDict>> getDictByType(@PathVariable String dictType) {
        List<SysDict> result = dictService.getDictByType(dictType);
        return Result.success(result);
    }

    @PostMapping
    public Result<Void> saveDict(@RequestBody SysDict dict) {
        dictService.saveDict(dict);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateDict(@RequestBody SysDict dict) {
        dictService.updateDict(dict);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteDict(@PathVariable Long id) {
        dictService.deleteDict(id);
        return Result.success();
    }
}

