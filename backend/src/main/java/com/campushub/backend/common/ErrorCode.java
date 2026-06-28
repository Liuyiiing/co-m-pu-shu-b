package com.campushub.backend.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    SUCCESS(HttpStatus.OK, "ok"),
    INVALID_PARAM(HttpStatus.BAD_REQUEST, "请求参数不合法"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "未登录或令牌无效"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "无权限执行当前操作"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "资源不存在"),
    DUPLICATE_STUDENT_NO(HttpStatus.CONFLICT, "学号已注册"),
    TASK_NOT_OPEN(HttpStatus.CONFLICT, "当前任务不可接单"),
    ORDER_STATE_CONFLICT(HttpStatus.CONFLICT, "当前订单状态不允许执行该动作"),
    REVIEW_ALREADY_EXISTS(HttpStatus.CONFLICT, "评价已提交，不能重复评价"),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "refresh token 已失效或不匹配"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "服务内部错误");

    private final HttpStatus httpStatus;
    private final String defaultMessage;
}
