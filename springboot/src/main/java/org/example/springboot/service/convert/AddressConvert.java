package org.example.springboot.service.convert;

import org.example.springboot.dto.command.AddressCreateDTO;
import org.example.springboot.dto.command.AddressUpdateDTO;
import org.example.springboot.dto.response.AddressResponseDTO;
import org.example.springboot.entity.UserAddress;

/**
 * 收货地址转换工具类
 */
public class AddressConvert {

    private AddressConvert() {
    }

    /**
     * 创建命令转实体
     */
    public static UserAddress createDtoToEntity(AddressCreateDTO dto, Long userId) {
        UserAddress entity = new UserAddress();
        entity.setUserId(userId);
        entity.setContactName(dto.getContactName());
        entity.setContactPhone(dto.getContactPhone());
        entity.setAddress(dto.getAddress());
        entity.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        return entity;
    }

    /**
     * 更新命令更新实体
     */
    public static void updateDtoToEntity(AddressUpdateDTO dto, UserAddress entity) {
        entity.setContactName(dto.getContactName());
        entity.setContactPhone(dto.getContactPhone());
        entity.setAddress(dto.getAddress());
        if (dto.getIsDefault() != null) {
            entity.setIsDefault(dto.getIsDefault());
        }
    }

    /**
     * 实体转响应DTO
     */
    public static AddressResponseDTO entityToResponse(UserAddress entity) {
        if (entity == null) {
            return null;
        }
        return AddressResponseDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .contactName(entity.getContactName())
                .contactPhone(entity.getContactPhone())
                .address(entity.getAddress())
                .isDefault(entity.getIsDefault())
                .createTime(entity.getCreateTime())
                .build();
    }
}
