package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.*;
import com.shiyanshiziyuan.service.EquipmentService;
import com.shiyanshiziyuan.util.FileUploadUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 设备管理Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final FileUploadUtil fileUploadUtil;

    /**
     * 创建设备
     * 
     * @param dto 设备创建DTO
     * @param request HTTP请求
     * @return 设备ID
     */
    @PostMapping
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Long> createEquipment(@Valid @RequestBody EquipmentCreateDTO dto, HttpServletRequest request) {
        log.info("创建设备：{}", dto.getEquipmentName());
        Long equipmentId = equipmentService.createEquipment(dto);
        return Result.success(equipmentId);
    }

    /**
     * 更新设备信息
     * 
     * @param id 设备ID
     * @param dto 设备更新DTO
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Boolean> updateEquipment(@PathVariable Long id, @Valid @RequestBody EquipmentUpdateDTO dto) {
        log.info("更新设备信息，设备ID：{}", id);
        dto.setId(id);
        Boolean result = equipmentService.updateEquipment(dto);
        return Result.success(result);
    }

    /**
     * 删除设备
     * 
     * @param id 设备ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Boolean> deleteEquipment(@PathVariable Long id) {
        log.info("删除设备，设备ID：{}", id);
        Boolean result = equipmentService.deleteEquipment(id);
        return Result.success(result);
    }

    /**
     * 根据ID查询设备详情
     * 
     * @param id 设备ID
     * @return 设备详情
     */
    @GetMapping("/{id}")
    public Result<EquipmentVO> getEquipmentById(@PathVariable Long id) {
        log.info("查询设备详情，设备ID：{}", id);
        EquipmentVO equipment = equipmentService.getEquipmentById(id);
        return Result.success(equipment);
    }

    /**
     * 分页查询设备列表
     * 
     * @param dto 查询条件DTO
     * @return 分页结果
     */
    @GetMapping
    public Result<PageResult<EquipmentVO>> getEquipmentPage(EquipmentQueryDTO dto) {
        log.info("分页查询设备列表，条件：{}", dto);
        PageResult<EquipmentVO> pageResult = equipmentService.getEquipmentPage(dto);
        return Result.success(pageResult);
    }

    /**
     * 更新设备状态
     * 
     * @param id 设备ID
     * @param status 状态（0空闲 1占用 2维护中 3已报废）
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Boolean> updateEquipmentStatus(@PathVariable Long id, @RequestParam String status) {
        log.info("更新设备状态，设备ID：{}，状态：{}", id, status);
        Boolean result = equipmentService.updateEquipmentStatus(id, status);
        return Result.success(result);
    }

    /**
     * 根据状态查询设备列表
     * 
     * @param status 状态
     * @return 设备列表
     */
    @GetMapping("/status/{status}")
    public Result<List<EquipmentVO>> getEquipmentByStatus(@PathVariable String status) {
        log.info("查询状态为{}的设备列表", status);
        List<EquipmentVO> equipmentList = equipmentService.getEquipmentByStatus(status);
        return Result.success(equipmentList);
    }

    /**
     * 根据院系ID查询设备列表
     * 
     * @param deptId 院系ID
     * @return 设备列表
     */
    @GetMapping("/dept/{deptId}")
    public Result<List<EquipmentVO>> getEquipmentByDeptId(@PathVariable Long deptId) {
        log.info("查询院系ID为{}的设备列表", deptId);
        List<EquipmentVO> equipmentList = equipmentService.getEquipmentByDeptId(deptId);
        return Result.success(equipmentList);
    }

    /**
     * 查询可跨院系预约的设备列表
     * 
     * @return 设备列表
     */
    @GetMapping("/cross-dept")
    public Result<List<EquipmentVO>> getCrossDeptEquipment() {
        log.info("查询可跨院系预约的设备列表");
        List<EquipmentVO> equipmentList = equipmentService.getCrossDeptEquipment();
        return Result.success(equipmentList);
    }

    /**
     * 分页查询可用设备列表（支持筛选）
     * 
     * @param deptId 院系 ID（可选）
     * @param minStock 最小库存（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    @GetMapping("/available/paged")
    public Result<PageResult<EquipmentVO>> listAvailableEquipmentPaged(
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer minStock,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        log.info("分页查询可用设备列表，deptId={}, categoryId={}, minStock={}, pageNum={}, pageSize={}", 
                deptId, categoryId, minStock, pageNum, pageSize);
        PageResult<EquipmentVO> pageResult = equipmentService.listAvailableEquipmentPaged(
                deptId, categoryId, minStock, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 上传设备图片（通过URL）
     * 
     * @param id 设备ID
     * @param imageUrl 图片路径
     * @return 操作结果
     */
    @PostMapping("/{id}/image-url")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<Boolean> uploadEquipmentImageByUrl(@PathVariable Long id, @RequestParam String imageUrl) {
        log.info("上传设备图片，设备ID：{}，图片路径：{}", id, imageUrl);
        Boolean result = equipmentService.uploadEquipmentImage(id, imageUrl);
        return Result.success(result);
    }

    /**
     * 上传设备图片（通过文件）
     *
     * @param id 设备ID
     * @param file 图片文件
     * @return 图片访问路径
     */
    @PostMapping("/{id}/image")
    @RequireRole({SystemConstants.ROLE_ADMIN, "manager"})
    public Result<String> uploadEquipmentImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        log.info("上传设备图片文件，设备ID：{}", id);
        try {
            String imageUrl = fileUploadUtil.uploadImage(file, "equipment");
            equipmentService.uploadEquipmentImage(id, imageUrl);
            log.info("设备图片上传成功，路径：{}", imageUrl);
            return Result.success(imageUrl);
        } catch (Exception e) {
            log.error("上传设备图片失败", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }

    /**
     * 统计各状态设备数量
     * 
     * @return 统计结果
     */
    @GetMapping("/statistics/status")
    public Result<Object> getEquipmentStatusStatistics() {
        log.info("统计各状态设备数量");
        Object statistics = equipmentService.getEquipmentStatusStatistics();
        return Result.success(statistics);
    }

    /**
     * 统计院系设备数量
     * 
     * @param deptId 院系ID
     * @return 数量
     */
    @GetMapping("/count/dept/{deptId}")
    public Result<Long> countEquipmentByDeptId(@PathVariable Long deptId) {
        log.info("统计院系ID为{}的设备数量", deptId);
        long count = equipmentService.countEquipmentByDeptId(deptId);
        return Result.success(count);
    }

    /**
     * 获取可用设备列表（状态为空闲）
     * 
     * @return 可用设备列表
     */
    @GetMapping("/available")
    public Result<List<EquipmentVO>> getAvailableEquipment() {
        log.info("查询可用设备列表");
        List<EquipmentVO> equipmentList = equipmentService.getEquipmentByStatus("0");
        return Result.success(equipmentList);
    }

}