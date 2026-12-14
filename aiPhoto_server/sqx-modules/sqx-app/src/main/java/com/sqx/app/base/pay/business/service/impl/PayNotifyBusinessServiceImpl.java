package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.wallet.wallet.service.UserWalletBizService;
import com.sqx.common.pay.notify.IPayNotifyBusinessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 支付回调业务处理
 */
@Slf4j
@Service
public class PayNotifyBusinessServiceImpl implements IPayNotifyBusinessService {

    @Resource
    private PhotoOrderPayService photoOrderPayService;
    @Resource
    private UserWalletBizService userWalletBizService;

    @Override
    public void onPaymentSuccess(String channel, String outTradeNo, String tradeNo) {
        log.info("支付成功回调 channel={}, outTradeNo={}, tradeNo={}", channel, outTradeNo, tradeNo);
        if (photoOrderPayService.getByOrderNo(outTradeNo) != null) {
            photoOrderPayService.applyPaySuccess(outTradeNo, channel, tradeNo);
            return;
        }
        try {
            userWalletBizService.applyRechargeSuccess(outTradeNo, channel, tradeNo);
        } catch (Exception e) {
            log.warn("钱包充值回调处理失败 outTradeNo={}", outTradeNo, e);
        }
    }

    @Override
    public void onPaymentFailed(String channel, String outTradeNo, String tradeNo) {
        log.warn("支付失败回调 channel={}, outTradeNo={}, tradeNo={}", channel, outTradeNo, tradeNo);
    }
}
