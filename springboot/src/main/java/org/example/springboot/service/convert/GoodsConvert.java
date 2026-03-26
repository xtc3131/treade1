package org.example.springboot.service.convert;

import org.example.springboot.dto.command.GoodsPublishDTO;
import org.example.springboot.dto.response.GoodsResponseDTO;
import org.example.springboot.entity.Goods;
import org.example.springboot.enums.AuditStatus;
import org.example.springboot.enums.GoodsStatus;

/**
 * 物品对象转换工具类
 */
public class GoodsConvert {

    /**
     * 发布DTO转实体
     */
    public static Goods publishDtoToEntity(GoodsPublishDTO dto, Long userId, String college) {
        Goods goods = new Goods();
        goods.setId(dto.getId());
        goods.setUserId(userId);
        goods.setCategoryId(dto.getCategoryId());
        goods.setTitle(dto.getTitle());
        goods.setDescription(dto.getDescription());
        goods.setPrice(dto.getPrice());
        goods.setCollege(college);
        goods.setPickupAddress(dto.getPickupAddress());
        goods.setSupportDelivery(dto.getSupportDelivery() != null ? dto.getSupportDelivery() : 0);
        goods.setAuditStatus(AuditStatus.PENDING.getCode());
        goods.setStatus(GoodsStatus.ON_SALE.getCode());
        goods.setIsTop(0);
        goods.setViewCount(0);
        return goods;
    }

    /**
     * 实体转响应DTO（基础转换，不含关联数据）
     */
    public static GoodsResponseDTO entityToResponse(Goods goods) {
        GoodsResponseDTO dto = new GoodsResponseDTO();
        dto.setId(goods.getId());
        dto.setUserId(goods.getUserId());
        dto.setCategoryId(goods.getCategoryId());
        dto.setTitle(goods.getTitle());
        dto.setDescription(goods.getDescription());
        dto.setPrice(goods.getPrice());
        dto.setCollege(goods.getCollege());
        dto.setPickupAddress(goods.getPickupAddress());
        dto.setSupportDelivery(goods.getSupportDelivery());
        dto.setAuditStatus(goods.getAuditStatus());
        dto.setStatus(goods.getStatus());
        dto.setIsTop(goods.getIsTop());
        dto.setViewCount(goods.getViewCount());
        dto.setCreateTime(goods.getCreateTime());
        dto.setUpdateTime(goods.getUpdateTime());
        
        // 设置状态描述
        AuditStatus auditStatus = AuditStatus.getByCode(goods.getAuditStatus());
        if (auditStatus != null) {
            dto.setAuditStatusDesc(auditStatus.getDesc());
        }
        
        GoodsStatus goodsStatus = GoodsStatus.getByCode(goods.getStatus());
        if (goodsStatus != null) {
            dto.setStatusDesc(goodsStatus.getDesc());
        }
        
        return dto;
    }
}
