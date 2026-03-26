package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卖家综合评分DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "卖家综合评分DTO")
public class SellerScoreDTO {

    @Schema(description = "卖家ID")
    private Long sellerId;

    @Schema(description = "诚信评分平均分")
    private Double integrityAvg;

    @Schema(description = "描述相符平均分")
    private Double descriptionAvg;

    @Schema(description = "配送服务平均分")
    private Double deliveryAvg;

    @Schema(description = "综合评分")
    private Double totalAvg;

    @Schema(description = "评价总数")
    private Integer reviewCount;
}
