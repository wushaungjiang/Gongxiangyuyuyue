package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.UsageRecordCreateDTO;
import com.shiyanshiziyuan.dto.UsageRecordQueryDTO;
import com.shiyanshiziyuan.dto.UsageRecordVO;
import com.shiyanshiziyuan.service.UsageRecordService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

/**
 * 使用登记控制器
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/usage-records")
@RequiredArgsConstructor
public class UsageRecordController {

    private final UsageRecordService usageRecordService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    /**
     * 创建使用记录
     * 
     * @param dto 使用记录创建DTO
     * @param request HTTP请求对象
     * @return 使用记录ID
     */
    @PostMapping
    public Result<Long> createUsageRecord(@Valid @RequestBody UsageRecordCreateDTO dto, HttpServletRequest request) {
        log.info("创建使用记录，资源类型: {}, 资源ID: {}", dto.getResourceType(), dto.getResourceId());
        
        // 从请求中获取用户信息
        Long userId = getUserIdFromRequest(request);
        String userName = getUserNameFromRequest(request);
        
        Long id = usageRecordService.createUsageRecord(dto, userId, userName);
        return Result.success(id);
    }

    /**
     * 分页查询使用记录
     * 
     * @param query 查询条件
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 使用记录分页列表
     */
    @GetMapping
    public Result<PageResult<UsageRecordVO>> listUsageRecords(
            UsageRecordQueryDTO query,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("分页查询使用记录，条件: {}", query);
        
        PageResult<UsageRecordVO> result = usageRecordService.listUsageRecords(query, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 根据ID查询使用记录详情
     * 
     * @param id 使用记录ID
     * @return 使用记录详情
     */
    @GetMapping("/{id}")
    public Result<UsageRecordVO> getUsageRecordById(@PathVariable Long id) {
        log.info("查询使用记录详情，ID: {}", id);
        
        UsageRecordVO vo = usageRecordService.getUsageRecordById(id);
        return Result.success(vo);
    }

    /**
     * 查询当前用户的使用记录列表
     * 
     * @param request HTTP请求对象
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 使用记录分页列表
     */
    @GetMapping("/my")
    public Result<PageResult<UsageRecordVO>> listMyUsageRecords(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("查询当前用户的使用记录列表");
        
        Long userId = getUserIdFromRequest(request);
        PageResult<UsageRecordVO> result = usageRecordService.listUserUsageRecords(userId, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 从请求中获取用户ID
     * 
     * @param request HTTP请求对象
     * @return 用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Claims claims = Jwts.parser()
                    .verifyWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.get("userId", Long.class);
        }
        return null;
    }

    /**
     * 从请求中获取用户名
     * 
     * @param request HTTP请求对象
     * @return 用户名
     */
    private String getUserNameFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Claims claims = Jwts.parser()
                    .verifyWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.get("userName", String.class);
        }
        return null;
    }

}