package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 支付订单DTO
 */
@Data
@Schema(description = "支付订单DTO")
public class OrderPayDTO {

    @Schema(description = "支付方式：1微信 2支付宝")
    @NotNull(message = "支付方式不能为空")
    private Integer payType;
}
