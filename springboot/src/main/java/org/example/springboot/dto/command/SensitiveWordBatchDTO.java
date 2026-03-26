package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 敏感词批量操作DTO
 */
@Data
@Schema(description = "敏感词批量操作DTO")
public class SensitiveWordBatchDTO {

    @NotEmpty(message = "敏感词列表不能为空")
    @Schema(description = "敏感词列表")
    private List<String> words;
}
