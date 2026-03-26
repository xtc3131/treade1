package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建会话请求DTO
 */
@Data
@Schema(description = "创建会话请求DTO")
public class SessionCreateDTO {

    @NotNull(message = "目标用户ID不能为空")
    @Schema(description = "目标用户ID")
    private Long targetUserId;

    @Schema(description = "物品ID（可选，用于发送物品引用消息）")
    private String goodsId;
}
