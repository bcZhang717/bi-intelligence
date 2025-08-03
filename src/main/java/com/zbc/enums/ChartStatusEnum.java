package com.zbc.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 图表任务状态枚举
 */
@Getter
public enum ChartStatusEnum {
    WAIT("等待中", "wait"),
    RUNNING("执行中", "running"),
    SUCCEED("执行成功", "succeed"),
    FAILED("执行失败", "failed"),
    ;

    private final String text;
    private final String value;

    ChartStatusEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    private static final Map<String, ChartStatusEnum> VALUE_MAP = new HashMap<>();

    static {
        for (ChartStatusEnum value : ChartStatusEnum.values()) {
            VALUE_MAP.put(value.getValue(), value);
        }
    }

    /**
     * 根据 value 获取枚举
     *
     * @param value wait/running/succeed/failed
     * @return ChartStatusEnum
     */
    public static ChartStatusEnum getEnumByValue(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        return VALUE_MAP.get(value);
    }

}
