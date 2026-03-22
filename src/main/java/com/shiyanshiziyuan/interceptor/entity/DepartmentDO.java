package com.shiyanshiziyuan.interceptor.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 院系实体类
 * 对应数据库表：t_department
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "t_department")
public class DepartmentDO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 院系名称
     */
    @Column(name = "dept_name", nullable = false, length = 100)
    private String deptName;

    /**
     * 负责人
     */
    @Column(name = "leader", length = 50)
    private String leader;

    /**
     * 联系电话
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @Column(name = "del_flag", length = 1)
    private String delFlag;

}