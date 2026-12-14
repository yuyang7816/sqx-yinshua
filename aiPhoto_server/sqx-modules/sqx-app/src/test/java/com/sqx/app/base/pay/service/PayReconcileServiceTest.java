package com.sqx.app.base.pay.service;

import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.service.UserWalletBizService;
import com.sqx.common.pay.channel.ali.AliPay;
import com.sqx.common.pay.channel.wechat.WechatPay;
import com.sqx.common.pay.domain.PayTradeQueryResult;
import com.sqx.common.pay.enums.PayChannel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayReconcileServiceTest {

    @Mock
    private AliPay aliPay;
    @Mock
    private WechatPay wechatPay;
    @Mock
    private PhotoOrderPayService photoOrderPayService;
    @Mock
    private UserWalletBizService userWalletBizService;

    @InjectMocks
    private PayReconcileService service;

    @Test
    void reconcileOrder_shouldApplyAliPaySuccess() throws Exception {
        PhotoOrder order = buildPendingOrder("ali");
        PayTradeQueryResult queryResult = new PayTradeQueryResult();
        queryResult.setPaid(true);
        queryResult.setTradeNo("ALI001");
        when(aliPay.queryTrade("O001")).thenReturn(queryResult);

        assertTrue(service.reconcileOrder(order));

        verify(photoOrderPayService).applyPaySuccess("O001", PayChannel.ALI.getValue(), "ALI001");
    }

    @Test
    void reconcileOrder_shouldReturnFalseWhenNotPending() {
        PhotoOrder order = buildPendingOrder("ali");
        order.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
        assertFalse(service.reconcileOrder(order));
    }

    @Test
    void reconcileOrder_shouldTryWxWhenChannelUnknown() throws Exception {
        PhotoOrder order = buildPendingOrder(null);
        PayTradeQueryResult unpaid = new PayTradeQueryResult();
        unpaid.setPaid(false);
        PayTradeQueryResult paid = new PayTradeQueryResult();
        paid.setPaid(true);
        paid.setTradeNo("WX001");
        when(aliPay.queryTrade("O001")).thenReturn(unpaid);
        when(wechatPay.queryOrder("wx-app", "O001")).thenReturn(paid);

        order.setPayAppId("wx-app");
        assertTrue(service.reconcileOrder(order));

        verify(photoOrderPayService).applyPaySuccess(eq("O001"), eq(PayChannel.WX.getValue()), eq("WX001"));
    }

    @Test
    void reconcileRecharge_shouldApplySuccess() throws Exception {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setStatus(1);
        transaction.setExtraData("{\"orderNo\":\"R001\"}");
        PayTradeQueryResult paid = new PayTradeQueryResult();
        paid.setPaid(true);
        paid.setTradeNo("ALI002");
        when(aliPay.queryTrade("R001")).thenReturn(paid);

        assertTrue(service.reconcileRecharge(transaction));

        verify(userWalletBizService).applyRechargeSuccess("R001", PayChannel.ALI.getValue(), "ALI002");
    }

    @Test
    void reconcileRecharge_shouldReturnFalseWhenCompleted() {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setStatus(2);
        assertFalse(service.reconcileRecharge(transaction));
    }

    private PhotoOrder buildPendingOrder(String payChannel) {
        PhotoOrder order = new PhotoOrder();
        order.setOrderNo("O001");
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayChannel(payChannel);
        return order;
    }
}
