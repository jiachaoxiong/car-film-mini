package com.carfilm.common;

import lombok.Data;

/**
 * 统一响应结果
 */
@Data
public class Result<T> {

    /** 状态码: 0=成功, 非0=失败 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 响应数据 */
    private T data;

    private Result() {}

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ===== 成功 =====
    public static <T> Result<T> ok() {
        return new Result<>(0, "ok", null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(0, "ok", data);
    }

    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(0, message, data);
    }

    // ===== 失败 =====
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(5000, message, null);
    }

    // ===== 常用错误 =====
    public static <T> Result<T> paramError(String message) {
        return new Result<>(1001, message, null);
    }

    public static <T> Result<T> unauthorized() {
        return new Result<>(1002, "请先登录", null);
    }

    public static <T> Result<T> forbidden() {
        return new Result<>(1003, "权限不足", null);
    }

    public static <T> Result<T> notFound(String message) {
        return new Result<>(1004, message, null);
    }

    public static <T> Result<T> serverError(String message) {
        return new Result<>(5000, message, null);
    }
}
