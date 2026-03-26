package org.example.springboot.enums;

import lombok.Getter;

/**
 * 物品状态枚举
 */
@Getter
public enum GoodsStatus {
    
    OFF_SALE(0, "下架"),
    ON_SALE(1, "上架"),
    SOLD_OUT(2, "已售出");

    private final Integer code;
    private final String desc;

    GoodsStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     */
    public static GoodsStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (GoodsStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 检查code是否有效
     */
    public static boolean isValidCode(Integer code) {
        return getByCode(code) != null;
    }
}
