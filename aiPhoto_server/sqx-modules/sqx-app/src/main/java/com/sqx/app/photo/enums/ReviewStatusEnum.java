package com.sqx.app.photo.enums;

import lombok.Getter;

/**
 * 评价审核状态
 */
@Getter
public enum ReviewStatusEnum {
    PENDING_REVIEW("pending_review", "待审核"),
    APPROVED("approved", "已通过"),
    REJECTED("rejected", "已驳回"),
    HIDDEN("hidden", "已隐藏");

    private final String code;
    private final String desc;

    ReviewStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
