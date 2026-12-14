package com.sqx.app.photo.enums;

import lombok.Getter;

/**
 * 满意度等级
 */
@Getter
public enum ReviewLevelEnum {
    SATISFIED("satisfied", "满意"),
    OKAY("okay", "一般"),
    UNSATISFIED("unsatisfied", "不满意");

    private final String code;
    private final String label;

    ReviewLevelEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static ReviewLevelEnum fromCode(String code) {
        for (ReviewLevelEnum item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return SATISFIED;
    }
}
