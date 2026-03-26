package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户状态更新命令DTO
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户状态更新命令")
public class UserStatusUpdateDTO {

    @Schema(description = "用户状态", example = "1", allowableValues = {"0", "1"})
    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "^[01]$", message = "状态值只能是0或1")
    private String status;
}
