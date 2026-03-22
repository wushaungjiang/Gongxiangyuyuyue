package com.shiyanshiziyuan.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户查询数据传输对象
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserQueryDTO {

    /**
     * 用户名（学号/工号）
     */
    private String userName;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 院系ID
     */
    private Long deptId;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 角色ID
     */
    private Long roleId;

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 10;

}