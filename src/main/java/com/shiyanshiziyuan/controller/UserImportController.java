package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.dto.BatchImportResultDTO;
import com.shiyanshiziyuan.service.UserManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户批量导入控制器
 */
@RestController
@RequestMapping("/api/user-import")
public class UserImportController {

    @Autowired
    private UserManageService userManageService;

    /**
     * 下载导入模板
     */
    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        return userManageService.downloadImportTemplate();
    }

    /**
     * 批量导入用户
     */
    @PostMapping("/import")
    public ResponseEntity<BatchImportResultDTO> importUsers(@RequestParam("file") MultipartFile file) {
        BatchImportResultDTO result = userManageService.importUsers(file);
        return ResponseEntity.ok(result);
    }
}