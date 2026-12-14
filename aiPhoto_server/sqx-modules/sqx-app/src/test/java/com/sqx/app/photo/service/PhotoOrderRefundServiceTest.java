package com.sqx.app.photo.service;

import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.enums.PayChannel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoOrderRefundServiceTest {

    @Mock
    private IPhotoOrderService photoOrderService;
    @Mock
    private IUserWalletService userWalletService;
    @Mock
    private PhotoWalletLedgerService photoWalletLedgerService;
    @Mock
    private PhotoUserNotifyService photoUserNotifyService;
    @Mock
    private IUserService userService;
    @Mock
    private IVipPlanService vipPlanService;
    @Mock
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;

    @InjectMocks
    private PhotoOrderRefundService service;

    @Test
    void refundOrder_shouldRefundAliOrder() {
        PhotoOrder order = buildPaidOrder(PayChannel.ALI.getValue());
        when(photoOrderService.getById(1L)).thenReturn(order);
        when(photoOrderChannelRefundService.isOnlineChannel(PayChannel.ALI.getValue())).thenReturn(true);
        when(photoOrderChannelRefundService.refund(order, new BigDecimal("19.90"), "用户申请")).thenReturn("REF001");

        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        bo.setReason("用户申请");
        service.refundOrder(bo);

        assertEquals(PhotoOrderStatusEnum.REFUNDED.getCode(), order.getOrderStatus());
        assertEquals("refunded", order.getPayStatus());
        verify(photoOrderService).updateById(order);
        verify(photoUserNotifyService).notifyOrderRefunded(order);
    }

    @Test
    void refundOrder_shouldRefundToBalanceWhenRequested() {
        PhotoOrder order = buildPaidOrder("balance");
        when(photoOrderService.getById(1L)).thenReturn(order);

        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        bo.setRefundToBalance(true);
        service.refundOrder(bo);

        verify(userWalletService).incr(1L, new BigDecimal("19.90"));
        verify(photoWalletLedgerService).recordRefund(1L, order, new BigDecimal("19.90"));
        verify(photoOrderChannelRefundService, never()).refund(any(), any(), any());
    }

    @Test
    void refundOrder_shouldRollbackVipOnRefund() {
        PhotoOrder order = buildPaidOrder(PayChannel.WX.getValue());
        order.setOrderType(PhotoOrderTypeEnum.VIP.getCode());
        order.setVipPlanId(5L);
        UserEntity user = new UserEntity();
        user.setUserId(1L);
        user.setIsVip(1);
        user.setUserType(2);
        user.setVipExpireTime(LocalDateTime.now().plusMonths(2));
        VipPlan plan = new VipPlan();
        plan.setMonth(1);
        when(photoOrderService.getById(1L)).thenReturn(order);
        when(photoOrderChannelRefundService.isOnlineChannel(PayChannel.WX.getValue())).thenReturn(true);
        when(photoOrderChannelRefundService.refund(order, new BigDecimal("19.90"), null)).thenReturn("");
        when(userService.getById(1L)).thenReturn(user);
        when(vipPlanService.getById(5L)).thenReturn(plan);

        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        service.refundOrder(bo);

        verify(userService).updateById(user);
    }

    @Test
    void refundOrder_shouldRejectPendingPayOrder() {
        PhotoOrder order = buildPaidOrder(PayChannel.ALI.getValue());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        assertThrows(BizException.class, () -> service.refundOrder(bo));
    }

    @Test
    void refundOrder_shouldRejectShippedPrintOrder() {
        PhotoOrder order = buildPaidOrder(PayChannel.ALI.getValue());
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.SHIPPED.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        assertThrows(BizException.class, () -> service.refundOrder(bo));
    }

    @Test
    void refundOrder_shouldRejectUnknownChannelWithoutBalanceFallback() {
        PhotoOrder order = buildPaidOrder("unknown");
        when(photoOrderService.getById(1L)).thenReturn(order);
        when(photoOrderChannelRefundService.isOnlineChannel("unknown")).thenReturn(false);

        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        assertThrows(BizException.class, () -> service.refundOrder(bo));
    }

    @Test
    void refundOrder_shouldMarkZeroAmountAsRefunded() {
        PhotoOrder order = buildPaidOrder(PayChannel.ALI.getValue());
        order.setPayAmount(BigDecimal.ZERO);
        when(photoOrderService.getById(1L)).thenReturn(order);

        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        service.refundOrder(bo);

        assertEquals(PhotoOrderStatusEnum.REFUNDED.getCode(), order.getOrderStatus());
        verify(photoOrderChannelRefundService, never()).refund(any(), any(), any());
    }

    private PhotoOrder buildPaidOrder(String payChannel) {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.DONE.getCode());
        order.setPayStatus("paid");
        order.setPayChannel(payChannel);
        order.setPayAmount(new BigDecimal("19.90"));
        return order;
    }
}
