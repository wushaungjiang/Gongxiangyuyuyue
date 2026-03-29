package com.shiyanshiziyuan.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传工具类
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Component
public class FileUploadUtil {

    @Value("${file.upload.path:E:/lab-resource-upload/}")
    private String uploadPath;

    /**
     * 上传图片文件
     *
     * @param file 图片文件
     * @param module 模块名称（如：lab-rooms、equipment、consumables）
     * @return 图片访问路径
     * @throws IOException IO异常
     */
    public String uploadImage(MultipartFile file, String module) throws IOException {
        // 校验文件
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 获取文件扩展名
        String extension = "";
        int lastDotIndex = originalFilename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            extension = originalFilename.substring(lastDotIndex);
        }

        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("只能上传图片文件");
        }

        // 校验文件大小（最大2MB）
        long maxSize = 2 * 1024 * 1024; // 2MB
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("图片大小不能超过2MB");
        }

        // 生成新文件名
        String newFilename = UUID.randomUUID().toString() + extension;

        // 按日期创建子目录
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = module + "/" + datePath;

        // 创建目录
        Path directoryPath = Paths.get(uploadPath, relativePath);
        Files.createDirectories(directoryPath);

        // 保存文件
        Path filePath = directoryPath.resolve(newFilename);
        file.transferTo(filePath.toFile());

        // 构建访问路径
        String imageUrl = "/uploads/" + relativePath + "/" + newFilename;

        log.info("文件上传成功，路径：{}", imageUrl);
        return imageUrl;
    }
}
