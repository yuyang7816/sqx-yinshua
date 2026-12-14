package com.sqx.app.wallet.wallet.domain.bo;

import com.sqx.app.wallet.wallet.enums.Operator;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author chengming
 * @since 2026/1/16
 */
@Data
public class UserWalletUpdateAmountBo {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @NotNull(message = "操作类型不能为空")
    @Schema(description = "操作 增加=incr，减少=decr", implementation = Operator.class)
    private String operator;

    @NotNull(message = "金额不能为空")
    @Schema(description = "金额")
    private BigDecimal amount;
}
