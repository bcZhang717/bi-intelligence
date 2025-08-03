package com.zbc.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户角色枚举类
 */
@Getter
public enum UserRoleEnum {

    USER("用户", "user"),
    ADMIN("管理员", "admin"),
    ;

    private final String text;
    private final String value;

    UserRoleEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    private static final Map<String, UserRoleEnum> VALUE_MAP = new HashMap<>();

    static {
        for (UserRoleEnum anEnum : UserRoleEnum.values()) {
            VALUE_MAP.put(anEnum.value, anEnum); // roleEnum.value: user/admin
        }
    }

    /**
     * 根据 value 获取枚举
     *
     * @param value user/admin
     * @return UserRoleEnum
     */
    public static UserRoleEnum getEnumByValue(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        return VALUE_MAP.get(value);
    }
}
