package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 业务报表统计
 */
@Data
@Schema(description = "业务报表统计")
public class PhotoBusinessReportVo {

    @Schema(description = "C端用户总数")
    private Integer appUserTotal;

    @Schema(description = "修复记录总数")
    private Integer repairRecordTotal;

    @Schema(description = "修复订单总数")
    private Integer repairOrderTotal;

    @Schema(description = "冲印订单总数")
    private Integer printOrderTotal;

    @Schema(description = "会员订单总数")
    private Integer vipOrderTotal;

    @Schema(description = "邀请成功总数")
    private Integer inviteSuccessTotal;

    @Schema(description = "累计实付金额")
    private BigDecimal paidAmountTotal;

    @Schema(description = "待支付订单数")
    private Integer pendingPayCount;

    @Schema(description = "冲印制作中订单数")
    private Integer printMakingCount;

    @Schema(description = "今日新增用户")
    private Integer todayRegisterCount;

    @Schema(description = "今日新增修复")
    private Integer todayRepairCount;

    @Schema(description = "今日实付金额")
    private BigDecimal todayPaidAmount;

    @Schema(description = "当月实付金额")
    private BigDecimal monthPaidAmount;

    @Schema(description = "今日新增订单")
    private Integer todayOrderCount;

    @Schema(description = "今日完成订单")
    private Integer todayCompletedCount;
}
