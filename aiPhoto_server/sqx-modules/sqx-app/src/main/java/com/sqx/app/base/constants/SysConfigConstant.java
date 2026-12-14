package com.sqx.app.base.constants;

/**
 * @author chengming
 * @since 2025/12/19
 */
public interface SysConfigConstant {

    /**
     * 系统配置
     */
    interface Sys {
        /**
         * 微信小程序 appId（登录/支付/消息等统一使用）
         */
        String SYS_WECHAT_JSAPI_APPID = "sys_wechat_jsapi_appid";

        /**
         * 微信小程序 secret（登录/支付/消息等统一使用）
         */
        String SYS_WECHAT_JSAPI_SECRET = "sys_wechat_jsapi_secret";

        /**
         * @deprecated 请使用 {@link #SYS_WECHAT_JSAPI_APPID}
         */
        @Deprecated
        String SYS_USER_MA_APPID = SYS_WECHAT_JSAPI_APPID;

        /**
         * @deprecated 请使用 {@link #SYS_WECHAT_JSAPI_SECRET}
         */
        @Deprecated
        String SYS_USER_MA_SECRET = SYS_WECHAT_JSAPI_SECRET;

        /**
         * 用户端公众号appid
         */
        String SYS_USER_MP_APPID = "sys_user_mp_appid";

        /**
         * 用户端公众号secret
         */
        String SYS_USER_MP_SECRET = "sys_user_mp_secret";

        /**
         * 用户端App微信appid
         */
        String SYS_USER_APP_WX_APPID = "sys_user_app_wx_appid";

        /**
         * 用户端App微信secret
         */
        String SYS_USER_APP_WX_SECRET = "sys_user_app_wx_secret";

        /**
         * h5服务域名配置
         */
        String SYS_H5_DOMAIN = "sys_h5_domain";

        /**
         * 是否开启公众号登录：1=开启，0=关闭
         */
        String SYS_MP_LOGIN_ENABLED = "sys_mp_login_enabled";
    }

    /**
     * AI相册业务配置
     */
    interface Aiphoto {
        /**
         * 是否展示余额支付：1=展示，0=不展示
         */
        String BALANCE_PAY_ENABLED = "aiphoto_balance_pay_enabled";

        /**
         * 是否展示用户钱包：1=展示，0=不展示
         */
        String USER_WALLET_ENABLED = "aiphoto_user_wallet_enabled";

        /**
         * 阿里云快递查询 AppCode（物流轨迹）
         */
        String ALIYUN_EXPRESS_APP_CODE = "aiphoto_aliyun_express_appcode";

        /**
         * 阿里云快递查询接口地址，默认 https://wuliu.market.alicloudapi.com/kdi
         */
        String ALIYUN_EXPRESS_API_URL = "aiphoto_aliyun_express_api_url";

        /**
         * 待支付订单超时关单（小时）
         */
        String ORDER_PAY_EXPIRE_HOURS = "aiphoto_order_pay_expire_hours";

        /**
         * 发货后自动确认收货（天）
         */
        String ORDER_AUTO_RECEIVE_DAYS = "aiphoto_order_auto_receive_days";

        /**
         * 小程序消息订阅模板ID（字段需包含 thing1/thing2/time3）
         */
        String NOTIFY_SUBSCRIBE_TEMPLATE_ID = "aiphoto_notify_subscribe_template_id";
    }
}
