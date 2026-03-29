package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.DamageReportDTO;
import com.shiyanshiziyuan.dto.EquipmentDamageVO;
import com.shiyanshiziyuan.common.PageResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 设备损耗服务接口
 * 
 * @author deqi1
 * @since 2024-01-01
 */
public interface EquipmentDamageService {

    /**
     * 上报设备损耗
     * 
     * @param dto 损耗上报DTO
     * @param userId 上报人ID
     * @param userName 上报人姓名
     * @return 损耗记录ID
     */
    Long reportDamage(DamageReportDTO dto, Long userId, String userName);

    /**
     * 上传损耗图片
     * 
     * @param id 损耗记录ID
     * @param file 图片文件
     * @return 图片URL
     */
    String uploadDamageImage(Long id, MultipartFile file);

    /**
     * 处理设备损耗
     * 
     * @param id 损耗记录ID
     * @param handleResult 处理结果
     * @param handleComment 处理备注
     */
    void handleDamage(Long id, String handleResult, String handleComment);

    /**
     * 获取损耗详情
     * 
     * @param id 损耗记录ID
     * @return 损耗详情
     */
    EquipmentDamageVO getDamageById(Long id);

    /**
     * 分页查询损耗列表
     * 
     * @param equipmentId 设备ID
     * @param status 状态
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<EquipmentDamageVO> listDamages(Long equipmentId, String status, Integer pageNum, Integer pageSize);
}