package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.LabRoomCreateDTO;
import com.shiyanshiziyuan.dto.LabRoomQueryDTO;
import com.shiyanshiziyuan.dto.LabRoomUpdateDTO;
import com.shiyanshiziyuan.dto.LabRoomVO;
import com.shiyanshiziyuan.common.PageResult;

import java.util.List;

/**
 * 实验室场地服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface LabRoomService {

    /**
     * 创建场地
     * 
     * @param createDTO 场地创建DTO
     * @return 场地VO
     */
    LabRoomVO createLabRoom(LabRoomCreateDTO createDTO);

    /**
     * 更新场地信息
     * 
     * @param updateDTO 场地更新DTO
     * @return 场地VO
     */
    LabRoomVO updateLabRoom(LabRoomUpdateDTO updateDTO);

    /**
     * 根据ID删除场地
     * 
     * @param id 场地ID
     */
    void deleteLabRoom(Long id);

    /**
     * 根据ID查询场地
     * 
     * @param id 场地ID
     * @return 场地VO
     */
    LabRoomVO getLabRoomById(Long id);

    /**
     * 分页查询场地列表
     * 
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<LabRoomVO> listLabRooms(LabRoomQueryDTO queryDTO);

    /**
     * 根据状态查询场地列表
     * 
     * @param status 状态
     * @return 场地列表
     */
    List<LabRoomVO> listLabRoomsByStatus(String status);

    /**
     * 根据院系ID查询场地列表
     * 
     * @param deptId 院系ID
     * @return 场地列表
     */
    List<LabRoomVO> listLabRoomsByDeptId(Long deptId);

    /**
     * 更新场地状态
     * 
     * @param id 场地ID
     * @param status 状态（0空闲 1占用 2维护中）
     */
    void updateStatus(Long id, String status);

    /**
     * 上传场地图片
     * 
     * @param id 场地ID
     * @param imageUrl 图片路径
     */
    void uploadImage(Long id, String imageUrl);

    /**
     * 查询可跨院系的场地列表
     * 
     * @return 场地列表
     */
    List<LabRoomVO> listCrossDeptLabRooms();

    /**
     * 查询空闲状态的场地列表（支持分页和筛选）
     * 
     * @param deptId 院系 ID（可选）
     * @param categoryId 分类 ID（可选）
     * @param minCapacity 最小容纳人数（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<LabRoomVO> listAvailableLabRoomsPaged(Long deptId, Long categoryId, Integer minCapacity, Integer pageNum, Integer pageSize);

}