package com.sqx.app.base.pay.service;

import com.sqx.common.core.utils.SpringContextHolder;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.common.web.utils.HttpContextUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayNotifyUrlHelperTest {

    @Test
    void build_shouldAppendContextPathFromConfigDomain() {
        try (MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class);
             MockedStatic<SpringContextHolder> springMock = mockStatic(SpringContextHolder.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_h5_domain"))
                    .thenReturn("https://api.example.com");
            Environment environment = mock(Environment.class);
            when(environment.getProperty("server.servlet.context-path")).thenReturn("/sqx_fast");
            springMock.when(() -> SpringContextHolder.getBean(Environment.class)).thenReturn(environment);

            String notifyUrl = PayNotifyUrlHelper.build("sys_h5_domain", "/app/base/pay/notify/ali");

            assertEquals("https://api.example.com/sqx_fast/app/base/pay/notify/ali", notifyUrl);
        }
    }

    @Test
    void build_shouldPreferConfiguredDomainOverRequestDomain() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setScheme("http");
        request.setServerName("192.168.0.131");
        request.setServerPort(9136);
        request.setRequestURI("/sqx_fast/app/photo/order/pay");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        try (MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class);
             MockedStatic<SpringContextHolder> springMock = mockStatic(SpringContextHolder.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_h5_domain"))
                    .thenReturn("https://api.example.com");
            Environment environment = mock(Environment.class);
            when(environment.getProperty("server.servlet.context-path")).thenReturn("/sqx_fast");
            springMock.when(() -> SpringContextHolder.getBean(Environment.class)).thenReturn(environment);

            String notifyUrl = PayNotifyUrlHelper.build("sys_h5_domain", "/app/base/pay/notify/ali");

            assertEquals("https://api.example.com/sqx_fast/app/base/pay/notify/ali", notifyUrl);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void build_shouldUseForwardedHostWhenConfigMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-Host", "api.example.com");
        request.addHeader("X-Forwarded-Proto", "https");
        request.setRequestURI("/sqx_fast/app/photo/order/pay");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        try (MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class);
             MockedStatic<SpringContextHolder> springMock = mockStatic(SpringContextHolder.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_h5_domain")).thenReturn("");
            Environment environment = mock(Environment.class);
            when(environment.getProperty("server.servlet.context-path")).thenReturn("/sqx_fast");
            springMock.when(() -> SpringContextHolder.getBean(Environment.class)).thenReturn(environment);

            String notifyUrl = PayNotifyUrlHelper.build("sys_h5_domain", "/app/base/pay/notify/ali");

            assertEquals("https://api.example.com/sqx_fast/app/base/pay/notify/ali", notifyUrl);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void build_shouldFallbackToRequestDomainWhenConfigAndForwardedMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setScheme("http");
        request.setServerName("192.168.0.131");
        request.setServerPort(9136);
        request.setRequestURI("/sqx_fast/app/photo/order/pay");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        try (MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class);
             MockedStatic<SpringContextHolder> springMock = mockStatic(SpringContextHolder.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_h5_domain")).thenReturn("");
            Environment environment = mock(Environment.class);
            when(environment.getProperty("server.servlet.context-path")).thenReturn("/sqx_fast");
            springMock.when(() -> SpringContextHolder.getBean(Environment.class)).thenReturn(environment);

            String notifyUrl = PayNotifyUrlHelper.build("sys_h5_domain", "/app/base/pay/notify/ali");

            assertEquals("http://192.168.0.131:9136/sqx_fast/app/base/pay/notify/ali", notifyUrl);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
