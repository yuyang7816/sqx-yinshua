package com.sqx.app.base.pay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.pay.domain.bo.PayQueryStatusBo;
import com.sqx.app.base.pay.domain.vo.PayQueryStatusVo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayQueryServiceTest {

    @Mock
    private PhotoOrderPayService photoOrderPayService;
    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;
    @Mock
    private PayReconcileService payReconcileService;

    @InjectMocks
    private PayQueryService service;

    @Test
    void queryStatus_shouldRequireLogin() {
        PayQueryStatusBo bo = new PayQueryStatusBo();
        bo.setBizType("order");
        assertThrows(BizException.class, () -> service.queryStatus(null, bo));
    }

    @Test
    void queryStatus_shouldRejectUnknownBizType() {
        PayQueryStatusBo bo = new PayQueryStatusBo();
        bo.setBizType("unknown");
        assertThrows(BizException.class, () -> service.queryStatus(1L, bo));
    }

    @Test
    void queryStatus_shouldReturnPaidOrder() {
        PhotoOrder order = buildOrder("paid", PhotoOrderStatusEnum.DOING.getCode());
        when(photoOrderPayService.getByOrderNo("O001")).thenReturn(order);
        when(photoOrderChannelRefundService.mapPayChannelText("ali")).thenReturn("支付宝");

        PayQueryStatusBo bo = new PayQueryStatusBo();
        bo.setBizType("order");
        bo.setOrderNo("O001");
        PayQueryStatusVo vo = service.queryStatus(1L, bo);

        assertEquals("paid", vo.getStatus());
        assertEquals("支付成功", vo.getStatusText());
    }

    @Test
    void queryStatus_shouldReconcilePendingOrder() {
        PhotoOrder pending = buildOrder(null, PhotoOrderStatusEnum.PENDING_PAY.getCode());
        PhotoOrder paid = buildOrder("paid", PhotoOrderStatusEnum.DOING.getCode());
        when(photoOrderPayService.getById(10L)).thenReturn(pending, paid);
        when(photoOrderChannelRefundService.mapPayChannelText("ali")).thenReturn("支付宝");
        when(payReconcileService.reconcileOrder(pending)).thenReturn(true);

        PayQueryStatusBo bo = new PayQueryStatusBo();
        bo.setBizType("order");
        bo.setOrderId(10L);
        PayQueryStatusVo vo = service.queryStatus(1L, bo);

        assertEquals("paid", vo.getStatus());
        verify(payReconcileService).reconcileOrder(pending);
    }

    @Test
    void queryStatus_shouldReturnRechargePending() {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setId(1L);
        transaction.setUserId(1L);
        transaction.setAmount(new BigDecimal("20.00"));
        transaction.setStatus(1);
        transaction.setTitle("余额充值");
        transaction.setExtraData("{\"orderNo\":\"R001\",\"payChannel\":\"ali\"}");
        when(iUserWalletTransactionService.getOne(any(LambdaQueryWrapper.class))).thenReturn(transaction);
        when(photoOrderChannelRefundService.mapPayChannelText("ali")).thenReturn("支付宝");
        when(payReconcileService.reconcileRecharge(transaction)).thenReturn(false);

        PayQueryStatusBo bo = new PayQueryStatusBo();
        bo.setBizType("recharge");
        bo.setOrderNo("R001");
        PayQueryStatusVo vo = service.queryStatus(1L, bo);

        assertEquals("pending", vo.getStatus());
        assertEquals("待支付", vo.getStatusText());
    }

    @Test
    void queryStatus_shouldRejectRechargeWithoutOrderNo() {
        PayQueryStatusBo bo = new PayQueryStatusBo();
        bo.setBizType("recharge");
        assertThrows(BizException.class, () -> service.queryStatus(1L, bo));
    }

    @Test
    void queryStatus_shouldRejectOrderWithoutIdentifier() {
        PayQueryStatusBo bo = new PayQueryStatusBo();
        bo.setBizType("order");
        assertThrows(BizException.class, () -> service.queryStatus(1L, bo));
    }

    private PhotoOrder buildOrder(String payStatus, String orderStatus) {
        PhotoOrder order = new PhotoOrder();
        order.setId(10L);
        order.setUserId(1L);
        order.setOrderNo("O001");
        order.setTitle("冲印订单");
        order.setPayAmount(new BigDecimal("19.90"));
        order.setPayStatus(payStatus);
        order.setOrderStatus(orderStatus);
        order.setPayChannel("ali");
        return order;
    }
}
