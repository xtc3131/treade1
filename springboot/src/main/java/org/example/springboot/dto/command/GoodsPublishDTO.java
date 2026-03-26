package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物品发布DTO
 */
@Data
@Schema(description = "物品发布DTO")
public class GoodsPublishDTO {

    @Schema(description = "物品ID(UUID)，前端预生成")
    @NotBlank(message = "物品ID不能为空")
    private String id;

    @Schema(description = "分类ID")
    @NotNull(message = "分类ID不能为空")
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

    @Schema(description = "自提地点")
    private String pickupAddress;

    @Schema(description = "支持配送：0否 1是")
    private Integer supportDelivery;
}
