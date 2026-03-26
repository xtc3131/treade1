package org.example.springboot.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.Goods;
import org.example.springboot.entity.Order;
import org.example.springboot.enums.GoodsStatus;
import org.example.springboot.mapper.GoodsMapper;
import org.example.springboot.mapper.OrderMapper;
import org.example.springboot.service.SysConfigService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单超时自动取消定时任务
 */
@Slf4j
@Component
public class OrderTimeoutScheduler {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private SysConfigService sysConfigService;

    // 订单状态常量
    private static final int STATUS_PENDING_PAY = 0;    // 待支付
    private static final int STATUS_CANCELLED = 3;       // 已取消

    // 配置键
    private static final String CONFIG_ORDER_TIMEOUT = "order_timeout";

    // 默认超时时间（分钟）
    private static final int DEFAULT_TIMEOUT_MINUTES = 30;

    /**
     * 自动取消超时未支付订单
     * 每5分钟执行一次
     */
    @Scheduled(cron = "0 */5 * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void cancelTimeoutOrders() {
        try {
            log.info("开始执行订单超时自动取消任务");

            // 获取超时时间配置
            int timeoutMinutes = getOrderTimeoutMinutes();

            // 计算超时时间点
            LocalDateTime timeoutPoint = LocalDateTime.now().minusMinutes(timeoutMinutes);

            // 查询超时未支付的订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getStatus, STATUS_PENDING_PAY);
            wrapper.lt(Order::getCreateTime, timeoutPoint);

            List<Order> timeoutOrders = orderMapper.selectList(wrapper);

            if (timeoutOrders.isEmpty()) {
                log.info("没有超时未支付的订单");
                return;
            }

            int cancelCount = 0;
            for (Order order : timeoutOrders) {
                try {
                    // 取消订单
                    order.setStatus(STATUS_CANCELLED);
                    order.setCancelReason("订单超时未支付，系统自动取消");
                    order.setUpdateTime(LocalDateTime.now());
                    orderMapper.updateById(order);

                    // 恢复物品状态为在售
                    Goods goods = goodsMapper.selectById(order.getGoodsId());
                    if (goods != null && GoodsStatus.SOLD_OUT.getCode().equals(goods.getStatus())) {
                        goods.setStatus(GoodsStatus.ON_SALE.getCode());
                        goodsMapper.updateById(goods);
                    }

                    cancelCount++;
                    log.info("订单超时自动取消: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
                } catch (Exception e) {
                    log.error("取消订单失败: orderId={}, error={}", order.getId(), e.getMessage());
                }
            }

            log.info("订单超时自动取消任务完成，取消数量: {}", cancelCount);

        } catch (Exception e) {
            log.error("订单超时自动取消任务执行失败", e);
        }
    }

    /**
     * 获取订单超时时间（分钟）
     */
    private int getOrderTimeoutMinutes() {
        try {
            String timeoutStr = sysConfigService.getConfigValue(CONFIG_ORDER_TIMEOUT);
            return Integer.parseInt(timeoutStr);
        } catch (Exception e) {
            log.warn("获取订单超时配置失败，使用默认值 {} 分钟", DEFAULT_TIMEOUT_MINUTES);
            return DEFAULT_TIMEOUT_MINUTES;
        }
    }
}
