package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 提交反馈请求DTO
 */
@Data
@Schema(description = "提交反馈请求DTO")
public class FeedbackSubmitDTO {

    @NotNull(message = "反馈类型不能为空")
    @Schema(description = "类型：1配送问题 2支付问题 3认证问题 4举报 5其他")
    private Integer type;

    @NotBlank(message = "反馈内容不能为空")
    @Size(min = 10, max = 500, message = "反馈内容长度必须在10-500字之间")
    @Schema(description = "反馈内容")
    private String content;

    @Schema(description = "截图URL列表")
    private List<String> images;
}
