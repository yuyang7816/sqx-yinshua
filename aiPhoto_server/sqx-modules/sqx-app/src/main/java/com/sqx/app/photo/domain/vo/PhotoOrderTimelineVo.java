package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单时间线
 */
@Data
@Schema(description = "订单时间线")
public class PhotoOrderTimelineVo {

    @Schema(description = "标题")
    private String title;

    @Schema(description = "时间")
    private String time;

    @Schema(description = "是否完成")
    private Boolean done;
}
