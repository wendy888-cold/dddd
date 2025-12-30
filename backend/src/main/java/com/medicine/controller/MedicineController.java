package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.Medicine;
import com.medicine.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

/**
 * 药品管理控制器
 */
@RestController
@RequestMapping("/medicine")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/list")
    public Result<PageResult<Medicine>> getMedicineList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String medicineName,
            @RequestParam(required = false) String approvalNumber,
            @RequestParam(required = false) String manufacturer) {
        PageResult<Medicine> result = medicineService.getMedicineList(page, size, medicineName, approvalNumber, manufacturer);
        return Result.success(result);
    }

    /**
     * 下载Excel模板
     */
    @GetMapping("/download/template")
    public ResponseEntity<ByteArrayResource> downloadTemplate() {
        try {
            // 创建字节数组输出流
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            
            // 写入Excel文件到内存
            com.alibaba.excel.EasyExcel.write(outputStream, com.medicine.dto.MedicineImportDTO.class)
                    .sheet("药品数据")
                    .doWrite(new java.util.ArrayList<>());
            
            // 转换为字节数组
            byte[] bytes = outputStream.toByteArray();
            ByteArrayResource resource = new ByteArrayResource(bytes);
            
            // 设置响应头
            String fileName = URLEncoder.encode("药品导入模板", "UTF-8").replaceAll("\\+", "%20");
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + fileName + ".xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(bytes.length)
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            String errorMessage = "{\"code\":500,\"message\":\"模板下载失败：" + e.getMessage().replace("\"", "\\\"") + "\"}";
            return ResponseEntity.status(500)
                    .header(HttpHeaders.CONTENT_TYPE, "application/json;charset=UTF-8")
                    .body(new ByteArrayResource(errorMessage.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        }
    }

    /**
     * Excel导出药品
     */
    @GetMapping("/download/export")
    public void exportMedicine(HttpServletResponse response) throws IOException {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("药品数据", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            
            OutputStream outputStream = response.getOutputStream();
            try {
                medicineService.exportToExcel(outputStream);
                outputStream.flush();
            } finally {
                if (outputStream != null) {
                    outputStream.close();
                }
            }
        } catch (Exception e) {
            // 如果响应还未提交，返回JSON错误
            if (!response.isCommitted()) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json");
                response.setCharacterEncoding("utf-8");
                response.getWriter().write("{\"code\":500,\"message\":\"导出失败：" + e.getMessage().replace("\"", "\\\"") + "\"}");
                response.getWriter().flush();
            } else {
                // 响应已提交，无法返回错误，记录日志
                e.printStackTrace();
            }
        }
    }

    @GetMapping("/{id}")
    public Result<Medicine> getMedicineById(@PathVariable Long id) {
        Medicine medicine = medicineService.getMedicineById(id);
        return Result.success(medicine);
    }

    @PostMapping
    public Result<Void> saveMedicine(@RequestBody Medicine medicine) {
        medicineService.saveMedicine(medicine);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateMedicine(@RequestBody Medicine medicine) {
        medicineService.updateMedicine(medicine);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return Result.success();
    }

    /**
     * Excel导入药品
     */
    @PostMapping("/import")
    public Result<String> importMedicine(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return Result.error("文件格式不正确，请上传Excel文件（.xlsx或.xls）");
        }
        
        try {
            InputStream inputStream = file.getInputStream();
            medicineService.importFromExcel(inputStream);
            return Result.success("导入成功");
        } catch (Exception e) {
            return Result.error("导入失败：" + e.getMessage());
        }
    }

}


