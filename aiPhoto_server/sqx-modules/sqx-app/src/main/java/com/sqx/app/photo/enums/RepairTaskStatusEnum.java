package com.sqx.app.photo.enums;

import lombok.Getter;

/**
 * 修复任务状态
 */
@Getter
public enum RepairTaskStatusEnum {
    CREATED("CREATED", "已创建"),
    WAITING("WAITING", "排队中"),
    PROCESSING("PROCESSING", "处理中"),
    SUCCESS("SUCCESS", "成功"),
    FAILED("FAILED", "失败"),
    CANCELED("CANCELED", "已取消");

    private final String code;
    private final String desc;

    RepairTaskStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
