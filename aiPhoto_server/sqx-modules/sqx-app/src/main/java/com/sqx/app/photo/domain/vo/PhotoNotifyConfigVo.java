package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 消息推送配置
 */
@Data
@Schema(description = "消息推送配置")
public class PhotoNotifyConfigVo {

    @Schema(description = "小程序订阅消息模板ID列表")
    private List<String> subscribeTemplateIds;
}
