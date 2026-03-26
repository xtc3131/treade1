package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户认证信息响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户认证信息响应")
public class UserAuthResponseDTO {

    @Schema(description = "认证ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "学号/工号")
    private String studentNo;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "学院")
    private String college;

    @Schema(description = "年级")
    private String grade;

    @Schema(description = "身份类型：1学生 2教职工")
    private Integer identityType;

    @Schema(description = "身份类型描述")
    private String identityTypeDesc;

    @Schema(description = "认证状态：0未认证 1待审核 2已认证 3认证失败")
    private Integer authStatus;

    @Schema(description = "认证状态描述")
    private String authStatusDesc;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
