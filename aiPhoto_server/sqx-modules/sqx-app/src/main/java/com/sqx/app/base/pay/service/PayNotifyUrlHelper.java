package com.sqx.app.base.pay.service;

import com.sqx.common.core.utils.SpringContextHolder;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.common.web.utils.HttpContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;

import javax.servlet.http.HttpServletRequest;

/**
 * 构建第三方支付异步回调地址，自动拼接 servlet context-path。
 */
@Slf4j
public final class PayNotifyUrlHelper {

    private PayNotifyUrlHelper() {
    }

    public static String build(String domainConfigKey, String notifyPath) {
        String domain = resolveDomain(domainConfigKey);
        if (StringUtils.isBlank(domain)) {
            log.warn("支付回调域名未配置: {}", domainConfigKey);
            return notifyPath;
        }
        String notifyUrl = joinPath(domain, notifyPath);
        log.info("构建支付回调地址 configKey={} notifyUrl={}", domainConfigKey, notifyUrl);
        return notifyUrl;
    }

    private static String resolveDomain(String domainConfigKey) {
        // 异步回调必须稳定可达，优先使用系统配置的公网 API 域名
        String domain = ConfigUtil.getConfigValue(domainConfigKey);
        if (StringUtils.isBlank(domain)) {
            domain = resolveForwardedDomain();
        }
        if (StringUtils.isBlank(domain)) {
            try {
                if (HttpContextUtil.getHttpServletRequest() != null) {
                    domain = HttpContextUtil.getDomain();
                }
            } catch (Exception ignored) {
                // 非 Web 请求上下文
            }
        }
        return appendContextPath(normalizeDomain(domain));
    }

    private static String resolveForwardedDomain() {
        try {
            HttpServletRequest request = HttpContextUtil.getHttpServletRequest();
            if (request == null) {
                return "";
            }
            String host = firstHeaderValue(request.getHeader("X-Forwarded-Host"));
            if (StringUtils.isBlank(host)) {
                return "";
            }
            String proto = firstHeaderValue(request.getHeader("X-Forwarded-Proto"));
            if (StringUtils.isBlank(proto)) {
                proto = request.getScheme();
            }
            return proto + "://" + host;
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String firstHeaderValue(String value) {
        if (StringUtils.isBlank(value)) {
            return "";
        }
        int commaIndex = value.indexOf(',');
        if (commaIndex > 0) {
            return value.substring(0, commaIndex).trim();
        }
        return value.trim();
    }

    private static String normalizeDomain(String domain) {
        if (StringUtils.isBlank(domain)) {
            return "";
        }
        String value = domain.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private static String appendContextPath(String domain) {
        if (StringUtils.isBlank(domain)) {
            return "";
        }
        String contextPath = resolveContextPath();
        if (StringUtils.isBlank(contextPath) || "/".equals(contextPath)) {
            return domain;
        }
        if (domain.endsWith(contextPath)) {
            return domain;
        }
        return domain + contextPath;
    }

    private static String resolveContextPath() {
        try {
            Environment environment = SpringContextHolder.getBean(Environment.class);
            String contextPath = environment.getProperty("server.servlet.context-path");
            if (StringUtils.isBlank(contextPath)) {
                return "";
            }
            return contextPath.startsWith("/") ? contextPath : "/" + contextPath;
        } catch (Exception e) {
            return "";
        }
    }

    private static String joinPath(String base, String path) {
        if (StringUtils.isBlank(path)) {
            return base;
        }
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        if (StringUtils.isBlank(base)) {
            return normalizedPath;
        }
        return base + normalizedPath;
    }
}
