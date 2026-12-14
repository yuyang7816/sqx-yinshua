package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服会话视图
 */
@Data
@Schema(description = "客服会话视图")
public class PhotoCsSessionVo {

    @Schema(description = "会话ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "最后一条消息")
    private String lastMessage;

    @Schema(description = "用户未读数")
    private Integer userUnread;

    @Schema(description = "客服未读数")
    private Integer adminUnread;

    @Schema(description = "状态")
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
