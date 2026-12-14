package com.sqx.app.base.auth.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.auth.domain.bo.DecryptPhoneBo;
import com.sqx.app.base.auth.domain.bo.PhoneCodeLoginBO;
import com.sqx.app.base.auth.domain.bo.PhonePasswordLoginBO;
import com.sqx.app.base.auth.domain.bo.PhoneRegisterBO;
import com.sqx.app.base.auth.domain.bo.ResetPasswordBO;
import com.sqx.app.base.auth.domain.bo.WxJsRegisterBo;
import com.sqx.app.base.auth.domain.bo.WxMpRegisterBo;
import com.sqx.app.base.auth.domain.vo.LoginVO;
import com.sqx.app.base.auth.domain.vo.PlatformAuthConfigVo;
import com.sqx.app.base.auth.domain.vo.WxLoginVo;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.enums.UserStatus;
import com.sqx.app.base.utils.RequestUtil;
import com.sqx.app.base.utils.SysConfigUtil;
import com.sqx.app.base.utils.wx.WxJsLoginRes;
import com.sqx.app.base.utils.wx.WxMpOAuthRes;
import com.sqx.app.base.utils.wx.WxUserPhone;
import com.sqx.app.base.utils.wx.WxUtil;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.service.PhotoInviteService;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.Md5Utils;
import com.sqx.common.shiro.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class AppAuthServiceImplTest {

    @Mock
    private IUserService iUserService;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private VerifyCodeService verifyCodeService;
    @Mock
    private WxUtil wxUtil;
    @Mock
    private IUserWalletService iUserWalletService;
    @Mock
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Mock
    private PhotoInviteService photoInviteService;
    @Mock
    private AiphotoAppProperties aiphotoAppProperties;

    @InjectMocks
    private AppAuthServiceImpl service;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setUserId(1L);
        user.setPhone("13800000000");
        user.setUserName("测试用户");
        user.setPassword(Md5Utils.md5s("123456"));
        user.setStatus(UserStatus.ENABLE.getCode());
        user.setMaOpenId("ma-open");
        user.setMpOpenId("mp-open");
    }

    private void mockJwt() {
        when(jwtUtil.generateToken(any())).thenReturn("token-abc");
        when(jwtUtil.getExpire()).thenReturn(7200L);
    }

    @Test
    void phonePasswordLogin_shouldRejectUnregisteredPhone() {
        PhonePasswordLoginBO bo = new PhonePasswordLoginBO();
        bo.setPhoneNo("13800000000");
        bo.setPassword("123456");
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(null);

        BizException ex = assertThrows(BizException.class, () -> service.phonePasswordLogin(bo));
        assertEquals(AppError.PHONE_NOT_REGISTER.getCode(), ex.getErrorCode().getCode());
    }

    @Test
    void phonePasswordLogin_shouldRejectAbnormalAccount() {
        PhonePasswordLoginBO bo = new PhonePasswordLoginBO();
        bo.setPhoneNo("13800000000");
        bo.setPassword("123456");
        user.setStatus(0);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(user);

        BizException ex = assertThrows(BizException.class, () -> service.phonePasswordLogin(bo));
        assertEquals(AppError.ACCOUNT_ABNORMAL.getCode(), ex.getErrorCode().getCode());
    }

    @Test
    void phonePasswordLogin_shouldRejectWrongPassword() {
        PhonePasswordLoginBO bo = new PhonePasswordLoginBO();
        bo.setPhoneNo("13800000000");
        bo.setPassword("wrong");
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(user);

        BizException ex = assertThrows(BizException.class, () -> service.phonePasswordLogin(bo));
        assertEquals(AppError.PHONE_OR_PASSWORD_ERROR.getCode(), ex.getErrorCode().getCode());
    }

    @Test
    void phonePasswordLogin_shouldReturnToken() {
        PhonePasswordLoginBO bo = new PhonePasswordLoginBO();
        bo.setPhoneNo("13800000000");
        bo.setPassword("123456");
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(user);
        mockJwt();

        LoginVO vo = service.phonePasswordLogin(bo).getData();

        assertEquals("token-abc", vo.getToken());
        assertEquals(7200L, vo.getExpire());
    }

    @Test
    void phoneCodeLogin_shouldRejectInvalidVerifyCode() {
        PhoneCodeLoginBO bo = new PhoneCodeLoginBO();
        bo.setPhoneNo("13800000000");
        bo.setVerifyCode("000000");
        when(verifyCodeService.verify("13800000000", "000000")).thenReturn(false);

        BizException ex = assertThrows(BizException.class, () -> service.phoneCodeLogin(bo));
        assertEquals(AppError.VERIFY_CODE_ERROR.getCode(), ex.getErrorCode().getCode());
    }

    @Test
    void phoneCodeLogin_shouldRegisterWhenPhoneMissing() {
        PhoneCodeLoginBO bo = new PhoneCodeLoginBO();
        bo.setPhoneNo("13900000000");
        bo.setVerifyCode("123456");
        when(verifyCodeService.verify("13900000000", "123456")).thenReturn(true);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(null);
        mockUserSaveWithId(100L);
        mockJwt();

        LoginVO vo = service.phoneCodeLogin(bo).getData();

        assertEquals("token-abc", vo.getToken());
        verify(iUserWalletService).save(any());
        verify(iReferralUserCommissionService).save(any());
        verify(photoInviteService).grantRegisterReward(100L);
    }

    @Test
    void phoneCodeLogin_shouldRejectAbnormalExistingUser() {
        PhoneCodeLoginBO bo = new PhoneCodeLoginBO();
        bo.setPhoneNo("13800000000");
        bo.setVerifyCode("123456");
        user.setStatus(0);
        when(verifyCodeService.verify("13800000000", "123456")).thenReturn(true);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(user);

        assertThrows(BizException.class, () -> service.phoneCodeLogin(bo));
    }

    @Test
    void phoneRegister_shouldCreateUserWithInvite() {
        PhoneRegisterBO bo = new PhoneRegisterBO();
        bo.setPhoneNo("13900000000");
        bo.setCode("123456");
        bo.setPassword("123456");
        bo.setUsername("新用户");
        bo.setInviteCode("INVITE1");
        when(verifyCodeService.verify("13900000000", "123456")).thenReturn(true);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(null);
        mockUserSaveWithId(101L);
        mockJwt();

        LoginVO vo = service.phoneRegister(bo).getData();

        assertNotNull(vo.getToken());
        verify(photoInviteService).handleInviteRegister(any(UserEntity.class), any());
    }

    @Test
    void phoneRegister_shouldRejectRegisteredPhone() {
        PhoneRegisterBO bo = new PhoneRegisterBO();
        bo.setPhoneNo("13800000000");
        bo.setCode("123456");
        when(verifyCodeService.verify("13800000000", "123456")).thenReturn(true);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(user);

        BizException ex = assertThrows(BizException.class, () -> service.phoneRegister(bo));
        assertEquals(AppError.PHONE_REGISTERED.getCode(), ex.getErrorCode().getCode());
    }

    @Test
    void resetPassword_shouldValidateVerifyCodeAndPhone() {
        ResetPasswordBO bo = new ResetPasswordBO();
        bo.setPhone("13800000000");
        bo.setCode("000000");
        bo.setPassword("newPass");
        when(verifyCodeService.verify("13800000000", "000000")).thenReturn(false);

        assertThrows(BizException.class, () -> service.resetPassword(bo));

        bo.setCode("123456");
        when(verifyCodeService.verify("13800000000", "123456")).thenReturn(true);
        when(iUserService.exists(any(QueryWrapper.class))).thenReturn(false);
        assertThrows(BizException.class, () -> service.resetPassword(bo));
    }

    @Test
    void resetPassword_shouldUpdatePassword() {
        ResetPasswordBO bo = new ResetPasswordBO();
        bo.setPhone("13800000000");
        bo.setCode("123456");
        bo.setPassword("newPass");
        when(verifyCodeService.verify("13800000000", "123456")).thenReturn(true);
        when(iUserService.exists(any(QueryWrapper.class))).thenReturn(true);

        service.resetPassword(bo);

        verify(iUserService).update(any(UserEntity.class), any());
    }

    @Test
    void wxLogin_shouldReturnUnboundWhenPhoneMissing() {
        WxJsLoginRes loginRes = new WxJsLoginRes();
        loginRes.setOpenid("wx-open");
        loginRes.setSessionKey("session-key");
        when(wxUtil.wxJsLogin("app-id", "secret", "code")).thenReturn(loginRes);
        when(iUserService.getByOpenId("wx-open")).thenReturn(null);

        try (MockedStatic<SysConfigUtil> configMock = mockStatic(SysConfigUtil.class)) {
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_WECHAT_JSAPI_APPID))
                    .thenReturn("app-id");
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_WECHAT_JSAPI_SECRET))
                    .thenReturn("secret");

            WxLoginVo vo = service.wxLogin("code").getData();

            assertFalse(vo.getBindPhone());
            assertEquals("wx-open", vo.getOpenid());
        }
    }

    @Test
    void wxLogin_shouldReturnLoginWhenPhoneBound() {
        WxJsLoginRes loginRes = new WxJsLoginRes();
        loginRes.setOpenid("ma-open");
        when(wxUtil.wxJsLogin("app-id", "secret", "code")).thenReturn(loginRes);
        when(iUserService.getByOpenId("ma-open")).thenReturn(user);

        try (MockedStatic<SysConfigUtil> configMock = mockStatic(SysConfigUtil.class)) {
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_WECHAT_JSAPI_APPID))
                    .thenReturn("app-id");
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_WECHAT_JSAPI_SECRET))
                    .thenReturn("secret");
            mockJwt();

            WxLoginVo vo = service.wxLogin("code").getData();

            assertTrue(vo.getBindPhone());
            assertEquals("token-abc", vo.getLoginVO().getToken());
        }
    }

    @Test
    void wxMpLogin_shouldBuildOAuthLoginVo() {
        WxMpOAuthRes oauthRes = new WxMpOAuthRes();
        oauthRes.setOpenid("mp-open");
        oauthRes.setUnionid("union-1");
        when(wxUtil.wxMpOAuth("mp-app", "mp-secret", "code")).thenReturn(oauthRes);
        when(iUserService.getByMpOpenId("mp-open")).thenReturn(user);

        try (MockedStatic<SysConfigUtil> configMock = mockStatic(SysConfigUtil.class)) {
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_USER_MP_APPID))
                    .thenReturn("mp-app");
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_USER_MP_SECRET))
                    .thenReturn("mp-secret");
            mockJwt();

            WxLoginVo vo = service.wxMpLogin("code").getData();

            assertTrue(vo.getBindPhone());
            assertEquals("union-1", vo.getUnionid());
        }
    }

    @Test
    void wxAppLogin_shouldFallbackPayAppIdWhenConfigBlank() {
        WxMpOAuthRes oauthRes = new WxMpOAuthRes();
        oauthRes.setOpenid("app-open");
        when(wxUtil.wxMpOAuth("pay-app", "secret", "code")).thenReturn(oauthRes);
        when(iUserService.getByOpenId("app-open")).thenReturn(null);

        try (MockedStatic<SysConfigUtil> configMock = mockStatic(SysConfigUtil.class)) {
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_USER_APP_WX_APPID))
                    .thenReturn("");
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_USER_APP_WX_SECRET))
                    .thenReturn("secret");
            configMock.when(() -> SysConfigUtil.getConfigValue("pay_wx_app_id")).thenReturn("pay-app");

            WxLoginVo vo = service.wxAppLogin("code").getData();

            assertFalse(vo.getBindPhone());
            assertEquals("app-open", vo.getOpenid());
        }
    }

    @Test
    void wxMpRegister_shouldLoginExistingMpUserAndBindPhone() {
        WxMpRegisterBo bo = new WxMpRegisterBo();
        bo.setOpenId("mp-open");
        bo.setPhone("13900000001");
        user.setPhone(null);
        when(iUserService.getByMpOpenId("mp-open")).thenReturn(user);
        mockJwt();

        LoginVO vo = service.wxMpRegister(bo).getData();

        verify(iUserService).updateById(user);
        assertEquals("13900000001", user.getPhone());
        assertEquals("token-abc", vo.getToken());
    }

    @Test
    void wxMpRegister_shouldBindMpOpenIdForExistingPhoneUser() {
        WxMpRegisterBo bo = new WxMpRegisterBo();
        bo.setOpenId("mp-new");
        bo.setPhone("13800000000");
        user.setMpOpenId(null);
        when(iUserService.getByMpOpenId("mp-new")).thenReturn(null);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(user);
        mockJwt();

        service.wxMpRegister(bo);

        verify(iUserService).updateById(user);
        assertEquals("mp-new", user.getMpOpenId());
        verify(iUserService, never()).save(any(UserEntity.class));
    }

    @Test
    void wxMpRegister_shouldCreateNewUser() {
        WxMpRegisterBo bo = new WxMpRegisterBo();
        bo.setOpenId("mp-new");
        bo.setPhone("13900000002");
        bo.setUsername("公众号用户");
        when(iUserService.getByMpOpenId("mp-new")).thenReturn(null);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(null);
        mockUserSaveWithId(102L);
        mockJwt();

        LoginVO vo = service.wxMpRegister(bo).getData();

        assertEquals("token-abc", vo.getToken());
        verify(photoInviteService).handleInviteRegister(any(UserEntity.class), any());
    }

    @Test
    void wxJsRegister_shouldUpdatePhoneForExistingOpenId() {
        WxJsRegisterBo bo = new WxJsRegisterBo();
        bo.setOpenId("ma-open");
        bo.setPhone("13900000003");
        user.setPhone(null);
        when(iUserService.getByOpenId("ma-open")).thenReturn(user);
        mockJwt();

        service.wxJsRegister(bo);

        verify(iUserService).updateById(user);
        assertEquals("13900000003", user.getPhone());
    }

    @Test
    void wxJsRegister_shouldBindOpenIdForExistingPhoneUser() {
        WxJsRegisterBo bo = new WxJsRegisterBo();
        bo.setOpenId("ma-new");
        bo.setPhone("13800000000");
        user.setMaOpenId(null);
        when(iUserService.getByOpenId("ma-new")).thenReturn(null);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(user);
        mockJwt();

        service.wxJsRegister(bo);

        verify(iUserService).updateById(user);
        assertEquals("ma-new", user.getMaOpenId());
    }

    @Test
    void wxJsRegister_shouldCreateNewUser() {
        WxJsRegisterBo bo = new WxJsRegisterBo();
        bo.setOpenId("ma-new");
        bo.setPhone("13900000004");
        bo.setUsername("小程序用户");
        when(iUserService.getByOpenId("ma-new")).thenReturn(null);
        when(iUserService.getOne(any(QueryWrapper.class))).thenReturn(null);
        mockUserSaveWithId(103L);
        mockJwt();

        LoginVO vo = service.wxJsRegister(bo).getData();

        assertEquals("token-abc", vo.getToken());
        verify(photoInviteService).handleInviteRegister(any(UserEntity.class), any());
    }

    @Test
    void platformAuthConfig_shouldExposeAppIdsAndFlags() {
        when(aiphotoAppProperties.isBalancePayEnabled()).thenReturn(true);
        when(aiphotoAppProperties.isUserWalletEnabled()).thenReturn(false);
        when(aiphotoAppProperties.isMpLoginEnabled()).thenReturn(true);

        try (MockedStatic<SysConfigUtil> configMock = mockStatic(SysConfigUtil.class)) {
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_WECHAT_JSAPI_APPID, ""))
                    .thenReturn("ma-app");
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_USER_MP_APPID, ""))
                    .thenReturn("mp-app");
            configMock.when(() -> SysConfigUtil.getConfigValue(SysConfigConstant.Sys.SYS_USER_APP_WX_APPID, ""))
                    .thenReturn("");
            configMock.when(() -> SysConfigUtil.getConfigValue("pay_wx_app_id", ""))
                    .thenReturn("pay-app");

            PlatformAuthConfigVo vo = service.platformAuthConfig().getData();

            assertEquals("ma-app", vo.getMaAppId());
            assertEquals("mp-app", vo.getMpAppId());
            assertEquals("pay-app", vo.getAppWxAppId());
            assertTrue(vo.getBalancePayEnabled());
            assertFalse(vo.getUserWalletEnabled());
            assertTrue(vo.getMpLoginEnabled());
        }
    }

    @Test
    void decryptPhone_shouldReturnParsedJson() {
        DecryptPhoneBo bo = new DecryptPhoneBo();
        bo.setDecryptData("cipher");
        bo.setKey("key");
        bo.setIv("iv");
        when(wxUtil.decryptS5("cipher", "key", "iv")).thenReturn("{\"phoneNumber\":\"13800000000\"}");

        JSONObject json = (JSONObject) service.decryptPhone(bo).getData();

        assertEquals("13800000000", json.getString("phoneNumber"));
    }

    @Test
    void getWxUserPhoneNumber_shouldDelegateToWxUtil() {
        WxUserPhone phone = new WxUserPhone();
        phone.setPhoneNumber("13800000000");

        try (MockedStatic<RequestUtil> requestMock = mockStatic(RequestUtil.class)) {
            requestMock.when(RequestUtil::getClientType).thenReturn("1");
            when(wxUtil.getUserPhoneNumber("code", "open-id", "1")).thenReturn(phone);

            WxUserPhone result = service.getWxUserPhoneNumber("code", "open-id");

            assertEquals("13800000000", result.getPhoneNumber());
        }
    }

    private void mockUserSaveWithId(Long userId) {
        doAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            entity.setUserId(userId);
            return true;
        }).when(iUserService).save(any(UserEntity.class));
    }
}
