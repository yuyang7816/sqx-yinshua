package com.sqx.app.wallet.transaction.domain.vo;

import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:12:03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserWalletTransactionVo extends UserWalletTransaction {

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "交易类型文本")
    private String transactionTypeText;

    @Schema(description = "资金流向文本")
    private String directionText;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "支付渠道")
    private String payChannel;

    @Schema(description = "支付渠道文本")
    private String payChannelText;

    @Schema(description = "是否可原路退款")
    private Boolean canRefundRecharge;
}
