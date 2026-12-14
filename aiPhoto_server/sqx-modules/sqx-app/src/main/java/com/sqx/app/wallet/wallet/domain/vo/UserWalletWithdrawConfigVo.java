package com.sqx.app.wallet.wallet.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 钱包提现配置
 */
@Data
@Schema(description = "钱包提现配置")
public class UserWalletWithdrawConfigVo {

    @Schema(description = "单次最小提现金额（元）")
    private BigDecimal minAmount;

    @Schema(description = "单次最大提现金额（元）")
    private BigDecimal maxAmount;

    @Schema(description = "提现手续费率，例如 0.01 表示 1%")
    private BigDecimal serviceFeeRate;
}
