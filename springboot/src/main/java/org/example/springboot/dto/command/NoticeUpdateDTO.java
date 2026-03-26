package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新公告请求DTO
 */
@Data
@Schema(description = "更新公告请求DTO")
public class NoticeUpdateDTO {

    @NotNull(message = "公告ID不能为空")
    @Schema(description = "公告ID")
    private Long id;

    @Size(max = 100, message = "标题长度不能超过100字")
    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;
}
