package org.example.springboot.enums;

import lombok.Getter;

/**
 * 认证状态枚举
 */
@Getter
public enum AuthStatus {
    NOT_AUTHENTICATED(0, "未认证"),
    PENDING(1, "待审核"),
    AUTHENTICATED(2, "已认证"),
    REJECTED(3, "认证失败");

    private final Integer code;
    private final String desc;

    AuthStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AuthStatus fromCode(Integer code) {
        for (AuthStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return NOT_AUTHENTICATED;
    }
}
