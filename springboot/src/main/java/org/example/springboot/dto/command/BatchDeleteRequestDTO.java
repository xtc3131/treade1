package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 批量删除请求DTO
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "批量删除请求")
public class BatchDeleteRequestDTO {

    @Schema(description = "要删除的用户ID列表", example = "[1, 2, 3]")
    @NotEmpty(message = "用户ID列表不能为空")
    private List<Long> ids;
}
