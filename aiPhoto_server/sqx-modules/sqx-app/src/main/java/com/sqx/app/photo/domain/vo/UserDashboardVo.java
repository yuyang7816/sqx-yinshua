package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 用户中心统计视图
 */
@Data
@Schema(description = "用户中心统计视图")
public class UserDashboardVo {

    @Schema(description = "已修复数量")
    private Integer repairedCount;

    @Schema(description = "待支付数量")
    private Integer pendingPayCount;

    @Schema(description = "剩余奖励次数")
    private Integer rewardTimes;

    @Schema(description = "已保存数量")
    private Integer savedCount;

    @Schema(description = "冲印未完成数量")
    private Integer printPendingCount;

    @Schema(description = "是否会员")
    private Boolean vipActive;

    @Schema(description = "会员等级")
    private String vipLevel;

    @Schema(description = "会员到期时间")
    private String vipExpireTime;
}
