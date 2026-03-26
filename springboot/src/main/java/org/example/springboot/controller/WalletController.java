package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.response.WalletRecordResponseDTO;
import org.example.springboot.dto.response.WalletResponseDTO;
import org.example.springboot.service.WalletRecordService;
import org.example.springboot.service.WalletService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 钱包控制器
 */
@Slf4j
@RestController
@RequestMapping("/wallet")
@Tag(name = "钱包管理")
public class WalletController {

    @Resource
    private WalletService walletService;

    @Resource
    private WalletRecordService walletRecordService;

    /**
     * 获取当前用户钱包余额
     */
    @Operation(summary = "获取钱包余额")
    @GetMapping("/balance")
    public Result<WalletResponseDTO> getBalance() {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("用户 {} 查询钱包余额", userId);
        WalletResponseDTO wallet = walletService.getWalletBalance(userId);
        return Result.success(wallet);
    }

    /**
     * 分页查询当前用户流水记录
     */
    @Operation(summary = "分页查询流水记录")
    @GetMapping("/record/page")
    public Result<Page<WalletRecordResponseDTO>> getRecordPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("用户 {} 查询流水记录，页码={}, 大小={}", userId, current, size);
        Page<WalletRecordResponseDTO> page = walletRecordService.getRecordPage(userId, current, size);
        return Result.success(page);
    }

    /**
     * 模拟充值（仅用于测试/演示）
     */
    @Operation(summary = "模拟充值")
    @PostMapping("/recharge")
    public Result<WalletResponseDTO> recharge(@RequestBody Map<String, Object> params) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        Object amountObj = params.get("amount");
        if (amountObj == null) {
            return Result.error("充值金额不能为空");
        }
        
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountObj.toString());
        } catch (NumberFormatException e) {
            return Result.error("充值金额格式错误");
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("充值金额必须大于0");
        }
        
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            return Result.error("单次充值金额不能超过10000元");
        }
        
        log.info("用户 {} 模拟充值 {} 元", userId, amount);
        walletService.recharge(userId, amount);
        WalletResponseDTO wallet = walletService.getWalletBalance(userId);
        return Result.success(wallet);
    }
}
