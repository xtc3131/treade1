package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 钱包响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "钱包响应DTO")
public class WalletResponseDTO {

    @Schema(description = "钱包ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "余额")
    private BigDecimal balance;
}
