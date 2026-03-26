package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 回复反馈请求DTO
 */
@Data
@Schema(description = "回复反馈请求DTO")
public class FeedbackReplyDTO {

    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈ID")
    private Long id;

    @NotBlank(message = "回复内容不能为空")
    @Schema(description = "回复内容")
    private String reply;
}
