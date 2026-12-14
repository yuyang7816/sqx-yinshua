package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 标记消息已读
 */
@Data
@Schema(description = "标记消息已读")
public class PhotoNotifyReadBo {

    @NotNull(message = "消息ID不能为空")
    @Schema(description = "消息ID")
    private Long messageId;
}
