package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 物品审核DTO
 */
@Data
@Schema(description = "物品审核DTO")
public class GoodsAuditDTO {

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "是否通过：true通过 false拒绝")
    private Boolean approved;

    @Schema(description = "拒绝原因（拒绝时必填）")
    private String rejectReason;
}
