package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 敏感词响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "敏感词响应DTO")
public class SensitiveWordResponseDTO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "敏感词")
    private String word;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
