package com.sqx.app.wallet.wallet.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserWalletRechargeVo {

    @Schema(description = "充值单号")
    private String orderNo;

    @Schema(description = "是否需要拉起第三方支付")
    private Boolean needLaunchPay;

    @Schema(description = "第三方支付参数")
    private String payPayload;
}
