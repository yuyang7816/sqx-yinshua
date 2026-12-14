package com.sqx.app.base.constants;

/**
 * @author chengming
 * @since 2025/5/16
 */
public class BaseConstant {

    /**
     * app基础服务路径
     */
    public static final String BASE_APP_PREFIX = "/app/base";

    /**
     * admin基础服务路径
     */
    public static final String BASE_ADMIN_PREFIX = "/admin/base";

    /**
     * 第三方支付异步回调路径（需拼接域名）
     */
    public static final String PAY_NOTIFY_URL = BASE_APP_PREFIX + "/pay/notify/%s";
}
