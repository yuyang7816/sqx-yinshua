package com.sqx.app.wallet.wallet.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class UserWalletWithdrawBo {

    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.01", message = "提现金额必须大于0")
    @Schema(description = "提现金额")
    private BigDecimal amount;

    @NotNull(message = "提现账户类型不能为空")
    @Schema(description = "账户类型 1支付宝 2微信")
    private Integer accountType;
}
