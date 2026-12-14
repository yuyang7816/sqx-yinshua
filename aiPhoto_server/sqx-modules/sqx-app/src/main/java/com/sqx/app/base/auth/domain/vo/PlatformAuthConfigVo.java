package com.sqx.app.base.auth.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 多端登录配置
 */
@Data
@Schema(description = "多端登录配置")
public class PlatformAuthConfigVo {

    @Schema(description = "小程序AppId")
    private String maAppId;

    @Schema(description = "公众号AppId")
    private String mpAppId;

    @Schema(description = "App微信AppId")
    private String appWxAppId;

    @Schema(description = "是否开启余额支付")
    private Boolean balancePayEnabled;

    @Schema(description = "是否展示用户钱包")
    private Boolean userWalletEnabled;

    @Schema(description = "是否开启公众号登录")
    private Boolean mpLoginEnabled;
}
