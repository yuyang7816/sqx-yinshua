package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服消息视图
 */
@Data
@Schema(description = "客服消息视图")
public class PhotoCsMessageVo {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "发送方 user/admin")
    private String senderType;

    @Schema(description = "发送方ID")
    private Long senderId;

    @Schema(description = "发送方昵称")
    private String senderName;

    @Schema(description = "发送方头像")
    private String senderAvatar;

    @Schema(description = "消息内容")
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
