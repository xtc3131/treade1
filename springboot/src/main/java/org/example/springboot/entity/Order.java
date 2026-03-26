package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("`order`")
@Schema(description = "订单实体类")
public class Order {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单编号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "买家ID")
    @TableField("buyer_id")
    private Long buyerId;

    @Schema(description = "卖家ID")
    @TableField("seller_id")
    private Long sellerId;

    @Schema(description = "物品ID")
    @TableField("goods_id")
    private String goodsId;

    @Schema(description = "物品标题")
    @TableField("goods_title")
    private String goodsTitle;

    @Schema(description = "物品图片")
    @TableField("goods_image")
    private String goodsImage;

    @Schema(description = "物品价格")
    @TableField("goods_price")
    private BigDecimal goodsPrice;

    @Schema(description = "配送方式：1自提 2配送")
    @TableField("delivery_type")
    private Integer deliveryType;

    @Schema(description = "跑腿费")
    @TableField("delivery_fee")
    private BigDecimal deliveryFee;

    @Schema(description = "总金额")
    @TableField("total_amount")
    private BigDecimal totalAmount;

    @Schema(description = "支付方式：1微信 2支付宝")
    @TableField("pay_type")
    private Integer payType;

    @Schema(description = "收货/自提地址")
    private String address;

    @Schema(description = "联系人")
    @TableField("contact_name")
    private String contactName;

    @Schema(description = "联系电话")
    @TableField("contact_phone")
    private String contactPhone;

    @Schema(description = "约定时间")
    @TableField("delivery_time")
    private String deliveryTime;

    @Schema(description = "状态：0待支付 1待收货 2已完成 3已取消 4售后中")
    private Integer status;

    @Schema(description = "支付时间")
    @TableField("pay_time")
    private LocalDateTime payTime;

    @Schema(description = "收货时间")
    @TableField("receive_time")
    private LocalDateTime receiveTime;

    @Schema(description = "取消原因")
    @TableField("cancel_reason")
    private String cancelReason;

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;
}
