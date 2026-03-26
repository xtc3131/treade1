package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交评价DTO
 */
@Data
@Schema(description = "提交评价DTO")
public class ReviewSubmitDTO {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    @NotNull(message = "诚信评分不能为空")
    @Min(value = 1, message = "诚信评分最低1分")
    @Max(value = 5, message = "诚信评分最高5分")
    @Schema(description = "诚信评分(1-5)")
    private Integer integrityScore;

    @NotNull(message = "描述相符评分不能为空")
    @Min(value = 1, message = "描述相符评分最低1分")
    @Max(value = 5, message = "描述相符评分最高5分")
    @Schema(description = "描述相符(1-5)")
    private Integer descriptionScore;

    @NotNull(message = "配送服务评分不能为空")
    @Min(value = 1, message = "配送服务评分最低1分")
    @Max(value = 5, message = "配送服务评分最高5分")
    @Schema(description = "配送服务(1-5)")
    private Integer deliveryScore;

    @Size(max = 500, message = "评价内容最多500字")
    @Schema(description = "评价内容")
    private String content;
}
