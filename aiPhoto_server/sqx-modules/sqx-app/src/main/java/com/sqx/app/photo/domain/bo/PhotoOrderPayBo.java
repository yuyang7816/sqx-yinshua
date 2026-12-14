package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 订单支付入参
 */
@Data
@Schema(description = "订单支付入参")
public class PhotoOrderPayBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    @NotBlank(message = "支付渠道不能为空")
    @Schema(description = "支付渠道 wechat/alipay/balance")
    private String payChannel;

    @Schema(description = "客户端平台 mp/mp-account/h5/app")
    private String platform;

    @Schema(description = "支付完成后回跳地址")
    private String redirectUri;
}
