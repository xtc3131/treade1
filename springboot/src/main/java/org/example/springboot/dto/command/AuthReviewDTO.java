package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审核认证命令DTO
 */
@Data
@Schema(description = "审核认证命令")
public class AuthReviewDTO {

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "是否通过：true通过 false拒绝")
    private Boolean approved;

    @Schema(description = "拒绝原因（拒绝时必填）")
    private String rejectReason;
}
