package com.sqx.app.photo.enums;

import lombok.Getter;

/**
 * 订单状态
 */
@Getter
public enum PhotoOrderStatusEnum {
    PENDING_PAY("pending_pay", "待支付"),
    PAID("paid", "已支付"),
    PROCESSING("processing", "处理中"),
    DOING("doing", "制作中"),
    SHIPPED("shipped", "已发货"),
    COMPLETED("completed", "已完成"),
    DONE("done", "已完成"),
    CANCELED("canceled", "已取消"),
    REFUNDED("refunded", "已退款");

    private final String code;
    private final String desc;

    PhotoOrderStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
