package com.sqx.app.wallet.wallet.service;

import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.enums.PayChannel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserWalletRechargeRefundServiceTest {

    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private IUserWalletService iUserWalletService;
    @Mock
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;

    @InjectMocks
    private UserWalletRechargeRefundService service;

    @Test
    void refundRecharge_shouldCompleteAliRefund() {
        UserWalletTransaction transaction = buildRechargeTransaction();
        when(iUserWalletTransactionService.getById(1L)).thenReturn(transaction);
        when(photoOrderChannelRefundService.isOnlineChannel(PayChannel.ALI.getValue())).thenReturn(true);
        when(iUserWalletService.decr(1L, new BigDecimal("10.00"))).thenReturn(1);
        when(photoOrderChannelRefundService.refundByChannel(
                eq("R001"), eq(PayChannel.ALI.getValue()), eq(null),
                eq(new BigDecimal("10.00")), eq(new BigDecimal("10.00")), eq("测试退款")))
                .thenReturn("REF001");
        when(photoOrderChannelRefundService.mapPayChannelText(PayChannel.ALI.getValue())).thenReturn("支付宝");

        service.refundRecharge(1L, "测试退款");

        verify(iUserWalletTransactionService).updateById(transaction);
        ArgumentCaptor<UserWalletTransaction> captor = ArgumentCaptor.forClass(UserWalletTransaction.class);
        verify(iUserWalletTransactionService).save(captor.capture());
        assertEquals(3, captor.getValue().getTransactionType());
        assertTrue(transaction.getDescription().contains("已原路退款"));
    }

    @Test
    void refundRecharge_shouldRejectWhenAlreadyRefunded() {
        UserWalletTransaction transaction = buildRechargeTransaction();
        transaction.setExtraData("{\"orderNo\":\"R001\",\"payChannel\":\"ali\",\"refunded\":true}");
        when(iUserWalletTransactionService.getById(1L)).thenReturn(transaction);

        assertThrows(BizException.class, () -> service.refundRecharge(1L, null));
    }

    @Test
    void refundRecharge_shouldRejectWhenBalanceInsufficient() {
        UserWalletTransaction transaction = buildRechargeTransaction();
        when(iUserWalletTransactionService.getById(1L)).thenReturn(transaction);
        when(photoOrderChannelRefundService.isOnlineChannel(PayChannel.ALI.getValue())).thenReturn(true);
        when(iUserWalletService.decr(1L, new BigDecimal("10.00"))).thenReturn(0);

        assertThrows(BizException.class, () -> service.refundRecharge(1L, null));
    }

    @Test
    void canRefundRecharge_shouldResolveChannelFromDescription() {
        UserWalletTransaction transaction = buildRechargeTransaction();
        transaction.setExtraData(null);
        transaction.setDescription("充值单号：R002，支付方式：wx");
        when(photoOrderChannelRefundService.isOnlineChannel(PayChannel.WX.getValue())).thenReturn(true);

        assertTrue(service.canRefundRecharge(transaction));
    }

    @Test
    void canRefundRecharge_shouldReturnFalseForNonRecharge() {
        UserWalletTransaction transaction = buildRechargeTransaction();
        transaction.setTransactionType(2);

        assertFalse(service.canRefundRecharge(transaction));
    }

    private UserWalletTransaction buildRechargeTransaction() {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setId(1L);
        transaction.setUserId(1L);
        transaction.setAmount(new BigDecimal("10.00"));
        transaction.setTransactionType(1);
        transaction.setStatus(2);
        transaction.setDescription("充值单号：R001，支付方式：ali");
        transaction.setExtraData("{\"orderNo\":\"R001\",\"payChannel\":\"ali\"}");
        return transaction;
    }
}
