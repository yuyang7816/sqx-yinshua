package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户消息提醒汇总
 */
@Data
@Schema(description = "用户消息提醒汇总")
public class PhotoNotifySummaryVo {

    @Schema(description = "站内消息未读数")
    private Integer messageUnread;

    @Schema(description = "客服消息未读数")
    private Integer csUnread;

    @Schema(description = "总未读数")
    private Integer totalUnread;
}
