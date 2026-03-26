package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.AuthReviewDTO;
import org.example.springboot.dto.command.UserAuthSubmitDTO;
import org.example.springboot.dto.response.UserAuthResponseDTO;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.enums.UserType;
import org.example.springboot.service.UserAuthService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 用户认证控制器
 */
@Tag(name = "校园认证管理")
@RestController
@Slf4j
@RequestMapping("/auth")
public class UserAuthController {

    @Resource
    private UserAuthService userAuthService;

    /**
     * 提交校园认证申请
     */
    @Operation(summary = "提交校园认证申请")
    @PostMapping("/submit")
    public Result<UserAuthResponseDTO> submitAuth(@Valid @RequestBody UserAuthSubmitDTO submitDTO) {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }

            log.info("用户提交认证申请: userId={}", currentUser.getId());
            UserAuthResponseDTO response = userAuthService.submitAuth(currentUser.getId(), submitDTO);
            return Result.success(response);
        } catch (Exception e) {
            log.error("提交认证申请失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户认证状态
     */
    @Operation(summary = "获取当前用户认证状态")
    @GetMapping("/status")
    public Result<UserAuthResponseDTO> getAuthStatus() {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }

            log.info("获取用户认证状态: userId={}", currentUser.getId());
            UserAuthResponseDTO response = userAuthService.getAuthStatus(currentUser.getId());
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取认证状态失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取待审核认证列表（管理员）
     */
    @Operation(summary = "获取待审核认证列表")
    @GetMapping("/pending")
    public Result<Page<UserAuthResponseDTO>> getPendingAuthList(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null || !UserType.ADMIN.getCode().equals(currentUser.getUserType())) {
                return Result.error("权限不足");
            }

            log.info("管理员获取待审核认证列表: page={}, size={}", current, size);
            Page<UserAuthResponseDTO> response = userAuthService.getPendingAuthList(current, size);
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取待审核列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审核认证申请（管理员）
     */
    @Operation(summary = "审核认证申请")
    @PutMapping("/review/{id}")
    public Result<UserAuthResponseDTO> reviewAuth(
            @Parameter(description = "认证ID") @PathVariable Long id,
            @Valid @RequestBody AuthReviewDTO reviewDTO) {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null || !UserType.ADMIN.getCode().equals(currentUser.getUserType())) {
                return Result.error("权限不足");
            }

            log.info("管理员审核认证申请: authId={}, approved={}", id, reviewDTO.getApproved());
            UserAuthResponseDTO response = userAuthService.reviewAuth(id, reviewDTO);
            return Result.success(response);
        } catch (Exception e) {
            log.error("审核认证申请失败: authId={}", id, e);
            return Result.error(e.getMessage());
        }
    }
}
