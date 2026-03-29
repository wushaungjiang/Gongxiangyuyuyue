package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.util.JwtUtils;
import com.shiyanshiziyuan.dto.BackupRequestDTO;
import com.shiyanshiziyuan.dto.DatabaseBackupDTO;
import com.shiyanshiziyuan.entity.DatabaseBackupDO;
import com.shiyanshiziyuan.interceptor.entity.UserDO;
import com.shiyanshiziyuan.repository.DatabaseBackupRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.DatabaseBackupService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据库备份服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
public class DatabaseBackupServiceImpl implements DatabaseBackupService {

    @Autowired
    private DatabaseBackupRepository backupRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtils jwtUtils;

    @Value("${backup.path:./backups}")
    private String backupPath;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.datasource.password}")
    private String datasourcePassword;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DatabaseBackupDTO createBackup(BackupRequestDTO dto) {
        log.info("开始创建数据库备份，类型: {}", dto.getBackupType());

        // 创建备份目录
        Path backupDir = Paths.get(backupPath);
        if (!Files.exists(backupDir)) {
            try {
                Files.createDirectories(backupDir);
            } catch (IOException e) {
                log.error("创建备份目录失败", e);
                throw new RuntimeException("创建备份目录失败: " + e.getMessage());
            }
        }

        // 生成备份文件名
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "backup_" + timestamp + ".sql";
        String filePath = backupPath + File.separator + fileName;

        // 创建备份记录
        DatabaseBackupDO backup = DatabaseBackupDO.builder()
                .fileName(fileName)
                .filePath(filePath)
                .backupType(dto.getBackupType())
                .status("IN_PROGRESS")
                .description(dto.getDescription())
                .createTime(LocalDateTime.now())
                .createBy(jwtUtils.getCurrentUserId())
                .build();

        backup = backupRepository.save(backup);

        try {
            // 执行备份命令
            executeBackup(filePath);

            // 更新备份状态
            File backupFile = new File(filePath);
            backup.setStatus("SUCCESS");
            backup.setFileSize(backupFile.length());
            backup.setUpdateTime(LocalDateTime.now());
            backup = backupRepository.save(backup);

            log.info("数据库备份成功: {}", fileName);
            return convertToDTO(backup);

        } catch (Exception e) {
            log.error("数据库备份失败", e);
            backup.setStatus("FAILED");
            backup.setDescription(dto.getDescription() + " - 失败原因: " + e.getMessage());
            backup.setUpdateTime(LocalDateTime.now());
            backupRepository.save(backup);
            throw new RuntimeException("数据库备份失败: " + e.getMessage());
        }
    }

    @Override
    public PageResult<DatabaseBackupDTO> getBackupList(String backupType, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        
        Page<DatabaseBackupDO> backupPage;
        if (backupType != null && !backupType.isEmpty()) {
            backupPage = backupRepository.findByBackupType(backupType, pageable);
        } else {
            backupPage = backupRepository.findAll(pageable);
        }

        List<DatabaseBackupDTO> dtoList = backupPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(dtoList, backupPage.getTotalElements(), page, size);
    }

    @Override
    public DatabaseBackupDTO getBackupById(Long id) {
        DatabaseBackupDO backup = backupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("备份记录不存在"));
        return convertToDTO(backup);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBackup(Long id) {
        DatabaseBackupDO backup = backupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("备份记录不存在"));

        // 删除文件
        File file = new File(backup.getFilePath());
        if (file.exists()) {
            if (!file.delete()) {
                log.warn("删除备份文件失败: {}", backup.getFilePath());
            }
        }

        // 删除记录
        backupRepository.delete(backup);
        log.info("删除备份记录: {}", id);
        return true;
    }

    @Override
    public void downloadBackup(Long id, HttpServletResponse response) {
        DatabaseBackupDO backup = backupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("备份记录不存在"));

        File file = new File(backup.getFilePath());
        if (!file.exists()) {
            throw new RuntimeException("备份文件不存在");
        }

        try {
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + backup.getFileName());
            response.setContentLengthLong(file.length());

            try (InputStream is = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
            }

            log.info("下载备份文件: {}", backup.getFileName());

        } catch (IOException e) {
            log.error("下载备份文件失败", e);
            throw new RuntimeException("下载备份文件失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean restoreDatabase(Long id) {
        log.info("开始恢复数据库，备份ID: {}", id);

        DatabaseBackupDO backup = backupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("备份记录不存在"));

        if (!"SUCCESS".equals(backup.getStatus())) {
            throw new RuntimeException("只能恢复成功的备份");
        }

        File backupFile = new File(backup.getFilePath());
        if (!backupFile.exists()) {
            throw new RuntimeException("备份文件不存在");
        }

        try {
            // 执行恢复命令
            executeRestore(backup.getFilePath());

            log.info("数据库恢复成功");
            return true;

        } catch (Exception e) {
            log.error("数据库恢复失败", e);
            throw new RuntimeException("数据库恢复失败: " + e.getMessage());
        }
    }

    @Override
    public List<DatabaseBackupDTO> getRecentBackups(Integer limit) {
        List<DatabaseBackupDO> backups = backupRepository.findByStatusOrderByCreateTimeDesc("SUCCESS");
        return backups.stream()
                .limit(limit)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanExpiredBackups(Integer days) {
        log.info("开始清理{}天前的备份", days);

        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(days);
        List<DatabaseBackupDO> allBackups = backupRepository.findAll();

        int count = 0;
        for (DatabaseBackupDO backup : allBackups) {
            if (backup.getCreateTime().isBefore(cutoffTime)) {
                // 删除文件
                File file = new File(backup.getFilePath());
                if (file.exists()) {
                    if (file.delete()) {
                        count++;
                    }
                }
                // 删除记录
                backupRepository.delete(backup);
            }
        }

        log.info("清理过期备份完成，共清理{}个", count);
        return count;
    }

    @Override
    public String checkBackupStatus(Long id) {
        DatabaseBackupDO backup = backupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("备份记录不存在"));
        return backup.getStatus();
    }

    /**
     * 执行数据库备份
     */
    private void executeBackup(String filePath) throws Exception {
        // 解析数据库连接信息
        String dbName = extractDatabaseName(datasourceUrl);
        
        // 构建mysqldump命令
        ProcessBuilder processBuilder = new ProcessBuilder(
                "mysqldump",
                "-h" + extractHost(datasourceUrl),
                "-P" + extractPort(datasourceUrl),
                "-u" + datasourceUsername,
                "-p" + datasourcePassword,
                "--single-transaction",
                "--routines",
                "--triggers",
                dbName
        );

        processBuilder.redirectOutput(new File(filePath));
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("备份命令执行失败，退出码: " + exitCode);
        }
    }

    /**
     * 执行数据库恢复
     */
    private void executeRestore(String filePath) throws Exception {
        String dbName = extractDatabaseName(datasourceUrl);

        // 构建mysql命令
        ProcessBuilder processBuilder = new ProcessBuilder(
                "mysql",
                "-h" + extractHost(datasourceUrl),
                "-P" + extractPort(datasourceUrl),
                "-u" + datasourceUsername,
                "-p" + datasourcePassword,
                dbName
        );

        processBuilder.redirectInput(new File(filePath));
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("恢复命令执行失败，退出码: " + exitCode);
        }
    }

    /**
     * 从JDBC URL中提取数据库名
     */
    private String extractDatabaseName(String url) {
        int lastSlash = url.lastIndexOf('/');
        int questionMark = url.indexOf('?', lastSlash);
        if (questionMark > 0) {
            return url.substring(lastSlash + 1, questionMark);
        }
        return url.substring(lastSlash + 1);
    }

    /**
     * 从JDBC URL中提取主机
     */
    private String extractHost(String url) {
        int start = url.indexOf("://") + 3;
        int end = url.indexOf(':', start);
        return url.substring(start, end);
    }

    /**
     * 从JDBC URL中提取端口
     */
    private String extractPort(String url) {
        int start = url.indexOf("://") + 3;
        start = url.indexOf(':', start) + 1;
        int end = url.indexOf('/', start);
        return url.substring(start, end);
    }

    /**
     * 转换为DTO
     */
    private DatabaseBackupDTO convertToDTO(DatabaseBackupDO backup) {
        DatabaseBackupDTO dto = DatabaseBackupDTO.builder()
                .id(backup.getId())
                .fileName(backup.getFileName())
                .filePath(backup.getFilePath())
                .fileSize(backup.getFileSize())
                .backupType(backup.getBackupType())
                .status(backup.getStatus())
                .description(backup.getDescription())
                .createTime(backup.getCreateTime())
                .createBy(backup.getCreateBy())
                .build();

        // 查询创建人姓名
        if (backup.getCreateBy() != null) {
            userRepository.findById(backup.getCreateBy())
                    .map(UserDO::getRealName)
                    .ifPresent(dto::setCreateByName);
        }

        return dto;
    }
}