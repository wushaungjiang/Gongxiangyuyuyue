package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.util.FileUploadUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileUploadUtil fileUploadUtil;

    /**
     * 上传场地图片
     *
     * @param file 图片文件
     * @return 图片访问路径
     */
    @PostMapping("/upload/lab-room")
    public Result<String> uploadLabRoomImage(@RequestParam("file") MultipartFile file) {
        log.info("上传场地图片");
        try {
            String imageUrl = fileUploadUtil.uploadImage(file, "lab-rooms");
            log.info("场地图片上传成功，路径：{}", imageUrl);
            return Result.success(imageUrl);
        } catch (Exception e) {
            log.error("上传场地图片失败", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }

    /**
     * 上传设备图片
     *
     * @param file 图片文件
     * @return 图片访问路径
     */
    @PostMapping("/upload/equipment")
    public Result<String> uploadEquipmentImage(@RequestParam("file") MultipartFile file) {
        log.info("上传设备图片");
        try {
            String imageUrl = fileUploadUtil.uploadImage(file, "equipment");
            log.info("设备图片上传成功，路径：{}", imageUrl);
            return Result.success(imageUrl);
        } catch (Exception e) {
            log.error("上传设备图片失败", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }

    /**
     * 上传耗材图片
     *
     * @param file 图片文件
     * @return 图片访问路径
     */
    @PostMapping("/upload/consumable")
    public Result<String> uploadConsumableImage(@RequestParam("file") MultipartFile file) {
        log.info("上传耗材图片");
        try {
            String imageUrl = fileUploadUtil.uploadImage(file, "consumables");
            log.info("耗材图片上传成功，路径：{}", imageUrl);
            return Result.success(imageUrl);
        } catch (Exception e) {
            log.error("上传耗材图片失败", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }

    /**
     * 通用图片上传接口
     *
     * @param module 模块名称（lab-rooms、equipment、consumables）
     * @param file 图片文件
     * @return 图片访问路径
     */
    @PostMapping("/upload/{module}")
    public Result<String> uploadImage(
            @PathVariable String module,
            @RequestParam("file") MultipartFile file) {
        log.info("上传{}图片", module);
        try {
            String imageUrl = fileUploadUtil.uploadImage(file, module);
            log.info("{}图片上传成功，路径：{}", module, imageUrl);
            return Result.success(imageUrl);
        } catch (Exception e) {
            log.error("上传{}图片失败", module, e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }
}