package com.sqx.app.photo.service;

import com.sqx.app.base.utils.RequestUtil;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.domain.bo.PhotoOrderPayBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.redis.utils.ConfigUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoOrderLaunchPayServiceTest {

    @Mock
    private IPayService iPayService;
    @Mock
    private IUserService userService;
    @Mock
    private PhotoOrderPayService photoOrderPayService;
    @Mock
    private AiphotoAppProperties aiphotoAppProperties;

    @InjectMocks
    private PhotoOrderLaunchPayService service;

    @Test
    void launchPay_shouldRejectMpAccountWechatWhenMpLoginDisabled() {
        PhotoOrder order = buildOrder();
        PhotoOrderPayBo bo = new PhotoOrderPayBo();
        bo.setPayChannel("wechat");
        bo.setPlatform("mp-account");
        org.mockito.Mockito.doThrow(new BizException("微信公众号支付未开启"))
                .when(aiphotoAppProperties)
                .ensurePayChannelSupported("wechat", "mp-account");

        assertThrows(BizException.class, () -> service.launchPay(1L, order, bo));
    }

    @Test
    void launchPay_shouldPersistMetaAndReturnPayload() throws Exception {
        PhotoOrder order = buildOrder();
        PhotoOrderPayBo bo = new PhotoOrderPayBo();
        bo.setPayChannel("alipay");
        bo.setPlatform("h5");
        bo.setRedirectUri("https://h5.example.com/result");

        try (MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class);
             MockedStatic<RequestUtil> requestMock = mockStatic(RequestUtil.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_h5_domain")).thenReturn("https://api.example.com");
            requestMock.when(RequestUtil::getClientType).thenReturn("1");
            doNothing().when(photoOrderPayService).validateBeforePay(any());
            when(iPayService.unifiedPay(any())).thenReturn("<form>pay</form>");

            String payload = service.launchPay(1L, order, bo);

            assertEquals("<form>pay</form>", payload);
            assertEquals("ali", order.getPayChannel());
            verify(photoOrderPayService).updatePayMeta(any(PhotoOrder.class));
        }
    }

    @Test
    void launchPay_shouldWrapPayFailure() throws Exception {
        PhotoOrder order = buildOrder();
        PhotoOrderPayBo bo = new PhotoOrderPayBo();
        bo.setPayChannel("alipay");
        bo.setPlatform("h5");

        try (MockedStatic<ConfigUtil> configMock = mockStatic(ConfigUtil.class);
             MockedStatic<RequestUtil> requestMock = mockStatic(RequestUtil.class)) {
            configMock.when(() -> ConfigUtil.getConfigValue("sys_h5_domain")).thenReturn("https://api.example.com");
            requestMock.when(RequestUtil::getClientType).thenReturn("1");
            doNothing().when(photoOrderPayService).validateBeforePay(any());
            when(iPayService.unifiedPay(any())).thenThrow(new RuntimeException("pay down"));

            assertThrows(BizException.class, () -> service.launchPay(1L, order, bo));
        }
    }

    private PhotoOrder buildOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setOrderNo("O001");
        order.setUserId(1L);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayAmount(new BigDecimal("19.90"));
        return order;
    }
}
