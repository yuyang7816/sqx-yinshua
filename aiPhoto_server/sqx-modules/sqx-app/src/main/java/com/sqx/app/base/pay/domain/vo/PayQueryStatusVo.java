package com.sqx.app.base.pay.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayQueryStatusVo {

    @Schema(description = "业务类型: order / recharge")
    private String bizType;

    @Schema(description = "商户单号")
    private String orderNo;

    @Schema(description = "支付状态: pending / paid / failed / canceled / refunded")
    private String status;

    @Schema(description = "状态文案")
    private String statusText;

    @Schema(description = "支付渠道")
    private String payChannel;

    @Schema(description = "支付渠道文案")
    private String payChannelText;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "提示信息")
    private String message;
}
