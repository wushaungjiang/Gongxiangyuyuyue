package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.annotation.RequireRole;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.constant.SystemConstants;
import com.shiyanshiziyuan.dto.LabRoomCreateDTO;
import com.shiyanshiziyuan.dto.LabRoomQueryDTO;
import com.shiyanshiziyuan.dto.LabRoomUpdateDTO;
import com.shiyanshiziyuan.dto.LabRoomVO;
import com.shiyanshiziyuan.service.LabRoomService;
import com.shiyanshiziyuan.util.FileUploadUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 实验室场地管理Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/lab-rooms")
@RequiredArgsConstructor
public class LabRoomController {

    private final LabRoomService labRoomService;
    private final FileUploadUtil fileUploadUtil;

    /**
     * 创建场地
     * 
     * @param createDTO 场地创建DTO
     * @return 场地信息
     */
    @PostMapping
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<LabRoomVO> createLabRoom(@Valid @RequestBody LabRoomCreateDTO createDTO) {
        log.info("创建场地请求，场地名称：{}", createDTO.getRoomName());
        LabRoomVO labRoomVO = labRoomService.createLabRoom(createDTO);
        return Result.success(labRoomVO);
    }

    /**
     * 更新场地信息
     * 
     * @param id 场地ID
     * @param updateDTO 场地更新DTO
     * @return 场地信息
     */
    @PutMapping("/{id}")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<LabRoomVO> updateLabRoom(@PathVariable Long id, @Valid @RequestBody LabRoomUpdateDTO updateDTO) {
        log.info("更新场地请求，场地ID：{}", id);
        updateDTO.setId(id);
        LabRoomVO labRoomVO = labRoomService.updateLabRoom(updateDTO);
        return Result.success(labRoomVO);
    }

    /**
     * 删除场地
     * 
     * @param id 场地ID
     * @return 成功响应
     */
    @DeleteMapping("/{id}")
    @RequireRole(SystemConstants.ROLE_ADMIN)
    public Result<Void> deleteLabRoom(@PathVariable Long id) {
        log.info("删除场地请求，场地ID：{}", id);
        labRoomService.deleteLabRoom(id);
        return Result.success();
    }

    /**
     * 根据ID查询场地详情
     * 
     * @param id 场地ID
     * @return 场地信息
     */
    @GetMapping("/{id}")
    public Result<LabRoomVO> getLabRoomById(@PathVariable Long id) {
        log.info("查询场地详情请求，场地ID：{}", id);
        LabRoomVO labRoomVO = labRoomService.getLabRoomById(id);
        return Result.success(labRoomVO);
    }

    /**
     * 分页查询场地列表
     * 
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping
    public Result<PageResult<LabRoomVO>> listLabRooms(LabRoomQueryDTO queryDTO) {
        log.info("分页查询场地列表请求，查询条件：{}", queryDTO);
        PageResult<LabRoomVO> pageResult = labRoomService.listLabRooms(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 根据状态查询场地列表
     * 
     * @param status 状态（0空闲 1占用 2维护中）
     * @return 场地列表
     */
    @GetMapping("/status/{status}")
    public Result<List<LabRoomVO>> listLabRoomsByStatus(@PathVariable String status) {
        log.info("根据状态查询场地列表请求，状态：{}", status);
        List<LabRoomVO> labRooms = labRoomService.listLabRoomsByStatus(status);
        return Result.success(labRooms);
    }

    /**
     * 根据院系ID查询场地列表
     * 
     * @param deptId 院系ID
     * @return 场地列表
     */
    @GetMapping("/dept/{deptId}")
    public Result<List<LabRoomVO>> listLabRoomsByDeptId(@PathVariable Long deptId) {
        log.info("根据院系ID查询场地列表请求，院系ID：{}", deptId);
        List<LabRoomVO> labRooms = labRoomService.listLabRoomsByDeptId(deptId);
        return Result.success(labRooms);
    }

    /**
     * 更新场地状态
     * 
     * @param id 场地ID
     * @param status 状态（0空闲 1占用 2维护中）
     * @return 成功响应
     */
    @PutMapping("/{id}/status")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        log.info("更新场地状态请求，场地ID：{}，状态：{}", id, status);
        labRoomService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 上传场地图片（通过URL）
     * 
     * @param id 场地ID
     * @param imageUrl 图片路径
     * @return 成功响应
     */
    @PostMapping("/{id}/image-url")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<Void> uploadImageByUrl(@PathVariable Long id, @RequestParam String imageUrl) {
        log.info("上传场地图片请求，场地ID：{}，图片路径：{}", id, imageUrl);
        labRoomService.uploadImage(id, imageUrl);
        return Result.success();
    }

    /**
     * 上传场地图片（通过文件）
     *
     * @param id 场地ID
     * @param file 图片文件
     * @return 图片访问路径
     */
    @PostMapping("/{id}/image")
    @RequireRole({SystemConstants.ROLE_ADMIN, SystemConstants.ROLE_TEACHER})
    public Result<String> uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        log.info("上传场地图片文件，场地ID：{}", id);
        try {
            String imageUrl = fileUploadUtil.uploadImage(file, "lab-rooms");
            labRoomService.uploadImage(id, imageUrl);
            log.info("场地图片上传成功，路径：{}", imageUrl);
            return Result.success(imageUrl);
        } catch (Exception e) {
            log.error("上传场地图片失败", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
    }

    /**
     * 查询可跨院系的场地列表
     * 
     * @return 场地列表
     */
    @GetMapping("/cross-dept")
    public Result<List<LabRoomVO>> listCrossDeptLabRooms() {
        log.info("查询可跨院系的场地列表请求");
        List<LabRoomVO> labRooms = labRoomService.listCrossDeptLabRooms();
        return Result.success(labRooms);
    }

    /**
     * 查询空闲状态的场地列表（支持分页和筛选）
     * 
     * @param deptId 院系 ID（可选）
     * @param minCapacity 最小容纳人数（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    @GetMapping("/available/page")
    public Result<PageResult<LabRoomVO>> listAvailableLabRooms(
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        log.info("查询空闲状态的场地列表请求，deptId: {}, categoryId: {}, minCapacity: {}, pageNum: {}, pageSize: {}", 
                deptId, categoryId, minCapacity, pageNum, pageSize);
        PageResult<LabRoomVO> pageResult = labRoomService.listAvailableLabRoomsPaged(deptId, categoryId, minCapacity, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询空闲状态的场地列表（兼容旧接口）
     * 
     * @param deptId 院系 ID（可选）
     * @param minCapacity 最小容纳人数（可选）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    @GetMapping("/available")
    public Result<PageResult<LabRoomVO>> listAvailableLabRoomsLegacy(
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        log.info("查询空闲状态的场地列表请求（旧接口），deptId: {}, categoryId: {}, minCapacity: {}, pageNum: {}, pageSize: {}", 
                deptId, categoryId, minCapacity, pageNum, pageSize);
        PageResult<LabRoomVO> pageResult = labRoomService.listAvailableLabRoomsPaged(deptId, categoryId, minCapacity, pageNum, pageSize);
        return Result.success(pageResult);
    }

}