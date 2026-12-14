package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 业务趋势统计
 */
@Data
@Schema(description = "业务趋势统计")
public class PhotoBusinessTrendVo {

    @Schema(description = "每日趋势")
    private List<PhotoDailyTrendVo> dailyTrends;

    @Schema(description = "订单状态分布")
    private List<PhotoOrderStatusStatVo> orderStatusStats;
}
