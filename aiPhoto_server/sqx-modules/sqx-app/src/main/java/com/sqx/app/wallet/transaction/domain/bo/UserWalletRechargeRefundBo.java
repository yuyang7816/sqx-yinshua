package com.sqx.app.wallet.transaction.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserWalletRechargeRefundBo {

    @NotNull(message = "交易记录ID不能为空")
    @Schema(description = "充值交易记录ID")
    private Long id;

    @Schema(description = "退款原因")
    private String reason;
}
