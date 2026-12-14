package com.sqx.app.photo.config;

import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.base.utils.SysConfigUtil;
import com.sqx.common.core.exception.BizException;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * AI相册业务配置
 */
@Component
public class AiphotoAppProperties {

    /**
     * 是否展示余额支付（读取 sys_config.aiphoto_balance_pay_enabled）
     */
    public boolean isBalancePayEnabled() {
        return SysConfigUtil.getBooleanConfigValue(SysConfigConstant.Aiphoto.BALANCE_PAY_ENABLED, false);
    }

    /**
     * 是否展示用户钱包（读取 sys_config.aiphoto_user_wallet_enabled）
     */
    public boolean isUserWalletEnabled() {
        return SysConfigUtil.getBooleanConfigValue(SysConfigConstant.Aiphoto.USER_WALLET_ENABLED, false);
    }

    /**
     * 是否允许余额支付（需同时开启用户钱包与余额支付）
     */
    public boolean canUseBalancePay() {
        return isUserWalletEnabled() && isBalancePayEnabled();
    }

    /**
     * 是否开启公众号登录（读取 sys_config.sys_mp_login_enabled）
     */
    public boolean isMpLoginEnabled() {
        return SysConfigUtil.getBooleanConfigValue(SysConfigConstant.Sys.SYS_MP_LOGIN_ENABLED, true);
    }

    public boolean supportsWechatPay(String platform) {
        if (Objects.equals("mp-account", platform) && !isMpLoginEnabled()) {
            return false;
        }
        return Objects.equals("mp", platform)
                || Objects.equals("mp-account", platform)
                || Objects.equals("app", platform);
    }

    public void ensurePayChannelSupported(String payChannel, String platform) {
        if (Objects.equals("wechat", payChannel) && !supportsWechatPay(platform)) {
            throw new BizException("微信公众号支付未开启");
        }
        if (Objects.equals("balance", payChannel) && !canUseBalancePay()) {
            throw new BizException("余额支付未开启");
        }
    }

    public int getOrderPayExpireHours() {
        return SysConfigUtil.getIntConfigValue(SysConfigConstant.Aiphoto.ORDER_PAY_EXPIRE_HOURS, 24);
    }

    public int getOrderAutoReceiveDays() {
        return SysConfigUtil.getIntConfigValue(SysConfigConstant.Aiphoto.ORDER_AUTO_RECEIVE_DAYS, 7);
    }

    public String getNotifySubscribeTemplateId() {
        return SysConfigUtil.getConfigValue(SysConfigConstant.Aiphoto.NOTIFY_SUBSCRIBE_TEMPLATE_ID, "");
    }
}
