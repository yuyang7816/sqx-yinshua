package com.sqx.app.photo.config;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.redis.utils.RedisKeys;
import com.sqx.common.redis.utils.RedisUtil;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 启动时补全 AI 相册相关系统配置，避免未执行 SQL 补丁时后台看不到配置项。
 */
@Slf4j
@Component
@Order(1)
public class AiphotoSysConfigInitializer implements ApplicationRunner {

    @Resource
    private ISysConfigService sysConfigService;
    @Resource
    private DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) {
        ensureBalancePayConfig();
        ensureUserWalletConfig();
        ensureMpLoginConfig();
        ensureWithdrawConfig();
        ensureAlipayPayConfig();
        ensureAliyunExpressConfig();
        ensureOrderScheduleConfig();
        ensureNotifyConfig();
    }

    private void ensureBalancePayConfig() {
        String paramKey = SysConfigConstant.Aiphoto.BALANCE_PAY_ENABLED;
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing != null) {
            return;
        }
        SysConfigEntity config = new SysConfigEntity();
        config.setParamKey(paramKey);
        config.setParamValue("0");
        config.setStatus("1");
        config.setRemark("是否展示余额支付：1=展示，0=不展示。关闭后用户端支付时不展示余额支付选项（需先开启用户钱包）。");
        config.setParamType("switch");
        config.setParamTypeDesc("开关配置");
        sysConfigService.save(config);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(config));
        log.info("已初始化系统配置 {}", paramKey);
    }

    private void ensureUserWalletConfig() {
        String paramKey = SysConfigConstant.Aiphoto.USER_WALLET_ENABLED;
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing != null) {
            return;
        }
        SysConfigEntity config = new SysConfigEntity();
        config.setParamKey(paramKey);
        config.setParamValue("0");
        config.setStatus("1");
        config.setRemark("是否展示用户钱包：1=展示，0=不展示。关闭后用户端不展示我的钱包入口，且不可使用余额支付。");
        config.setParamType("switch");
        config.setParamTypeDesc("开关配置");
        sysConfigService.save(config);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(config));
        log.info("已初始化系统配置 {}", paramKey);
    }

    private void ensureMpLoginConfig() {
        String paramKey = SysConfigConstant.Sys.SYS_MP_LOGIN_ENABLED;
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing != null) {
            return;
        }
        SysConfigEntity config = new SysConfigEntity();
        config.setParamKey(paramKey);
        config.setParamValue("1");
        config.setStatus("1");
        config.setRemark("是否开启公众号登录：1=开启，0=关闭。关闭后用户端微信公众号环境不展示微信登录和微信支付，仅支持手机号密码登录。");
        config.setParamType("switch");
        config.setParamTypeDesc("开关配置");
        sysConfigService.save(config);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(config));
        log.info("已初始化系统配置 {}", paramKey);
    }

    private void ensureWithdrawConfig() {
        ensureSimpleConfig(ReferralConstant.withdraw.SYS_WITHDRAW_MAX, "10000",
                "单次最大提现金额（元）", "withdraw", "提现配置");
        ensureSimpleConfig(ReferralConstant.withdraw.SYS_WITHDRAW_MIN, "1",
                "单次最小提现金额（元）", "withdraw", "提现配置");
        ensureSimpleConfig(ReferralConstant.withdraw.SYS_WITHDRAW_RATE, "0",
                "提现手续费率，例如 0.01 表示 1%", "withdraw", "提现配置");
    }

    private void ensureAlipayPayConfig() {
        ensurePayConfig(PayConfigCache.ALI_APPID.getCode(), resolveLegacyAlipayValue(
                new String[]{"pay_ali_appid", "企业支付宝APPID"},
                new String[]{"企业支付宝APPID", "支付宝AppId"},
                "企业支付宝APPID"),
                "支付宝应用 AppId，用于 H5/App 充值与订单支付");
        ensurePayConfig(PayConfigCache.ALI_PUBLIC_KEY.getCode(), resolveLegacyAlipayValue(
                new String[]{"pay_ali_public_key", "企业支付宝公钥"},
                new String[]{"企业支付宝公钥", "支付宝公钥"},
                "企业支付宝公钥"),
                "支付宝公钥（公钥模式必填）");
        ensurePayConfig(PayConfigCache.ALI_PRIVATE_KEY.getCode(), resolveLegacyAlipayValue(
                new String[]{"pay_ali_private_key", "企业支付宝商户秘钥", "企业支付宝商户密钥"},
                new String[]{"企业支付宝商户", "支付宝应用私钥", "支付宝私钥"},
                "企业支付宝商户秘钥"),
                "支付宝应用私钥（必填）");
        ensurePayConfig(PayConfigCache.ALI_MODE.getCode(),
                StringUtils.defaultIfBlank(resolveLegacyAlipayValue(
                        new String[]{"pay_ali_mode"},
                        new String[]{"支付宝支付方式"},
                        "支付宝支付方式 1秘钥 2证书"), "1"),
                "支付宝支付模式：1=公钥模式，2=证书模式");
        ensurePayConfig(PayConfigCache.ALI_SANDBOX.getCode(),
                StringUtils.defaultIfBlank(resolveLegacyAlipayValue(
                        new String[]{"pay_ali_sandbox"},
                        new String[]{"支付宝沙箱"},
                        null), "2"),
                "支付宝沙箱模式：1=开启，2=关闭");
        ensurePayConfig(PayConfigCache.ALI_APP_CERT_PATH.getCode(), resolveLegacyAlipayValue(
                new String[]{"pay_ali_app_cert_path"},
                new String[]{"支付宝证书路径", "应用公钥证书"},
                "支付宝证书路径"),
                "应用公钥证书路径（证书模式必填）");
        ensurePayConfig(PayConfigCache.ALI_ALIPAY_PUBLIC_CERT_PATH.getCode(), resolveLegacyAlipayValue(
                new String[]{"pay_ali_alipay_public_cert_path"},
                new String[]{"支付宝公钥证书路径"},
                null),
                "支付宝公钥证书路径（证书模式必填）");
        ensurePayConfig(PayConfigCache.ALI_ROOT_CERT_PATH.getCode(), resolveLegacyAlipayValue(
                new String[]{"pay_ali_root_cert_path"},
                new String[]{"支付宝根证书路径"},
                null),
                "支付宝根证书路径（证书模式必填）");
        syncAlipayFromCommonInfo();
    }

    private String resolveLegacyAlipayValue(String[] legacyKeys, String[] remarkKeywords, String commonInfoKey) {
        for (String legacyKey : legacyKeys) {
            SysConfigEntity legacy = sysConfigService.getOne(
                    Wrappers.<SysConfigEntity>lambdaQuery()
                            .eq(SysConfigEntity::getParamKey, legacyKey)
                            .last("LIMIT 1"),
                    false
            );
            if (legacy != null && StringUtils.isNotBlank(legacy.getParamValue())) {
                return StringUtils.trim(legacy.getParamValue());
            }
        }
        for (String keyword : remarkKeywords) {
            SysConfigEntity legacyByRemark = sysConfigService.getOne(
                    Wrappers.<SysConfigEntity>lambdaQuery()
                            .like(SysConfigEntity::getRemark, keyword)
                            .last("LIMIT 1"),
                    false
            );
            if (legacyByRemark != null && StringUtils.isNotBlank(legacyByRemark.getParamValue())) {
                return StringUtils.trim(legacyByRemark.getParamValue());
            }
        }
        if (StringUtils.isNotBlank(commonInfoKey)) {
            String commonInfoValue = resolveCommonInfoValue(commonInfoKey);
            if (StringUtils.isNotBlank(commonInfoValue)) {
                return commonInfoValue;
            }
        }
        return "";
    }

    private void syncAlipayFromCommonInfo() {
        String appId = resolveCommonInfoValue("企业支付宝APPID");
        if (StringUtils.isBlank(appId)) {
            return;
        }
        SysConfigEntity appIdConfig = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, PayConfigCache.ALI_APPID.getCode())
                        .last("LIMIT 1"),
                false
        );
        if (appIdConfig == null) {
            return;
        }
        if (!shouldSyncAlipayConfig(appIdConfig)) {
            return;
        }
        syncPayConfigIfPresent(PayConfigCache.ALI_APPID.getCode(), appId);
        syncPayConfigIfPresent(PayConfigCache.ALI_PUBLIC_KEY.getCode(), resolveCommonInfoValue("企业支付宝公钥"));
        syncPayConfigIfPresent(PayConfigCache.ALI_PRIVATE_KEY.getCode(), resolveCommonInfoValue("企业支付宝商户秘钥"));
        String mode = resolveCommonInfoValue("支付宝支付方式 1秘钥 2证书");
        if (StringUtils.isNotBlank(mode)) {
            syncPayConfigIfPresent(PayConfigCache.ALI_MODE.getCode(), mode);
        }
        log.info("已从 common_info 同步支付宝支付配置");
    }

    private boolean shouldSyncAlipayConfig(SysConfigEntity appIdConfig) {
        String currentAppId = StringUtils.trimToEmpty(appIdConfig.getParamValue());
        if (StringUtils.isBlank(currentAppId)) {
            return true;
        }
        SysConfigEntity sandboxConfig = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, PayConfigCache.ALI_SANDBOX.getCode())
                        .last("LIMIT 1"),
                false
        );
        String sandbox = sandboxConfig == null ? "2" : StringUtils.defaultIfBlank(sandboxConfig.getParamValue(), "2");
        if (currentAppId.startsWith("9021") && !"1".equals(sandbox)) {
            log.warn("检测到支付宝沙箱 AppId 与正式环境配置不一致，将从 common_info 同步正式配置");
            return true;
        }
        return false;
    }

    private void syncPayConfigIfPresent(String paramKey, String value) {
        if (StringUtils.isBlank(value)) {
            return;
        }
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing == null || StringUtils.equals(StringUtils.trimToEmpty(existing.getParamValue()), StringUtils.trim(value))) {
            return;
        }
        existing.setParamValue(StringUtils.trim(value));
        sysConfigService.updateById(existing);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(existing));
        log.info("已同步系统配置 {} 的值", paramKey);
    }

    private String resolveCommonInfoValue(String legacyKey) {
        String sql = "SELECT `value` FROM common_info WHERE `min` = ? AND `value` IS NOT NULL AND `value` <> '' LIMIT 1";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, legacyKey);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return StringUtils.trim(resultSet.getString(1));
                }
            }
        } catch (SQLException e) {
            log.debug("读取 common_info 配置失败: {}", legacyKey, e);
        }
        return "";
    }

    private void ensurePayConfig(String paramKey, String defaultValue, String remark) {
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing != null) {
            if (StringUtils.isBlank(existing.getParamValue()) && StringUtils.isNotBlank(defaultValue)) {
                existing.setParamValue(defaultValue);
                sysConfigService.updateById(existing);
                RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(existing));
                log.info("已补全系统配置 {} 的值", paramKey);
            }
            return;
        }
        SysConfigEntity config = new SysConfigEntity();
        config.setParamKey(paramKey);
        config.setParamValue(StringUtils.defaultString(defaultValue));
        config.setStatus("1");
        config.setRemark(remark);
        config.setParamType("pay");
        config.setParamTypeDesc("支付配置");
        sysConfigService.save(config);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(config));
        log.info("已初始化系统配置 {}", paramKey);
    }

    private void ensureAliyunExpressConfig() {
        ensureAliyunExpressAppCodeConfig();
        ensureAliyunExpressApiUrlConfig();
    }

    private void ensureAliyunExpressAppCodeConfig() {
        String paramKey = SysConfigConstant.Aiphoto.ALIYUN_EXPRESS_APP_CODE;
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing != null) {
            return;
        }
        SysConfigEntity config = new SysConfigEntity();
        config.setParamKey(paramKey);
        config.setParamValue(resolveLegacyAliyunExpressAppCode());
        config.setStatus("1");
        config.setRemark("阿里云快递查询 AppCode，用于同步物流轨迹；配额用尽或未配置时展示订单基础物流信息");
        config.setParamType("logistics");
        config.setParamTypeDesc("物流配置");
        sysConfigService.save(config);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(config));
        log.info("已初始化系统配置 {}", paramKey);
    }

    private void ensureAliyunExpressApiUrlConfig() {
        String paramKey = SysConfigConstant.Aiphoto.ALIYUN_EXPRESS_API_URL;
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing != null) {
            return;
        }
        SysConfigEntity config = new SysConfigEntity();
        config.setParamKey(paramKey);
        config.setParamValue("https://wuliu.market.alicloudapi.com/kdi");
        config.setStatus("1");
        config.setRemark("阿里云快递查询接口地址，一般无需修改");
        config.setParamType("logistics");
        config.setParamTypeDesc("物流配置");
        sysConfigService.save(config);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(config));
        log.info("已初始化系统配置 {}", paramKey);
    }

    private String resolveLegacyAliyunExpressAppCode() {
        for (String legacyKey : new String[]{"aliyun_express_appcode", "阿里云快递查询AppCode"}) {
            SysConfigEntity legacy = sysConfigService.getOne(
                    Wrappers.<SysConfigEntity>lambdaQuery()
                            .eq(SysConfigEntity::getParamKey, legacyKey)
                            .last("LIMIT 1"),
                    false
            );
            if (legacy != null && StringUtils.isNotBlank(legacy.getParamValue())) {
                return StringUtils.trim(legacy.getParamValue());
            }
        }
        SysConfigEntity legacyByRemark = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .like(SysConfigEntity::getRemark, "阿里云快递")
                        .last("LIMIT 1"),
                false
        );
        return legacyByRemark != null ? StringUtils.trimToEmpty(legacyByRemark.getParamValue()) : "";
    }

    private void ensureOrderScheduleConfig() {
        ensureSimpleConfig(SysConfigConstant.Aiphoto.ORDER_PAY_EXPIRE_HOURS, "24",
                "待支付订单超时关单（小时），0 表示不自动关单", "order", "订单配置");
        ensureSimpleConfig(SysConfigConstant.Aiphoto.ORDER_AUTO_RECEIVE_DAYS, "7",
                "发货后自动确认收货（天），0 表示不自动确认", "order", "订单配置");
    }

    private void ensureNotifyConfig() {
        ensureSimpleConfig(SysConfigConstant.Aiphoto.NOTIFY_SUBSCRIBE_TEMPLATE_ID, "",
                "小程序消息订阅模板ID，模板字段需包含 thing1、thing2、time3", "notify", "消息推送");
    }

    private void ensureSimpleConfig(String paramKey, String defaultValue, String remark, String paramType, String paramTypeDesc) {
        SysConfigEntity existing = sysConfigService.getOne(
                Wrappers.<SysConfigEntity>lambdaQuery()
                        .eq(SysConfigEntity::getParamKey, paramKey)
                        .last("LIMIT 1"),
                false
        );
        if (existing != null) {
            return;
        }
        SysConfigEntity config = new SysConfigEntity();
        config.setParamKey(paramKey);
        config.setParamValue(defaultValue);
        config.setStatus("1");
        config.setRemark(remark);
        config.setParamType(paramType);
        config.setParamTypeDesc(paramTypeDesc);
        sysConfigService.save(config);
        RedisUtil.setCacheObject(RedisKeys.SYS_CONFIG_KEY + paramKey, JSONObject.toJSONString(config));
        log.info("已初始化系统配置 {}", paramKey);
    }
}
