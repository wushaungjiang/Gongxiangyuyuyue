package com.shiyanshiziyuan.dto;

import lombok.Data;

/**
 * 用户资源收藏 VO
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
public class UserFavoriteVO {

    /**
     * 收藏 ID
     */
    private Long id;

    /**
     * 资源类型 (1:场地 2:设备 3:耗材)
     */
    private String resourceType;

    /**
     * 资源 ID
     */
    private Long resourceId;

    /**
     * 资源名称（关联查询）
     */
    private String resourceName;

    /**
     * 资源图片（关联查询）
     */
    private String resourceImage;

    /**
     * 资源状态（关联查询）
     */
    private String resourceStatus;

    /**
     * 收藏时间
     */
    private String createTime;

}
