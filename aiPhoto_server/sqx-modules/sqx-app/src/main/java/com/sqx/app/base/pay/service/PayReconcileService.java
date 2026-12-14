package com.sqx.app.base.pay.service;

import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.domain.WalletRechargeExtra;
import com.sqx.app.wallet.wallet.service.UserWalletBizService;
import com.sqx.common.pay.channel.ali.AliPay;
import com.sqx.common.pay.channel.wechat.WechatPay;
import com.sqx.common.pay.constants.PayConstant;
import com.sqx.common.pay.domain.PayTradeQueryResult;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 支付结果补单：回调丢失时主动向渠道查单并落库
 */
@Slf4j
@Service
public class PayReconcileService {

    @Resource
    private AliPay aliPay;
    @Resource
    private WechatPay wechatPay;
    @Resource
    private PhotoOrderPayService photoOrderPayService;
    @Resource
    private UserWalletBizService userWalletBizService;

    public boolean reconcileOrder(PhotoOrder order) {
        if (order == null || !PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            return false;
        }
        String channel = normalizeChannel(order.getPayChannel());
        if (StringUtils.isNotBlank(channel)) {
            return reconcileOrderByChannel(order.getOrderNo(), channel, order.getPayAppId());
        }
        if (reconcileOrderByChannel(order.getOrderNo(), PayChannel.ALI.getValue(), null)) {
            return true;
        }
        return reconcileOrderByChannel(order.getOrderNo(), PayChannel.WX.getValue(), order.getPayAppId());
    }

    public boolean reconcileRecharge(UserWalletTransaction transaction) {
        if (transaction == null || !Objects.equals(transaction.getStatus(), 1)) {
            return false;
        }
        String orderNo = resolveRechargeOrderNo(transaction);
        if (StringUtils.isBlank(orderNo)) {
            return false;
        }
        if (reconcileRechargeByChannel(orderNo, PayChannel.ALI.getValue())) {
            return true;
        }
        return reconcileRechargeByChannel(orderNo, PayChannel.WX.getValue());
    }

    private boolean reconcileOrderByChannel(String orderNo, String channel, String payAppId) {
        PayTradeQueryResult queryResult = queryChannelTrade(channel, orderNo, payAppId);
        if (queryResult == null || !queryResult.isPaid()) {
            return false;
        }
        photoOrderPayService.applyPaySuccess(orderNo, channel, queryResult.getTradeNo());
        log.info("订单补单成功 orderNo={} channel={}", orderNo, channel);
        return true;
    }

    private boolean reconcileRechargeByChannel(String orderNo, String channel) {
        PayTradeQueryResult queryResult = queryChannelTrade(channel, orderNo, null);
        if (queryResult == null || !queryResult.isPaid()) {
            return false;
        }
        userWalletBizService.applyRechargeSuccess(orderNo, channel, queryResult.getTradeNo());
        log.info("充值补单成功 orderNo={} channel={}", orderNo, channel);
        return true;
    }

    private PayTradeQueryResult queryChannelTrade(String channel, String orderNo, String payAppId) {
        try {
            if (Objects.equals(PayChannel.ALI.getValue(), channel)) {
                return aliPay.queryTrade(orderNo);
            }
            if (Objects.equals(PayChannel.WX.getValue(), channel)) {
                return queryWechatTrade(orderNo, payAppId);
            }
        } catch (Exception e) {
            log.warn("支付查单失败 orderNo={} channel={}", orderNo, channel, e);
        }
        return null;
    }

    private PayTradeQueryResult queryWechatTrade(String orderNo, String payAppId) throws Exception {
        List<String> appIds = resolveWxAppIds(payAppId);
        Exception lastError = null;
        for (String appId : appIds) {
            if (StringUtils.isBlank(appId)) {
                continue;
            }
            try {
                return wechatPay.queryOrder(appId, orderNo);
            } catch (Exception e) {
                lastError = e;
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        return null;
    }

    private List<String> resolveWxAppIds(String payAppId) {
        if (StringUtils.isNotBlank(payAppId)) {
            return Arrays.asList(payAppId);
        }
        return Arrays.asList(
                ConfigUtil.getConfigValueOrDefault(PayConstant.Wx.User.MA_APP_ID),
                ConfigUtil.getConfigValueOrDefault("pay_wx_h5_app_id"),
                ConfigUtil.getConfigValueOrDefault("pay_wx_app_id"),
                ConfigUtil.getConfigValueOrDefault("sys_wechat_jsapi_appid")
        );
    }

    private String resolveRechargeOrderNo(UserWalletTransaction transaction) {
        return WalletRechargeExtra.parse(transaction.getExtraData()).getOrderNo();
    }

    private String normalizeChannel(String payChannel) {
        if (StringUtils.isBlank(payChannel)) {
            return null;
        }
        if (Objects.equals("alipay", payChannel) || Objects.equals(PayChannel.ALI.getValue(), payChannel)) {
            return PayChannel.ALI.getValue();
        }
        if (Objects.equals("wechat", payChannel) || Objects.equals(PayChannel.WX.getValue(), payChannel)) {
            return PayChannel.WX.getValue();
        }
        return null;
    }
}
