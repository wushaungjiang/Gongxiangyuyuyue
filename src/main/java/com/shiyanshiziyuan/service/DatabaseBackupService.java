package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.BackupRequestDTO;
import com.shiyanshiziyuan.dto.DatabaseBackupDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * 数据库备份服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface DatabaseBackupService {

    /**
     * 创建数据库备份
     * 
     * @param dto 备份请求
     * @return 备份信息
     */
    DatabaseBackupDTO createBackup(BackupRequestDTO dto);

    /**
     * 获取备份列表
     * 
     * @param backupType 备份类型
     * @param page 页码
     * @param size 每页大小
     * @return 备份列表
     */
    PageResult<DatabaseBackupDTO> getBackupList(String backupType, Integer page, Integer size);

    /**
     * 获取备份详情
     * 
     * @param id 备份ID
     * @return 备份信息
     */
    DatabaseBackupDTO getBackupById(Long id);

    /**
     * 删除备份文件
     * 
     * @param id 备份ID
     * @return 是否成功
     */
    boolean deleteBackup(Long id);

    /**
     * 下载备份文件
     * 
     * @param id 备份ID
     * @param response HTTP响应
     */
    void downloadBackup(Long id, HttpServletResponse response);

    /**
     * 恢复数据库
     * 
     * @param id 备份ID
     * @return 是否成功
     */
    boolean restoreDatabase(Long id);

    /**
     * 获取最近的备份列表
     * 
     * @param limit 限制数量
     * @return 备份列表
     */
    List<DatabaseBackupDTO> getRecentBackups(Integer limit);

    /**
     * 清理过期备份
     * 
     * @param days 保留天数
     * @return 清理数量
     */
    int cleanExpiredBackups(Integer days);

    /**
     * 检查备份状态
     * 
     * @param id 备份ID
     * @return 备份状态
     */
    String checkBackupStatus(Long id);
}