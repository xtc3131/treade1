package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会话响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "会话响应DTO")
public class SessionResponseDTO {

    @Schema(description = "会话ID")
    private Long id;

    @Schema(description = "对方用户ID")
    private Long targetUserId;

    @Schema(description = "对方用户名")
    private String targetUsername;

    @Schema(description = "对方头像")
    private String targetAvatar;

    @Schema(description = "对方学院（认证信息）")
    private String targetCollege;

    @Schema(description = "最后一条消息")
    private String lastMessage;

    @Schema(description = "最后消息时间")
    private String lastTime;

    @Schema(description = "未读消息数")
    private Integer unreadCount;

    @Schema(description = "创建时间")
    private String createTime;
}
