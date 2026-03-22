package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 系统公告实体类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_announcement")
public class AnnouncementDO extends BaseEntity {

    /**
     * 公告标题
     */
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    /**
     * 公告内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 公告类型（0普通公告 1重要公告 2紧急公告）
     */
    @Column(name = "type", length = 1)
    private String type;

    /**
     * 状态（0草稿 1已发布 2已下线）
     */
    @Column(name = "status", length = 1)
    private String status;

    /**
     * 发布时间
     */
    @Column(name = "publish_time")
    private LocalDateTime publishTime;

    /**
     * 发布人ID
     */
    @Column(name = "publisher_id")
    private Long publisherId;

    /**
     * 发布人姓名
     */
    @Column(name = "publisher_name", length = 50)
    private String publisherName;

    /**
     * 浏览次数
     */
    @Column(name = "view_count")
    private Integer viewCount;
    
    /**
     * 是否置顶
     */
    @Column(name = "is_top")
    private Boolean isTop;
    
    /**
     * 优先级
     */
    @Column(name = "priority")
    private Integer priority;
    
    /**
     * 过期时间
     */
    @Column(name = "expire_time")
    private LocalDateTime expireTime;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;
}