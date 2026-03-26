package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提交校园认证命令DTO
 */
@Data
@Schema(description = "提交校园认证命令")
public class UserAuthSubmitDTO {

    @NotBlank(message = "学号/工号不能为空")
    @Schema(description = "学号/工号")
    private String studentNo;

    @NotBlank(message = "真实姓名不能为空")
    @Schema(description = "真实姓名")
    private String realName;

    @NotBlank(message = "学院不能为空")
    @Schema(description = "学院")
    private String college;

    @Schema(description = "年级")
    private String grade;

    @NotNull(message = "身份类型不能为空")
    @Schema(description = "身份类型：1学生 2教职工")
    private Integer identityType;
}
