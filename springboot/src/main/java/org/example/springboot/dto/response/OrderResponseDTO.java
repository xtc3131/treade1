package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单响应DTO")
public class OrderResponseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "买家ID")
    private Long buyerId;

    @Schema(description = "买家用户名")
    private String buyerName;

    @Schema(description = "卖家ID")
    private Long sellerId;

    @Schema(description = "卖家用户名")
    private String sellerName;

    @Schema(description = "物品ID")
    private String goodsId;

    @Schema(description = "物品标题")
    private String goodsTitle;

    @Schema(description = "物品图片")
    private String goodsImage;

    @Schema(description = "物品价格")
    private BigDecimal goodsPrice;

    @Schema(description = "配送方式：1自提 2配送")
    private Integer deliveryType;

    @Schema(description = "配送方式名称")
    private String deliveryTypeName;

    @Schema(description = "跑腿费")
    private BigDecimal deliveryFee;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "支付方式：1微信 2支付宝")
    private Integer payType;

    @Schema(description = "支付方式名称")
    private String payTypeName;

    @Schema(description = "收货/自提地址")
    private String address;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "约定时间")
    private String deliveryTime;

    @Schema(description = "状态：0待支付 1待收货 2已完成 3已取消 4售后中")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "收货时间")
    private LocalDateTime receiveTime;

    @Schema(description = "取消原因")
    private String cancelReason;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "是否已评价")
    private Boolean hasReview;
}
