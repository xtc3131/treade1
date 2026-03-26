package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.response.WalletResponseDTO;
import org.example.springboot.entity.Wallet;
import org.example.springboot.mapper.WalletMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包服务类
 */
@Slf4j
@Service
public class WalletService {

    @Resource
    private WalletMapper walletMapper;

    @Resource
    private WalletRecordService walletRecordService;

    @Resource
    private SysConfigService sysConfigService;

    // 配置键
    private static final String CONFIG_PAY_LIMIT = "pay_limit";

    /**
     * 获取或创建用户钱包
     * 如果用户钱包不存在，则自动创建一个初始余额为0的钱包
     *
     * @param userId 用户ID
     * @return 钱包实体
     */
    @Transactional(rollbackFor = Exception.class)
    public Wallet getOrCreateWallet(Long userId) {
        LambdaQueryWrapper<Wallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wallet::getUserId, userId);
        Wallet wallet = walletMapper.selectOne(wrapper);
        
        if (wallet == null) {
            wallet = Wallet.builder()
                    .userId(userId)
                    .balance(BigDecimal.ZERO)
                    .updateTime(LocalDateTime.now())
                    .build();
            walletMapper.insert(wallet);
            log.info("为用户 {} 创建钱包成功", userId);
        }
        
        return wallet;
    }

    /**
     * 获取用户钱包余额
     *
     * @param userId 用户ID
     * @return 钱包响应DTO
     */
    public WalletResponseDTO getWalletBalance(Long userId) {
        Wallet wallet = getOrCreateWallet(userId);
        return WalletResponseDTO.builder()
                .id(wallet.getId())
                .userId(wallet.getUserId())
                .balance(wallet.getBalance())
                .build();
    }

    /**
     * 增加余额
     *
     * @param userId 用户ID
     * @param amount 金额
     */
    @Transactional(rollbackFor = Exception.class)
    public void addBalance(Long userId, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setUpdateTime(LocalDateTime.now());
        walletMapper.updateById(wallet);
        log.info("用户 {} 余额增加 {}", userId, amount);
    }

    /**
     * 扣减余额
     *
     * @param userId 用户ID
     * @param amount 金额
     * @return 是否扣减成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deductBalance(Long userId, BigDecimal amount) {
        // 校验支付金额是否超过上限
        checkPayLimit(amount);
        
        Wallet wallet = getOrCreateWallet(userId);
        if (wallet.getBalance().compareTo(amount) < 0) {
            log.warn("用户 {} 余额不足，当前余额 {}，需扣减 {}", userId, wallet.getBalance(), amount);
            return false;
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setUpdateTime(LocalDateTime.now());
        walletMapper.updateById(wallet);
        log.info("用户 {} 余额扣减 {}", userId, amount);
        return true;
    }

    /**
     * 校验支付金额是否超过上限
     *
     * @param amount 支付金额
     */
    private void checkPayLimit(BigDecimal amount) {
        try {
            String payLimitStr = sysConfigService.getConfigValue(CONFIG_PAY_LIMIT);
            BigDecimal payLimit = new BigDecimal(payLimitStr);
            
            if (amount.compareTo(payLimit) > 0) {
                throw new org.example.springboot.exception.BusinessException(
                    "单笔支付金额不能超过 " + payLimit + " 元");
            }
        } catch (org.example.springboot.exception.BusinessException e) {
            // 配置项不存在时不做限制
            if (e.getMessage().contains("配置项不存在")) {
                log.warn("配置项 {} 不存在，跳过支付金额上限检查", CONFIG_PAY_LIMIT);
                return;
            }
            throw e;
        }
    }

    /**
     * 模拟充值
     *
     * @param userId 用户ID
     * @param amount 充值金额
     */
    @Transactional(rollbackFor = Exception.class)
    public void recharge(Long userId, BigDecimal amount) {
        // 增加余额
        addBalance(userId, amount);
        
        // 记录充值流水
        walletRecordService.addRecord(userId, 1, amount, "模拟充值");
        
        log.info("用户 {} 模拟充值 {} 元成功", userId, amount);
    }
}
