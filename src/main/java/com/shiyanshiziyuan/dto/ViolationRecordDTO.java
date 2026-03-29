
package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 违规记录DTO
 *
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class ViolationRecordDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String resourceType;
    private Long resourceId;
    private String resourceName;
    private Long reservationId;
    private String violationType;
    private String violationDesc;
    private String penaltyType;
    private Integer penaltyDays;
    private Integer penaltyScore;
    private String status;
    private String handleTime;
    private Long handlerId;
    private String handlerName;
    private String handleComment;
    private String createTime;
    private String updateTime;
    
    // 扩展字段
    private String violationTypeText;
    private String statusText;
    private String resourceTypeText;
    private String penaltyTypeText;
}
