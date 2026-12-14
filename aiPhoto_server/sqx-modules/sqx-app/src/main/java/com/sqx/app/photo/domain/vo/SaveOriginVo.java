package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 保存原图结果视图
 */
@Data
@Schema(description = "保存原图结果视图")
public class SaveOriginVo {

    @Schema(description = "是否免费")
    private Boolean free;

    @Schema(description = "是否需支付")
    private Boolean needPay;

    @Schema(description = "是否使用奖励")
    private Boolean useReward;

    @Schema(description = "是否会员权益")
    private Boolean vipBenefit;

    @Schema(description = "是否已保存")
    private Boolean saved;

    @Schema(description = "提示信息")
    private String message;
}
