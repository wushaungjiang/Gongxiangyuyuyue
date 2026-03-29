
package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 违规记录实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_violation_record")
public class ViolationRecordDO extends BaseEntity {

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 用户姓名
     */
    @Column(name = "user_name", length = 50)
    private String userName;

    /**
     * 资源类型（lab-场地，equipment-设备，consumable-耗材）
     */
    @Column(name = "resource_type", length = 20)
    private String resourceType;

    /**
     * 资源ID
     */
    @Column(name = "resource_id")
    private Long resourceId;

    /**
     * 资源名称
     */
    @Column(name = "resource_name", length = 100)
    private String resourceName;

    /**
     * 关联预约ID
     */
    @Column(name = "reservation_id")
    private Long reservationId;

    /**
     * 违规类型（damage-设备损坏，late_return-逾期归还，misuse-违规使用，safety-安全违规，other-其他）
     */
    @Column(name = "violation_type", length = 50, nullable = false)
    private String violationType;

    /**
     * 违规描述
     */
    @Column(name = "violation_desc", length = 500)
    private String violationDesc;

    /**
     * 处罚类型（warning-警告，ban-禁用，score-扣分）
     */
    @Column(name = "penalty_type", length = 20)
    private String penaltyType;

    /**
     * 禁用天数
     */
    @Column(name = "penalty_days")
    private Integer penaltyDays;

    /**
     * 扣分分数
     */
    @Column(name = "penalty_score")
    private Integer penaltyScore;

    /**
     * 状态（PENDING-待处理，RESOLVED-已处理）
     */
    @Column(name = "status", length = 20)
    private String status;

    /**
     * 处理时间
     */
    @Column(name = "handle_time")
    private LocalDateTime handleTime;

    /**
     * 处理人ID
     */
    @Column(name = "handler_id")
    private Long handlerId;

    /**
     * 处理人姓名
     */
    @Column(name = "handler_name", length = 50)
    private String handlerName;

    /**
     * 处理意见
     */
    @Column(name = "handle_comment", length = 500)
    private String handleComment;

    /**
     * 删除标志（0-正常，1-删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;
}
