package com.sqx.app.photo.service;

import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.pay.constants.PayConstant;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 订单支付渠道退款
 */
@Slf4j
@Service
public class PhotoOrderChannelRefundService {

    @Resource
    private IPayService iPayService;

    public boolean isOnlineChannel(String payChannel) {
        return Objects.equals(PayChannel.WX.getValue(), payChannel)
                || Objects.equals(PayChannel.ALI.getValue(), payChannel);
    }

    public String refund(PhotoOrder order, BigDecimal refundAmount, String reason) {
        if (order == null) {
            throw new BizException("订单不存在");
        }
        return refundByChannel(order.getOrderNo(), order.getPayChannel(), order.getPayAppId(),
                order.getPayAmount(), refundAmount, reason);
    }

    public String refundByChannel(String orderNo, String payChannel, String payAppId,
                                  BigDecimal totalAmount, BigDecimal refundAmount, String reason) {
        payChannel = StringUtils.trimToEmpty(payChannel);
        if (!isOnlineChannel(payChannel)) {
            throw new BizException("当前支付方式不支持原路退款");
        }
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return "";
        }
        RefundRequest request = new RefundRequest();
        request.setChannel(payChannel);
        request.setOrderNo(orderNo);
        request.setRefundNo(GenUtil.genRefundNo());
        request.setAmount(totalAmount);
        request.setRefundAmount(refundAmount);
        request.setReason(StringUtils.defaultIfBlank(reason, "退款"));
        if (Objects.equals(PayChannel.WX.getValue(), payChannel)) {
            request.setAppId(resolveWxAppId(payAppId));
        }
        try {
            return iPayService.refund(request);
        } catch (Exception e) {
            log.error("原路退款失败 orderNo={} channel={}", orderNo, payChannel, e);
            throw new BizException("原路退款失败：" + StringUtils.defaultIfBlank(e.getMessage(), "请稍后重试"));
        }
    }

    public String mapPayChannelText(String payChannel) {
        if (Objects.equals(PayChannel.WX.getValue(), payChannel)) {
            return "微信支付";
        }
        if (Objects.equals(PayChannel.ALI.getValue(), payChannel)) {
            return "支付宝";
        }
        if (Objects.equals("balance", payChannel)) {
            return "余额支付";
        }
        if (Objects.equals("free", payChannel)) {
            return "免费";
        }
        return StringUtils.defaultIfBlank(payChannel, "-");
    }

    private String resolveWxAppId(PhotoOrder order) {
        return resolveWxAppId(order.getPayAppId());
    }

    private String resolveWxAppId(String payAppId) {
        if (StringUtils.isNotBlank(payAppId)) {
            return payAppId;
        }
        for (String configKey : new String[]{
                PayConstant.Wx.User.MA_APP_ID,
                "sys_wechat_jsapi_appid",
                "pay_wx_h5_app_id",
                "pay_wx_app_id"
        }) {
            String appId = ConfigUtil.getConfigValueOrDefault(configKey);
            if (StringUtils.isNotBlank(appId)) {
                return appId;
            }
        }
        throw new BizException("未找到微信支付AppId，无法原路退款");
    }
}
