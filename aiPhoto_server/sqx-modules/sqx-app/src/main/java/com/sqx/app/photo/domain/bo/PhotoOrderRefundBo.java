package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 订单退款入参
 */
@Data
@Schema(description = "订单退款入参")
public class PhotoOrderRefundBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "退款原因")
    private String reason;

    @Schema(description = "是否退回余额（余额支付默认退回）")
    private Boolean refundToBalance;
}
