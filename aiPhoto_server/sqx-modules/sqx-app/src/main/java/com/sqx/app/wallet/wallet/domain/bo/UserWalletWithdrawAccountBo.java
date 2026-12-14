package com.sqx.app.wallet.wallet.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserWalletWithdrawAccountBo {

    @NotNull(message = "账户类型不能为空")
    @Schema(description = "账户类型 1支付宝 2微信")
    private Integer type;

    @Schema(description = "账户名称/备注")
    private String accountName;

    @Schema(description = "账户账号/收款码地址")
    private String accountNumber;
}
