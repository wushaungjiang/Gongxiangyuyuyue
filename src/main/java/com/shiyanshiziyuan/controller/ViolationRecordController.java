package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.ViolationRecordDTO;
import com.shiyanshiziyuan.service.ViolationRecordService;
import com.shiyanshiziyuan.annotation.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 违规记录Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/api/violation")
@Tag(name = "违规记录管理", description = "违规记录管理相关接口")
@CrossOrigin(origins = "*")
public class ViolationRecordController {

    @Autowired
    private ViolationRecordService violationRecordService;

    /**
     * 创建违规记录（教师/管理员）
     */
    @PostMapping
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<ViolationRecordDTO> createViolation(@RequestBody ViolationRecordDTO dto) {
        ViolationRecordDTO result = violationRecordService.createViolation(dto);
        return Result.success(result);
    }

    /**
     * 更新违规记录
     */
    @PutMapping("/{id}")
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<ViolationRecordDTO> updateViolation(
            @PathVariable Long id,
            @RequestBody ViolationRecordDTO dto) {
        ViolationRecordDTO result = violationRecordService.updateViolation(id, dto);
        return Result.success(result);
    }

    /**
     * 删除违规记录（管理员）
     */
    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteViolation(@PathVariable Long id) {
        violationRecordService.deleteViolation(id);
        return Result.success(null);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<ViolationRecordDTO> getById(@PathVariable Long id) {
        ViolationRecordDTO result = violationRecordService.getById(id);
        return Result.success(result);
    }

    /**
     * 查询用户违规记录
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<ViolationRecordDTO>> getUserViolations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        PageResult<ViolationRecordDTO> result = violationRecordService.getUserViolations(userId, pageable);
        return Result.success(result);
    }

    /**
     * 多条件搜索（管理员）
     */
    @GetMapping("/search")
    @Operation(summary = "搜索违规记录")
    public Result<PageResult<ViolationRecordDTO>> search(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String violationType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        System.out.println("========== 违规记录搜索请求 ==========");
        System.out.println("userId: " + userId);
        System.out.println("userName: " + userName);
        System.out.println("userType: " + userType);
        System.out.println("violationType: " + violationType);
        System.out.println("status: " + status);
        System.out.println("page: " + page + ", size: " + size);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        PageResult<ViolationRecordDTO> result = violationRecordService.search(
                userId, userName, userType, violationType, status, startTime, endTime, pageable);
        
        System.out.println("返回数据总数: " + result.getTotal());
        System.out.println("返回数据列表大小: " + result.getList().size());
        
        return Result.success(result);
    }

    /**
     * 确认违规
     */
    @PostMapping("/{id}/confirm")
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<ViolationRecordDTO> confirmViolation(@PathVariable Long id) {
        ViolationRecordDTO result = violationRecordService.confirmViolation(id);
        return Result.success(result);
    }

    /**
     * 提交申诉（学生）
     */
    @PostMapping("/{id}/appeal")
    public Result<ViolationRecordDTO> submitAppeal(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String appealContent = body.get("appealContent");
        ViolationRecordDTO result = violationRecordService.submitAppeal(id, appealContent);
        return Result.success(result);
    }

    /**
     * 处理申诉（教师/管理员）
     */
    @PostMapping("/{id}/handle-appeal")
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<ViolationRecordDTO> handleAppeal(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        String appealResult = (String) body.get("appealResult");
        boolean accept = Boolean.TRUE.equals(body.get("accept"));
        ViolationRecordDTO result = violationRecordService.handleAppeal(id, appealResult, accept);
        return Result.success(result);
    }

    /**
     * 统计用户违规次数
     */
    @GetMapping("/count/{userId}")
    public Result<Long> countUserViolations(@PathVariable Long userId) {
        Long count = violationRecordService.countUserViolations(userId);
        return Result.success(count);
    }

    /**
     * 统计用户总扣分
     */
    @GetMapping("/penalty-score/{userId}")
    public Result<Integer> sumUserPenaltyScore(@PathVariable Long userId) {
        Integer score = violationRecordService.sumUserPenaltyScore(userId);
        return Result.success(score);
    }

    /**
     * 违规类型统计
     */
    @GetMapping("/statistics/type")
    @RequireRole({"TEACHER", "ADMIN"})
    public Result<List<Object[]>> getViolationTypeStatistics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end) {
        List<Object[]> result = violationRecordService.getViolationTypeStatistics(start, end);
        return Result.success(result);
    }
}