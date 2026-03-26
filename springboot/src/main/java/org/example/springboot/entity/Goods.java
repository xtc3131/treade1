package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物品实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("goods")
@Schema(description = "物品实体类")
public class Goods {

    @TableId(type = IdType.ASSIGN_UUID)
    @Schema(description = "物品ID(UUID)")
    private String id;

    @Schema(description = "发布者ID")
    @NotNull(message = "发布者ID不能为空")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "分类ID")
    @NotNull(message = "分类ID不能为空")
    @TableField("category_id")
    private Long categoryId;

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题不能超过100个字符")
    private String title;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "自提价格")
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;

    @Schema(description = "所属学院")
    private String college;

    @Schema(description = "自提地点")
    @TableField("pickup_address")
    private String pickupAddress;

    @Schema(description = "支持配送：0否 1是")
    @TableField("support_delivery")
    private Integer supportDelivery;

    @Schema(description = "审核状态：0待审核 1通过 2拒绝")
    @TableField("audit_status")
    private Integer auditStatus;

    @Schema(description = "状态：0下架 1上架 2已售出")
    private Integer status;

    @Schema(description = "是否置顶：0否 1是")
    @TableField("is_top")
    private Integer isTop;

    @Schema(description = "浏览量")
    @TableField("view_count")
    private Integer viewCount;

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField("update_time")
    private LocalDateTime updateTime;
}
