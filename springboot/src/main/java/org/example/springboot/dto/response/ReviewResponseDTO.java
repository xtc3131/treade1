package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评价响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "评价响应DTO")
public class ReviewResponseDTO {

    @Schema(description = "评价ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "买家ID")
    private Long buyerId;

    @Schema(description = "买家用户名")
    private String buyerName;

    @Schema(description = "买家用户名(脱敏)")
    private String buyerNameMasked;

    @Schema(description = "卖家ID")
    private Long sellerId;

    @Schema(description = "卖家用户名")
    private String sellerName;

    @Schema(description = "诚信评分(1-5)")
    private Integer integrityScore;

    @Schema(description = "描述相符(1-5)")
    private Integer descriptionScore;

    @Schema(description = "配送服务(1-5)")
    private Integer deliveryScore;

    @Schema(description = "综合评分")
    private Double avgScore;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "商品ID")
    private String goodsId;

    @Schema(description = "商品标题")
    private String goodsTitle;

    @Schema(description = "商品图片")
    private String goodsImage;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
