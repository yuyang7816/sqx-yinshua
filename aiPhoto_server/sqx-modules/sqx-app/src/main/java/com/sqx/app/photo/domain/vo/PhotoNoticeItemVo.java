package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息通知列表项
 */
@Data
@Schema(description = "消息通知列表项")
public class PhotoNoticeItemVo {

    @Schema(description = "唯一标识")
    private String key;

    @Schema(description = "类型：cs=客服, message=站内消息")
    private String type;

    @Schema(description = "类型标签")
    private String typeTag;

    @Schema(description = "类型样式")
    private String typeClass;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "摘要")
    private String message;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "时间")
    private LocalDateTime time;

    @Schema(description = "未读角标")
    private Integer badge;

    @Schema(description = "是否未读")
    private Boolean unread;

    @Schema(description = "跳转链接")
    private String url;

    @Schema(description = "关联ID")
    private Long refId;
}
