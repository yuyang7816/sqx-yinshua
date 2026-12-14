package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 单日趋势数据
 */
@Data
@Schema(description = "单日趋势数据")
public class PhotoDailyTrendVo {

    @Schema(description = "日期 yyyy-MM-dd")
    private String date;

    @Schema(description = "新增订单数")
    private Integer orderCount;

    @Schema(description = "实付金额")
    private BigDecimal paidAmount;

    @Schema(description = "新增用户数")
    private Integer newUserCount;

    @Schema(description = "新增修复数")
    private Integer repairCount;
}
