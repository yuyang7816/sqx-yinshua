package com.sqx.app.photo.service;

import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.service.IPayService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoOrderChannelRefundServiceTest {

    @Mock
    private IPayService iPayService;

    @InjectMocks
    private PhotoOrderChannelRefundService service;

    @Test
    void isOnlineChannel_shouldRecognizeWxAndAli() {
        assertTrue(service.isOnlineChannel(PayChannel.WX.getValue()));
        assertTrue(service.isOnlineChannel(PayChannel.ALI.getValue()));
        assertFalse(service.isOnlineChannel("balance"));
    }

    @Test
    void mapPayChannelText_shouldMapKnownChannels() {
        assertEquals("微信支付", service.mapPayChannelText(PayChannel.WX.getValue()));
        assertEquals("支付宝", service.mapPayChannelText(PayChannel.ALI.getValue()));
        assertEquals("余额支付", service.mapPayChannelText("balance"));
        assertEquals("免费", service.mapPayChannelText("free"));
        assertEquals("custom", service.mapPayChannelText("custom"));
        assertEquals("-", service.mapPayChannelText(null));
    }

    @Test
    void refund_shouldRejectNullOrder() {
        assertThrows(BizException.class, () -> service.refund(null, BigDecimal.ONE, "退款"));
    }

    @Test
    void refundByChannel_shouldReturnEmptyWhenAmountNotPositive() {
        assertEquals("", service.refundByChannel("O001", PayChannel.ALI.getValue(), null,
                BigDecimal.TEN, BigDecimal.ZERO, "退款"));
    }

    @Test
    void refundByChannel_shouldRejectUnsupportedChannel() {
        assertThrows(BizException.class, () -> service.refundByChannel(
                "O001", "balance", null, BigDecimal.TEN, BigDecimal.ONE, "退款"));
    }

    @Test
    void refundByChannel_shouldRefundAliOrder() throws Exception {
        when(iPayService.refund(any())).thenReturn("REF001");

        String result = service.refundByChannel("O001", PayChannel.ALI.getValue(), null,
                new BigDecimal("9.90"), new BigDecimal("9.90"), null);

        assertEquals("REF001", result);
        verify(iPayService).refund(any());
    }

    @Test
    void refundByChannel_shouldRefundWxOrderWithAppId() throws Exception {
        when(iPayService.refund(any())).thenReturn("REF002");

        PhotoOrder order = new PhotoOrder();
        order.setOrderNo("O002");
        order.setPayChannel(PayChannel.WX.getValue());
        order.setPayAppId("wx-app-id");
        order.setPayAmount(new BigDecimal("5.00"));

        String result = service.refund(order, new BigDecimal("5.00"), "退款");

        assertEquals("REF002", result);
    }

    @Test
    void refundByChannel_shouldWrapPayException() throws Exception {
        when(iPayService.refund(any())).thenThrow(new RuntimeException("渠道异常"));

        assertThrows(BizException.class, () -> service.refundByChannel(
                "O003", PayChannel.ALI.getValue(), null, BigDecimal.TEN, BigDecimal.ONE, "退款"));
    }
}
