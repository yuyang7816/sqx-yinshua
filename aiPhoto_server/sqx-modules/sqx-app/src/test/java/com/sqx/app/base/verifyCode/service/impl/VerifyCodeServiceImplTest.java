package com.sqx.app.base.verifyCode.service.impl;

import com.sqx.app.base.template.service.SmsTemplateService;
import com.sqx.app.base.verifyCode.constans.VerifyCodeConstant;
import com.sqx.app.base.verifyCode.db.service.IVerifyCodeService;
import com.sqx.app.base.verifyCode.domain.entity.VerifyCode;
import com.sqx.common.mail.service.IMailService;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.common.redis.utils.RedisUtil;
import com.sqx.common.sms.SmsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerifyCodeServiceImplTest {

    @Mock
    private IVerifyCodeService iVerifyCodeService;
    @Mock
    private IMailService mailService;
    @Mock
    private SmsService smsService;
    @Mock
    private SmsTemplateService smsTemplateService;

    @InjectMocks
    private VerifyCodeServiceImpl service;

    @Test
    void verify_shouldReturnFalseWhenCacheMissing() {
        try (MockedStatic<RedisUtil> redisMock = mockStatic(RedisUtil.class)) {
            redisMock.when(() -> RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + "13800000000")).thenReturn(false);

            assertFalse(service.verify("13800000000", "123456"));
        }
    }

    @Test
    void verify_shouldReturnFalseWhenCodeMismatch() {
        try (MockedStatic<RedisUtil> redisMock = mockStatic(RedisUtil.class)) {
            redisMock.when(() -> RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + "13800000000")).thenReturn(true);
            redisMock.when(() -> RedisUtil.getCacheObject(VerifyCodeConstant.CACHE_KEY + "13800000000")).thenReturn("111111");

            assertFalse(service.verify("13800000000", "123456"));
        }
    }

    @Test
    void verify_shouldAcceptMatchingCodeAndClearCache() {
        try (MockedStatic<RedisUtil> redisMock = mockStatic(RedisUtil.class)) {
            redisMock.when(() -> RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + "13800000000")).thenReturn(true);
            redisMock.when(() -> RedisUtil.getCacheObject(VerifyCodeConstant.CACHE_KEY + "13800000000")).thenReturn("123456");

            assertTrue(service.verify("13800000000", "123456"));

            redisMock.verify(() -> RedisUtil.deleteObject(VerifyCodeConstant.CACHE_KEY + "13800000000"));
            verify(iVerifyCodeService).update(any(VerifyCode.class), any());
        }
    }

    @Test
    void sendPhoneCode_shouldSendSmsAndCacheCode() {
        when(smsTemplateService.getContentByBizCode("register")).thenReturn("【%s】验证码 %s");

        try (MockedStatic<RedisUtil> redisMock = mockStatic(RedisUtil.class);
             MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_server_name")).thenReturn("AI相册");
            redisMock.when(() -> RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + "13800000000")).thenReturn(false);

            VerifyCode result = service.sendPhoneCode("13800000000", "register");

            assertNotNull(result);
            assertEquals("13800000000", result.getPhone());
            assertEquals(1, result.getStatus());
            verify(smsService).sendSms(eq("13800000000"), any(String.class));
            redisMock.verify(() -> RedisUtil.setCacheObject(
                    eq(VerifyCodeConstant.CACHE_KEY + "13800000000"), any(String.class), eq(Duration.ofMinutes(10))));
            verify(iVerifyCodeService).save(any(VerifyCode.class));
        }
    }

    @Test
    void sendPhoneCode_shouldReplaceExistingCache() {
        when(smsTemplateService.getContentByBizCode("register")).thenReturn("bad-template");

        try (MockedStatic<RedisUtil> redisMock = mockStatic(RedisUtil.class);
             MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_server_name")).thenReturn("");
            redisMock.when(() -> RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + "13800000000")).thenReturn(true);

            service.sendPhoneCode("13800000000", "register");

            redisMock.verify(() -> RedisUtil.deleteObject(VerifyCodeConstant.CACHE_KEY + "13800000000"));
            ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
            verify(smsService).sendSms(eq("13800000000"), contentCaptor.capture());
            assertTrue(contentCaptor.getValue().contains("AI相册修复"));
        }
    }

    @Test
    void sendMailCode_shouldSendMailAndCacheCode() {
        when(smsTemplateService.getContentByBizCode("forget")).thenReturn("【%s】验证码 %s");

        try (MockedStatic<RedisUtil> redisMock = mockStatic(RedisUtil.class);
             MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_server_name")).thenReturn("AI相册");
            redisMock.when(() -> RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + "test@example.com")).thenReturn(false);

            VerifyCode result = service.sendMailCode("test@example.com", "forget");

            assertEquals("test@example.com", result.getPhone());
            verify(mailService).sendSimpleMail(eq("test@example.com"), eq("AI相册"), any(String.class));
            verify(iVerifyCodeService).save(any(VerifyCode.class));
        }
    }
}
