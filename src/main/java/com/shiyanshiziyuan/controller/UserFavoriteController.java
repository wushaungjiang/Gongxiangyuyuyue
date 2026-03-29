package com.shiyanshiziyuan.controller;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.common.Result;
import com.shiyanshiziyuan.dto.UserFavoriteVO;
import com.shiyanshiziyuan.service.UserFavoriteService;
import com.shiyanshiziyuan.common.util.UserContextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户资源收藏 Controller
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class UserFavoriteController {

    private final UserFavoriteService userFavoriteService;

    /**
     * 添加收藏
     */
    @PostMapping
    public Result<Void> addFavorite(@RequestParam String resourceType, @RequestParam Long resourceId) {
        log.info("添加收藏请求，resourceType: {}, resourceId: {}", resourceType, resourceId);
        Long userId = UserContextUtil.getCurrentUserId();
        userFavoriteService.addFavorite(userId, resourceType, resourceId);
        return Result.success();
    }

    /**
     * 取消收藏
     */
    @DeleteMapping
    public Result<Void> removeFavorite(@RequestParam String resourceType, @RequestParam Long resourceId) {
        log.info("取消收藏请求，resourceType: {}, resourceId: {}", resourceType, resourceId);
        Long userId = UserContextUtil.getCurrentUserId();
        userFavoriteService.removeFavorite(userId, resourceType, resourceId);
        return Result.success();
    }

    /**
     * 查询收藏列表
     */
    @GetMapping("/list")
    public Result<PageResult<UserFavoriteVO>> listFavorites(
            @RequestParam(required = false) String resourceType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("查询收藏列表请求，resourceType: {}", resourceType);
        Long userId = UserContextUtil.getCurrentUserId();
        PageResult<UserFavoriteVO> result = userFavoriteService.listFavorites(userId, resourceType, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam String resourceType, @RequestParam Long resourceId) {
        Long userId = UserContextUtil.getCurrentUserId();
        boolean isFavorite = userFavoriteService.isFavorite(userId, resourceType, resourceId);
        return Result.success(isFavorite);
    }

}
