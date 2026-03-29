package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.*;

import java.util.List;

/**
 * 设备服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface EquipmentService {

    /**
     * 创建设备
     * 
     * @param dto 设备创建DTO
     * @return 设备ID
     */
    Long createEquipment(EquipmentCreateDTO dto);

    /**
     * 更新设备信息
     * 
     * @param dto 设备更新DTO
     * @return 是否成功
     */
    Boolean updateEquipment(EquipmentUpdateDTO dto);

    /**
     * 删除设备
     * 
     * @param id 设备ID
     * @return 是否成功
     */
    Boolean deleteEquipment(Long id);

    /**
     * 根据ID查询设备详情
     * 
     * @param id 设备ID
     * @return 设备VO
     */
    EquipmentVO getEquipmentById(Long id);

    /**
     * 分页查询设备列表
     * 
     * @param dto 查询条件DTO
     * @return 分页结果
     */
    PageResult<EquipmentVO> getEquipmentPage(EquipmentQueryDTO dto);

    /**
     * 更新设备状态
     * 
     * @param id 设备ID
     * @param status 状态（0空闲 1占用 2维护中 3已报废）
     * @return 是否成功
     */
    Boolean updateEquipmentStatus(Long id, String status);

    /**
     * 根据状态查询设备列表
     * 
     * @param status 状态
     * @return 设备列表
     */
    List<EquipmentVO> getEquipmentByStatus(String status);

    /**
     * 根据院系ID查询设备列表
     * 
     * @param deptId 院系ID
     * @return 设备列表
     */
    List<EquipmentVO> getEquipmentByDeptId(Long deptId);

    /**
     * 查询可跨院系预约的设备列表
     * 
     * @return 设备列表
     */
    List<EquipmentVO> getCrossDeptEquipment();

    /**
     * 上传设备图片
     * 
     * @param id 设备ID
     * @param imageUrl 图片路径
     * @return 是否成功
     */
    Boolean uploadEquipmentImage(Long id, String imageUrl);

    /**
     * 统计各状态设备数量
     * 
     * @return 统计结果
     */
    Object getEquipmentStatusStatistics();

    /**
     * 统计院系设备数量
     * 
     * @param deptId 院系 ID
     * @return 数量
     */
    long countEquipmentByDeptId(Long deptId);

    /**
     * 分页查询可用设备列表（支持筛选）
     * 
     * @param deptId 院系 ID（可选）
     * @param categoryId 分类 ID（可选）
     * @param minStock 最小库存（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<EquipmentVO> listAvailableEquipmentPaged(Long deptId, Long categoryId, Integer minStock, 
                                                         Integer pageNum, Integer pageSize);

}