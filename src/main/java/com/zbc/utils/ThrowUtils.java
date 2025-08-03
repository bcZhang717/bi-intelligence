package com.zbc.utils;

import com.zbc.enums.ErrorCodeEnum;
import com.zbc.exception.BusinessException;

/**
 * 封装异常工具类
 *
 * @author bcZhang
 */
public class ThrowUtils {

    /**
     * 条件成立则抛异常
     *
     * @param condition        条件
     * @param runtimeException 异常
     */
    public static void throwIf(boolean condition, RuntimeException runtimeException) {
        if (condition) {
            throw runtimeException;
        }
    }

    /**
     * 条件成立则抛异常
     *
     * @param condition     条件
     * @param errorCodeEnum 错误码
     */
    public static void throwIf(boolean condition, ErrorCodeEnum errorCodeEnum) {
        throwIf(condition, new BusinessException(errorCodeEnum));
    }

    /**
     * 条件成立则抛异常
     *
     * @param condition     条件
     * @param errorCodeEnum 错误码
     * @param message       错误信息
     */
    public static void throwIf(boolean condition, ErrorCodeEnum errorCodeEnum, String message) {
        throwIf(condition, new BusinessException(errorCodeEnum, message));
    }

}
