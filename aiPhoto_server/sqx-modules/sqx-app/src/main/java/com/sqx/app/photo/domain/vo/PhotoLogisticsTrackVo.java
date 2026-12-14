package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 物流轨迹节点
 */
@Data
@Schema(description = "物流轨迹节点")
public class PhotoLogisticsTrackVo {

    @Schema(description = "节点时间")
    private String time;

    @Schema(description = "节点描述")
    private String context;

    @Schema(description = "节点状态")
    private String status;
}
