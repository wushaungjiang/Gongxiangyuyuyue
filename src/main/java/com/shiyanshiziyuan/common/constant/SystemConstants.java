package com.shiyanshiziyuan.common.constant;

/**
 * 系统常量类
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public class SystemConstants {

    /**
     * 用户状态 - 正常
     */
    public static final String USER_STATUS_NORMAL = "0";

    /**
     * 用户状态 - 停用
     */
    public static final String USER_STATUS_DISABLED = "1";

    /**
     * 资源状态 - 空闲
     */
    public static final String RESOURCE_STATUS_IDLE = "0";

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
     * 审批结果 - 通过
     */
    public static final String APPROVAL_RESULT_PASS = "1";

    /**
     * 审批结果 - 驳回
     */
    public static final String APPROVAL_RESULT_REJECT = "2";

    /**
     * 是否可跨院系 - 否
     */
    public static final String CROSS_DEPT_NO = "0";

    /**
     * 是否可跨院系 - 是
     */
    public static final String CROSS_DEPT_YES = "1";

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
     * 菜单可见 - 显示
     */
    public static final String MENU_VISIBLE_SHOW = "0";

    /**
     * 菜单可见 - 隐藏
     */
    public static final String MENU_VISIBLE_HIDE = "1";

    /**
     * 处理状态 - 未处理
     */
    public static final String HANDLE_STATUS_UNHANDLED = "0";

    /**
     * 处理状态 - 已处理
     */
    public static final String HANDLE_STATUS_HANDLED = "1";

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
     * 维护计划状态 - 待执行
     */
    public static final String MAINTENANCE_STATUS_PENDING = "0";

    /**
     * 维护计划状态 - 执行中
     */
    public static final String MAINTENANCE_STATUS_EXECUTING = "1";

    /**
     * 维护计划状态 - 已完成
     */
    public static final String MAINTENANCE_STATUS_COMPLETED = "2";

    /**
     * 维护计划状态 - 已取消
     */
    public static final String MAINTENANCE_STATUS_CANCELLED = "3";

    /**
     * 备份类型 - 手动
     */
    public static final String BACKUP_TYPE_MANUAL = "0";

    /**
     * 备份类型 - 自动
     */
    public static final String BACKUP_TYPE_AUTO = "1";

    /**
     * 备份状态 - 成功
     */
    public static final String BACKUP_STATUS_SUCCESS = "0";

    /**
     * 备份状态 - 失败
     */
    public static final String BACKUP_STATUS_FAILED = "1";

    /**
     * 操作状态 - 正常
     */
    public static final Integer OPERATION_STATUS_NORMAL = 0;

    /**
     * 操作状态 - 异常
     */
    public static final Integer OPERATION_STATUS_ERROR = 1;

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
     * 用户状态 - 正常
     */
    public static final String STATUS_NORMAL = "0";

    /**
     * 用户状态 - 停用
     */
    public static final String STATUS_DISABLE = "1";

    /**
     * 删除标志 - 正常
     */
    public static final String DEL_FLAG_NORMAL = "0";

    /**
     * 删除标志 - 已删除
     */
    public static final String DEL_FLAG_DELETED = "1";

}