package com.travel.platform.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),

    LOGIN_ERROR(1001, "用户名或密码错误"),
    USER_NOT_EXIST(1002, "用户不存在"),
    USER_DISABLED(1003, "账号已被禁用"),
    TOKEN_INVALID(1004, "Token无效或已过期"),
    USER_ALREADY_EXIST(1005, "用户名已存在"),

    PLAN_NOT_EXIST(2001, "行程方案不存在"),
    PLAN_STATUS_ERROR(2002, "方案状态不正确"),

    ORDER_NOT_EXIST(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态不正确"),

    CONTRACT_NOT_EXIST(4001, "合同不存在"),
    CONTRACT_SIGNED(4002, "合同已签署"),

    GUIDE_NOT_EXIST(5001, "导游不存在"),
    GUIDE_BUSY(5002, "导游当前负载已满"),

    HOTEL_NOT_EXIST(6001, "酒店不存在"),
    ROOM_NOT_AVAILABLE(6002, "房间数量不足"),

    COMPLAINT_NOT_EXIST(7001, "投诉不存在"),
    COMPLAINT_STATUS_ERROR(7002, "投诉状态不正确");

    private final Integer code;
    private final String message;
}
