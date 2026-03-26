package org.example.springboot.service.convert;

import org.example.springboot.dto.response.OrderResponseDTO;
import org.example.springboot.entity.Order;

/**
 * 订单转换工具类
 */
public class OrderConvert {

    /**
     * 实体转响应DTO
     */
    public static OrderResponseDTO toResponseDTO(Order order) {
        if (order == null) {
            return null;
        }
        return OrderResponseDTO.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .buyerId(order.getBuyerId())
                .sellerId(order.getSellerId())
                .goodsId(order.getGoodsId())
                .goodsTitle(order.getGoodsTitle())
                .goodsImage(order.getGoodsImage())
                .goodsPrice(order.getGoodsPrice())
                .deliveryType(order.getDeliveryType())
                .deliveryTypeName(getDeliveryTypeName(order.getDeliveryType()))
                .deliveryFee(order.getDeliveryFee())
                .totalAmount(order.getTotalAmount())
                .payType(order.getPayType())
                .payTypeName(getPayTypeName(order.getPayType()))
                .address(order.getAddress())
                .contactName(order.getContactName())
                .contactPhone(order.getContactPhone())
                .deliveryTime(order.getDeliveryTime())
                .status(order.getStatus())
                .statusName(getStatusName(order.getStatus()))
                .payTime(order.getPayTime())
                .receiveTime(order.getReceiveTime())
                .cancelReason(order.getCancelReason())
                .createTime(order.getCreateTime())
                .updateTime(order.getUpdateTime())
                .build();
    }

    /**
     * 获取配送方式名称
     */
    public static String getDeliveryTypeName(Integer deliveryType) {
        if (deliveryType == null) return "";
        return switch (deliveryType) {
            case 1 -> "自提";
            case 2 -> "配送";
            default -> "";
        };
    }

    /**
     * 获取支付方式名称
     */
    public static String getPayTypeName(Integer payType) {
        if (payType == null) return "";
        return switch (payType) {
            case 1 -> "微信";
            case 2 -> "支付宝";
            default -> "";
        };
    }

    /**
     * 获取订单状态名称
     */
    public static String getStatusName(Integer status) {
        if (status == null) return "";
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "待收货";
            case 2 -> "已完成";
            case 3 -> "已取消";
            case 4 -> "售后中";
            default -> "";
        };
    }
}
