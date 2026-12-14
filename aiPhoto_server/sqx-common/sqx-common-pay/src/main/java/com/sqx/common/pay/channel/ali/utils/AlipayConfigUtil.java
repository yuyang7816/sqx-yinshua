package com.sqx.common.pay.channel.ali.utils;

import com.alipay.api.*;
import com.sqx.common.core.exception.SqxException;
import com.sqx.common.pay.channel.ali.constants.AlipayConstant;
import com.sqx.common.pay.channel.ali.enums.AliMode;
import com.sqx.common.pay.channel.ali.enums.AliSandbox;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/18
 */
@Slf4j
public class AlipayConfigUtil {

    /**
     * 支付宝客户端
     * @return
     * @throws AlipayApiException
     */
    public static AlipayClient getAlipayClient() throws AlipayApiException {
        AlipayConfig config = new AlipayConfig();

        //设置网关地址
        config.setServerUrl(AlipayConstant.SERVER_URL);
        //设置请求格式，固定值json
        config.setFormat(AlipayConstants.FORMAT_JSON);
        //设置字符集
        config.setCharset(AlipayConstants.CHARSET_UTF8);
        //设置签名类型
        config.setSignType(AlipayConstants.SIGN_TYPE_RSA2);

        String appId = requireConfigValue(PayConfigCache.ALI_APPID.getCode(), "支付宝AppId");
        config.setAppId(appId);
        String privateKey = requireConfigValue(PayConfigCache.ALI_PRIVATE_KEY.getCode(), "支付宝应用私钥");
        config.setPrivateKey(privateKey);

        // 是否为沙箱模式
        String sandbox = ConfigUtil.getConfigValueOrDefault(PayConfigCache.ALI_SANDBOX.getCode());
        if (Objects.equals(sandbox, AliSandbox.YES.getCode())) {
            config.setServerUrl(AlipayConstant.SANDBOX_SERVER_URL);
        }

        // 是否开启证书模式
        String aliMode = requireConfigValue(PayConfigCache.ALI_MODE.getCode(), "支付宝支付模式");
        if (Objects.equals(AliMode.PUBLIC_KEY.getCode(), aliMode)) {
            String publicKey = requireConfigValue(PayConfigCache.ALI_PUBLIC_KEY.getCode(), "支付宝公钥");
            config.setAlipayPublicKey(publicKey);
        } else if (Objects.equals(AliMode.CERT.getCode(), aliMode)) {
            String appCertPath = requireConfigValue(PayConfigCache.ALI_APP_CERT_PATH.getCode(), "支付宝应用公钥证书路径");
            config.setAppCertPath(appCertPath);

            String alipayPublicCertPath = requireConfigValue(PayConfigCache.ALI_ALIPAY_PUBLIC_CERT_PATH.getCode(), "支付宝公钥证书路径");
            config.setAlipayPublicCertPath(alipayPublicCertPath);

            String rootCertPath = requireConfigValue(PayConfigCache.ALI_ROOT_CERT_PATH.getCode(), "支付宝根证书路径");
            config.setRootCertPath(rootCertPath);
        } else {
            log.error("支付宝支付模式配置错误, 当前配置: {}", aliMode);
            throw new SqxException("支付失败");
        }

        return new DefaultAlipayClient(config);
    }

    private static String requireConfigValue(String configKey, String configLabel) {
        String value = ConfigUtil.getConfigValueOrDefault(configKey);
        if (StringUtils.isBlank(value)) {
            log.error("支付宝支付配置缺失: {} ({})", configLabel, configKey);
            throw new SqxException("支付宝支付未配置，请联系管理员在系统配置中填写" + configLabel + "（" + configKey + "）");
        }
        return value.trim();
    }
}
