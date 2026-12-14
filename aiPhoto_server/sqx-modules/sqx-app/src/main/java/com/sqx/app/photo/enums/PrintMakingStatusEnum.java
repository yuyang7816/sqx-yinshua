package com.sqx.app.photo.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 冲印制作中细分状态
 */
@Getter
public enum PrintMakingStatusEnum {
    PENDING_MAKE("pending_make", "待制作"),
    PRINTING("printing", "冲印中"),
    PACKAGING("packaging", "包装中");

    private final String code;
    private final String desc;

    PrintMakingStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PrintMakingStatusEnum fromCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (PrintMakingStatusEnum item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static String resolveText(String code) {
        PrintMakingStatusEnum status = fromCode(code);
        return status != null ? status.getDesc() : "制作中";
    }
}
