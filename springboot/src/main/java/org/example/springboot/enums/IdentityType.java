package org.example.springboot.enums;

import lombok.Getter;

/**
 * 身份类型枚举
 */
@Getter
public enum IdentityType {
    STUDENT(1, "学生"),
    STAFF(2, "教职工");

    private final Integer code;
    private final String desc;

    IdentityType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static IdentityType fromCode(Integer code) {
        for (IdentityType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return STUDENT;
    }
}
