package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 取消订单DTO
 */
@Data
@Schema(description = "取消订单DTO")
public class OrderCancelDTO {

    @Schema(description = "取消原因")
    private String cancelReason;
}
