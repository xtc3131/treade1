package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 批量删除结果响应DTO
 * @author system
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "批量删除结果响应")
public class BatchDeleteResultDTO {

    @Schema(description = "成功删除数量", example = "5")
    private int successCount;

    @Schema(description = "删除失败数量", example = "2")
    private int failedCount;

    @Schema(description = "删除失败的用户名列表")
    private List<String> failedUsers;
}
