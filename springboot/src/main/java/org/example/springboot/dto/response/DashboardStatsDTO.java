package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 控制台统计数据DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "控制台统计数据")
public class DashboardStatsDTO {

    @Schema(description = "总用户数")
    private Long totalUsers;

    @Schema(description = "今日新增用户")
    private Long todayNewUsers;

    @Schema(description = "待审核认证数")
    private Long pendingAuth;

    @Schema(description = "已认证用户数")
    private Long authenticatedUsers;

    @Schema(description = "总物品数")
    private Long totalGoods;

    @Schema(description = "待审核物品数")
    private Long pendingGoods;

    @Schema(description = "在售物品数")
    private Long onSaleGoods;

    @Schema(description = "总订单数")
    private Long totalOrders;

    @Schema(description = "今日订单数")
    private Long todayOrders;

    @Schema(description = "已完成订单数")
    private Long completedOrders;

    @Schema(description = "总交易额")
    private BigDecimal totalAmount;

    @Schema(description = "待处理反馈数")
    private Long pendingFeedback;

    @Schema(description = "近7天订单趋势")
    private List<TrendDataDTO> orderTrend;

    @Schema(description = "近7天用户注册趋势")
    private List<TrendDataDTO> userTrend;

    @Schema(description = "物品分类统计")
    private List<CategoryStatsDTO> categoryStats;

    @Schema(description = "订单状态分布")
    private List<StatusStatsDTO> orderStatusStats;

    /**
     * 趋势数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendDataDTO {
        @Schema(description = "日期")
        private String date;
        @Schema(description = "数量")
        private Long count;
    }

    /**
     * 分类统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryStatsDTO {
        @Schema(description = "分类名称")
        private String name;
        @Schema(description = "物品数量")
        private Long count;
    }

    /**
     * 状态统计
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusStatsDTO {
        @Schema(description = "状态名称")
        private String name;
        @Schema(description = "数量")
        private Long count;
    }
}
