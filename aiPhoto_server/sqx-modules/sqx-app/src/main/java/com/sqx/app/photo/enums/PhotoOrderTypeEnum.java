package com.sqx.app.photo.enums;

import com.sqx.common.core.exception.BizException;
import lombok.Getter;

import java.util.Objects;

/**
 * 订单类型
 */
@Getter
public enum PhotoOrderTypeEnum {
    REPAIR("repair", "修复订单"),
    PRINT("print", "冲印订单"),
    VIP("vip", "会员订单");

    private final String code;
    private final String desc;

    PhotoOrderTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PhotoOrderTypeEnum fromCode(String code) {
        for (PhotoOrderTypeEnum item : values()) {
            if (Objects.equals(item.code, code)) {
                return item;
            }
        }
        throw new BizException("不支持的订单类型");
    }
}
