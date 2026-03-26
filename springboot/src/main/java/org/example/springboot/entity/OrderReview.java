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

import java.time.LocalDateTime;

/**
 * 订单评价实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("order_review")
@Schema(description = "订单评价实体类")
public class OrderReview {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单ID")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "买家ID")
    @TableField("buyer_id")
    private Long buyerId;

    @Schema(description = "卖家ID")
    @TableField("seller_id")
    private Long sellerId;

    @Schema(description = "诚信评分(1-5)")
    @TableField("integrity_score")
    private Integer integrityScore;

    @Schema(description = "描述相符(1-5)")
    @TableField("description_score")
    private Integer descriptionScore;

    @Schema(description = "配送服务(1-5)")
    @TableField("delivery_score")
    private Integer deliveryScore;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}
