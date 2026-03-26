package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.response.WalletRecordResponseDTO;
import org.example.springboot.entity.WalletRecord;
import org.example.springboot.mapper.WalletRecordMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水服务类
 */
@Slf4j
@Service
public class WalletRecordService {

    @Resource
    private WalletRecordMapper walletRecordMapper;

    /**
     * 分页查询用户流水记录
     *
     * @param userId  用户ID
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    public Page<WalletRecordResponseDTO> getRecordPage(Long userId, Long current, Long size) {
        Page<WalletRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<WalletRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WalletRecord::getUserId, userId)
               .orderByDesc(WalletRecord::getCreateTime);
        
        Page<WalletRecord> recordPage = walletRecordMapper.selectPage(page, wrapper);
        
        Page<WalletRecordResponseDTO> resultPage = new Page<>(current, size, recordPage.getTotal());
        resultPage.setRecords(recordPage.getRecords().stream()
                .map(this::convertToDTO)
                .toList());
        
        return resultPage;
    }

    /**
     * 创建流水记录
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @param type    类型：1收入 2支出
     * @param amount  金额
     * @param remark  备注
     */
    public void createRecord(Long userId, Long orderId, Integer type, BigDecimal amount, String remark) {
        WalletRecord record = WalletRecord.builder()
                .userId(userId)
                .orderId(orderId)
                .type(type)
                .amount(amount)
                .remark(remark)
                .createTime(LocalDateTime.now())
                .build();
        walletRecordMapper.insert(record);
        log.info("创建流水记录：用户={}, 类型={}, 金额={}", userId, type, amount);
    }

    /**
     * 创建流水记录（无订单关联）
     *
     * @param userId 用户ID
     * @param type   类型：1收入 2支出
     * @param amount 金额
     * @param remark 备注
     */
    public void addRecord(Long userId, Integer type, BigDecimal amount, String remark) {
        createRecord(userId, null, type, amount, remark);
    }

    /**
     * 实体转DTO
     */
    private WalletRecordResponseDTO convertToDTO(WalletRecord record) {
        return WalletRecordResponseDTO.builder()
                .id(record.getId())
                .userId(record.getUserId())
                .orderId(record.getOrderId())
                .type(record.getType())
                .amount(record.getAmount())
                .remark(record.getRemark())
                .createTime(record.getCreateTime())
                .build();
    }
}
