package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 反馈响应DTO
 */
@Data
@Schema(description = "反馈响应DTO")
public class FeedbackResponseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "类型：1配送问题 2支付问题 3认证问题 4举报 5其他")
    private Integer type;

    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "反馈内容")
    private String content;

    @Schema(description = "状态：0待处理 1处理中 2已处理")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "管理员回复")
    private String reply;

    @Schema(description = "回复时间")
    private LocalDateTime replyTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "截图URL列表")
    private List<String> images;
}
