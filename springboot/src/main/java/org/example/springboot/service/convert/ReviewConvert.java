package org.example.springboot.service.convert;

import org.example.springboot.dto.response.ReviewResponseDTO;
import org.example.springboot.entity.OrderReview;

/**
 * 评价转换工具类
 */
public class ReviewConvert {

    /**
     * 实体转响应DTO
     */
    public static ReviewResponseDTO toResponseDTO(OrderReview review) {
        if (review == null) {
            return null;
        }
        
        // 计算综合评分
        double avgScore = (review.getIntegrityScore() + review.getDescriptionScore() + review.getDeliveryScore()) / 3.0;
        // 保留一位小数
        avgScore = Math.round(avgScore * 10) / 10.0;
        
        return ReviewResponseDTO.builder()
                .id(review.getId())
                .orderId(review.getOrderId())
                .buyerId(review.getBuyerId())
                .sellerId(review.getSellerId())
                .integrityScore(review.getIntegrityScore())
                .descriptionScore(review.getDescriptionScore())
                .deliveryScore(review.getDeliveryScore())
                .avgScore(avgScore)
                .content(review.getContent())
                .createTime(review.getCreateTime())
                .build();
    }

    /**
     * 用户名脱敏处理
     * 显示首字符 + *** + 尾字符
     */
    public static String maskUsername(String username) {
        if (username == null || username.length() <= 2) {
            return "***";
        }
        return username.charAt(0) + "***" + username.charAt(username.length() - 1);
    }
}
