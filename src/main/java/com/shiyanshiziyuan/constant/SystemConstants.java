package com.shiyanshiziyuan.constant;

/**
 * 系统常量定义类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public class SystemConstants {

    /**
     * 是否标识 - 是
     */
    public static final String YES = "1";
    
    /**
     * 是否标识 - 否
     */
    public static final String NO = "0";
    
    /**
     * 正常状态
     */
    public static final String STATUS_NORMAL = "0";
    
    /**
     * 停用状态
     */
    public static final String STATUS_DISABLED = "1";
    
    /**
     * 资源类型 - 场地
     */
    public static final String RESOURCE_TYPE_LAB_ROOM = "1";
    
    /**
     * 资源类型 - 设备
     */
    public static final String RESOURCE_TYPE_EQUIPMENT = "2";
    
    /**
     * 资源类型 - 耗材
     */
    public static final String RESOURCE_TYPE_CONSUMABLE = "3";
    
    /**
     * 资源状态 - 空闲
     */
    public static final String RESOURCE_STATUS_AVAILABLE = "0";
    
    /**
     * 资源状态 - 占用
     */
    public static final String RESOURCE_STATUS_OCCUPIED = "1";
    
    /**
     * 资源状态 - 维护中
     */
    public static final String RESOURCE_STATUS_MAINTENANCE = "2";
    
    /**
     * 资源状态 - 已报废
     */
    public static final String RESOURCE_STATUS_SCRAPPED = "3";
    
    /**
     * 预约状态 - 待审批
     */
    public static final String RESERVATION_STATUS_PENDING = "0";
    
    /**
     * 预约状态 - 已通过
     */
    public static final String RESERVATION_STATUS_APPROVED = "1";
    
    /**
     * 预约状态 - 已驳回
     */
    public static final String RESERVATION_STATUS_REJECTED = "2";
    
    /**
     * 预约状态 - 已取消
     */
    public static final String RESERVATION_STATUS_CANCELLED = "3";
    
    /**
     * 预约状态 - 已完成
     */
    public static final String RESERVATION_STATUS_COMPLETED = "4";

    /**
     * 预约状态 - 已超时
     */
    public static final String RESERVATION_STATUS_TIMEOUT = "5";

    /**
     * 维护计划状态 - 待执行
     */
    public static final String MAINTENANCE_STATUS_PENDING = "0";
    
    /**
     * 维护计划状态 - 执行中
     */
    public static final String MAINTENANCE_STATUS_IN_PROGRESS = "1";
    
    /**
     * 维护计划状态 - 已完成
     */
    public static final String MAINTENANCE_STATUS_COMPLETED = "2";
    
    /**
     * 维护计划状态 - 已取消
     */
    public static final String MAINTENANCE_STATUS_CANCELLED = "3";
    
    /**
     * 损坏程度 - 轻微
     */
    public static final String DAMAGE_DEGREE_MINOR = "1";
    
    /**
     * 损坏程度 - 中度
     */
    public static final String DAMAGE_DEGREE_MODERATE = "2";
    
    /**
     * 损坏程度 - 严重
     */
    public static final String DAMAGE_DEGREE_SEVERE = "3";
    
    /**
     * 损坏程度 - 报废
     */
    public static final String DAMAGE_DEGREE_SCRAPPED = "4";
    
    /**
     * 处理状态 - 未处理
     */
    public static final String HANDLE_STATUS_UNHANDLED = "0";
    
    /**
     * 处理状态 - 已处理
     */
    public static final String HANDLE_STATUS_HANDLED = "1";
    
    /**
     * 性别 - 男
     */
    public static final String GENDER_MALE = "0";
    
    /**
     * 性别 - 女
     */
    public static final String GENDER_FEMALE = "1";
    
    /**
     * 性别 - 未知
     */
    public static final String GENDER_UNKNOWN = "2";
    
    /**
     * 菜单类型 - 目录
     */
    public static final String MENU_TYPE_DIRECTORY = "M";
    
    /**
     * 菜单类型 - 菜单
     */
    public static final String MENU_TYPE_MENU = "C";
    
    /**
     * 菜单类型 - 按钮
     */
    public static final String MENU_TYPE_BUTTON = "F";
    
    /**
     * 备份类型 - 手动
     */
    public static final String BACKUP_TYPE_MANUAL = "0";
    
    /**
     * 备份类型 - 自动
     */
    public static final String BACKUP_TYPE_AUTO = "1";
    
    /**
     * 操作状态 - 正常
     */
    public static final Integer OPERATE_STATUS_NORMAL = 0;
    
    /**
     * 操作状态 - 异常
     */
    public static final Integer OPERATE_STATUS_ERROR = 1;
    
    /**
     * 业务类型 - 其他
     */
    public static final Integer BUSINESS_TYPE_OTHER = 0;
    
    /**
     * 业务类型 - 新增
     */
    public static final Integer BUSINESS_TYPE_INSERT = 1;
    
    /**
     * 业务类型 - 修改
     */
    public static final Integer BUSINESS_TYPE_UPDATE = 2;
    
    /**
     * 业务类型 - 删除
     */
    public static final Integer BUSINESS_TYPE_DELETE = 3;

    /**
     * 角色编码 - 超级管理员
     */
    public static final String ROLE_SUPER_ADMIN = "super_admin";

    /**
     * 角色编码 - 管理员
     */
    public static final String ROLE_ADMIN = "admin";

    /**
     * 角色编码 - 实验室管理员
     */
    public static final String ROLE_LAB_MANAGER = "lab_manager";

    /**
     * 角色编码 - 教师
     */
    public static final String ROLE_TEACHER = "teacher";

    /**
     * 角色编码 - 学生
     */
    public static final String ROLE_STUDENT = "student";

    /**
     * 删除标志 - 正常
     */
    public static final String DEL_FLAG_NORMAL = "0";

    /**
     * 删除标志 - 已删除
     */
    public static final String DEL_FLAG_DELETED = "1";

    /**
     * 审批状态 - 通过
     */
    public static final String APPROVAL_STATUS_PASS = "1";

    /**
     * 状态 - 停用
     */
    public static final String STATUS_DISABLE = "1";

}