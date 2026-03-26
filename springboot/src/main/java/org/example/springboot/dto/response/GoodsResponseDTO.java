package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品响应DTO
 */
@Data
@Schema(description = "物品响应DTO")
public class GoodsResponseDTO {

    @Schema(description = "物品ID")
    private String id;

    @Schema(description = "发布者ID")
    private Long userId;

    @Schema(description = "发布者用户名")
    private String username;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "自提价格")
    private BigDecimal price;

    @Schema(description = "所属学院")
    private String college;

    @Schema(description = "自提地点")
    private String pickupAddress;

    @Schema(description = "支持配送：0否 1是")
    private Integer supportDelivery;

    @Schema(description = "审核状态：0待审核 1通过 2拒绝")
    private Integer auditStatus;

    @Schema(description = "审核状态描述")
    private String auditStatusDesc;

    @Schema(description = "状态：0下架 1上架 2已售出")
    private Integer status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "是否置顶：0否 1是")
    private Integer isTop;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "物品图片列表")
    private List<String> images;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
