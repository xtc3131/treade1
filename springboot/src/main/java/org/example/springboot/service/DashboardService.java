package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.response.DashboardStatsDTO;
import org.example.springboot.dto.response.DashboardStatsDTO.TrendDataDTO;
import org.example.springboot.dto.response.DashboardStatsDTO.CategoryStatsDTO;
import org.example.springboot.dto.response.DashboardStatsDTO.StatusStatsDTO;
import org.example.springboot.entity.*;
import org.example.springboot.mapper.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 控制台统计服务
 */
@Slf4j
@Service
public class DashboardService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserAuthMapper userAuthMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private FeedbackMapper feedbackMapper;

    @Resource
    private CategoryMapper categoryMapper;

    /**
     * 获取控制台统计数据
     */
    public DashboardStatsDTO getStats() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        return DashboardStatsDTO.builder()
                .totalUsers(countTotalUsers())
                .todayNewUsers(countTodayNewUsers(todayStart, todayEnd))
                .pendingAuth(countPendingAuth())
                .authenticatedUsers(countAuthenticatedUsers())
                .totalGoods(countTotalGoods())
                .pendingGoods(countPendingGoods())
                .onSaleGoods(countOnSaleGoods())
                .totalOrders(countTotalOrders())
                .todayOrders(countTodayOrders(todayStart, todayEnd))
                .completedOrders(countCompletedOrders())
                .totalAmount(calculateTotalAmount())
                .pendingFeedback(countPendingFeedback())
                .orderTrend(getOrderTrend())
                .userTrend(getUserTrend())
                .categoryStats(getCategoryStats())
                .orderStatusStats(getOrderStatusStats())
                .build();
    }

    // ==================== 用户统计 ====================

    private Long countTotalUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, "USER");
        return userMapper.selectCount(wrapper);
    }

    private Long countTodayNewUsers(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, "USER");
        wrapper.between(User::getCreateTime, start, end);
        return userMapper.selectCount(wrapper);
    }

    private Long countPendingAuth() {
        LambdaQueryWrapper<UserAuth> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAuth::getAuthStatus, 1); // 待审核
        return userAuthMapper.selectCount(wrapper);
    }

    private Long countAuthenticatedUsers() {
        LambdaQueryWrapper<UserAuth> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAuth::getAuthStatus, 2); // 已认证
        return userAuthMapper.selectCount(wrapper);
    }

    // ==================== 物品统计 ====================

    private Long countTotalGoods() {
        return goodsMapper.selectCount(null);
    }

    private Long countPendingGoods() {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getAuditStatus, 0); // 待审核
        return goodsMapper.selectCount(wrapper);
    }

    private Long countOnSaleGoods() {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 0); // 在售
        wrapper.eq(Goods::getAuditStatus, 1); // 已通过审核
        return goodsMapper.selectCount(wrapper);
    }

    // ==================== 订单统计 ====================

    private Long countTotalOrders() {
        return orderMapper.selectCount(null);
    }

    private Long countTodayOrders(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Order::getCreateTime, start, end);
        return orderMapper.selectCount(wrapper);
    }

    private Long countCompletedOrders() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 2); // 已完成
        return orderMapper.selectCount(wrapper);
    }

    private BigDecimal calculateTotalAmount() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 2); // 只统计已完成订单
        List<Order> orders = orderMapper.selectList(wrapper);
        return orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ==================== 反馈统计 ====================

    private Long countPendingFeedback() {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getStatus, 0); // 待处理
        return feedbackMapper.selectCount(wrapper);
    }

    // ==================== 趋势数据 ====================

    private List<TrendDataDTO> getOrderTrend() {
        List<TrendDataDTO> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.between(Order::getCreateTime, start, end);
            Long count = orderMapper.selectCount(wrapper);

            trend.add(TrendDataDTO.builder()
                    .date(date.format(formatter))
                    .count(count)
                    .build());
        }

        return trend;
    }

    private List<TrendDataDTO> getUserTrend() {
        List<TrendDataDTO> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getUserType, "USER");
            wrapper.between(User::getCreateTime, start, end);
            Long count = userMapper.selectCount(wrapper);

            trend.add(TrendDataDTO.builder()
                    .date(date.format(formatter))
                    .count(count)
                    .build());
        }

        return trend;
    }

    // ==================== 分类统计 ====================

    private List<CategoryStatsDTO> getCategoryStats() {
        // 获取所有分类
        List<Category> categories = categoryMapper.selectList(null);
        
        return categories.stream().map(category -> {
            LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Goods::getCategoryId, category.getId());
            Long count = goodsMapper.selectCount(wrapper);
            
            return CategoryStatsDTO.builder()
                    .name(category.getName())
                    .count(count)
                    .build();
        }).filter(stat -> stat.getCount() > 0)
          .collect(Collectors.toList());
    }

    // ==================== 订单状态分布 ====================

    private List<StatusStatsDTO> getOrderStatusStats() {
        List<StatusStatsDTO> stats = new ArrayList<>();
        
        // 状态映射
        Map<Integer, String> statusMap = Map.of(
                0, "待支付",
                1, "待收货",
                2, "已完成",
                3, "已取消"
        );

        for (Map.Entry<Integer, String> entry : statusMap.entrySet()) {
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getStatus, entry.getKey());
            Long count = orderMapper.selectCount(wrapper);
            
            stats.add(StatusStatsDTO.builder()
                    .name(entry.getValue())
                    .count(count)
                    .build());
        }

        return stats;
    }
}
