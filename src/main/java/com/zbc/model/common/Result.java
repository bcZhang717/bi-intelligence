package com.zbc.model.common;

import com.zbc.enums.ErrorCodeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果
 *
 * @author bcZhang
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 7838082854464536902L;

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 描述信息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Result(Integer code, T data) {
        this(code, "", data);
    }

    public Result(ErrorCodeEnum errorCodeEnum) {
        this(errorCodeEnum.getCode(), errorCodeEnum.getMessage(), null);
    }

    public static <T> Result<T> success() {
        return new Result<>(0, "OK", null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(0, "OK", data);
    }

    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> error(ErrorCodeEnum errorCodeEnum, String message) {
        return new Result<>(errorCodeEnum.getCode(), message, null);
    }

    public static <T> Result<T> error(ErrorCodeEnum errorCodeEnum) {
        return new Result<>(errorCodeEnum);
    }
}
