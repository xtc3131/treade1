package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建订单DTO
 */
@Data
@Schema(description = "创建订单DTO")
public class OrderCreateDTO {

    @Schema(description = "物品ID")
    @NotBlank(message = "物品ID不能为空")
    private String goodsId;

    @Schema(description = "配送方式：1自提 2配送")
    @NotNull(message = "配送方式不能为空")
    private Integer deliveryType;

    @Schema(description = "收货/自提地址")
    @NotBlank(message = "地址不能为空")
    private String address;

    @Schema(description = "联系人")
    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @Schema(description = "联系电话")
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    @Schema(description = "约定时间")
    private String deliveryTime;
}
