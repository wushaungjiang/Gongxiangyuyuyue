package com.shiyanshiziyuan.dto;

import java.time.LocalDateTime;

/**
 * 导出记录DTO
 */
public class ExportRecordDTO {
    
    private Long id;
    
    /**
     * 导出类型
     */
    private String exportType;
    
    /**
     * 导出类型名称
     */
    private String exportTypeName;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 导出状态
     */
    private String status;
    
    /**
     * 导出状态名称
     */
    private String statusName;
    
    /**
     * 导出人
     */
    private String operatorName;
    
    /**
     * 导出时间
     */
    private LocalDateTime exportTime;
    
    /**
     * 文件大小
     */
    private String fileSize;
    
    /**
     * 备注
     */
    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getExportType() {
        return exportType;
    }

    public void setExportType(String exportType) {
        this.exportType = exportType;
    }

    public String getExportTypeName() {
        return exportTypeName;
    }

    public void setExportTypeName(String exportTypeName) {
        this.exportTypeName = exportTypeName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public LocalDateTime getExportTime() {
        return exportTime;
    }

    public void setExportTime(LocalDateTime exportTime) {
        this.exportTime = exportTime;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}