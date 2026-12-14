package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.wallet.wallet.service.UserWalletBizService;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayNotifyBusinessServiceImplTest {

    @Mock
    private PhotoOrderPayService photoOrderPayService;
    @Mock
    private UserWalletBizService userWalletBizService;

    @InjectMocks
    private PayNotifyBusinessServiceImpl service;

    @Test
    void onPaymentSuccess_shouldApplyOrderPaySuccess() {
        PhotoOrder order = new PhotoOrder();
        when(photoOrderPayService.getByOrderNo("O001")).thenReturn(order);

        service.onPaymentSuccess("ali", "O001", "ALI001");

        verify(photoOrderPayService).applyPaySuccess("O001", "ali", "ALI001");
    }

    @Test
    void onPaymentSuccess_shouldFallbackToRecharge() {
        when(photoOrderPayService.getByOrderNo("R001")).thenReturn(null);

        service.onPaymentSuccess("ali", "R001", "ALI002");

        verify(userWalletBizService).applyRechargeSuccess("R001", "ali", "ALI002");
    }

    @Test
    void onPaymentSuccess_shouldIgnoreRechargeFailure() {
        when(photoOrderPayService.getByOrderNo("R002")).thenReturn(null);
        org.mockito.Mockito.doThrow(new BizException("充值单不存在"))
                .when(userWalletBizService).applyRechargeSuccess("R002", "wx", "WX001");

        service.onPaymentSuccess("wx", "R002", "WX001");
    }

    @Test
    void onPaymentFailed_shouldNotThrow() {
        service.onPaymentFailed("ali", "O002", null);
    }
}
