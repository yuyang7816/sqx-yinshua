package com.sqx.app.base.pay.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PayQueryStatusBo {

    @NotBlank(message = "业务类型不能为空")
    @Schema(description = "业务类型: order=订单支付, recharge=钱包充值")
    private String bizType;

    @Schema(description = "商户单号（订单号或充值单号）")
    private String orderNo;

    @Schema(description = "订单ID（订单支付时可用）")
    private Long orderId;
}
