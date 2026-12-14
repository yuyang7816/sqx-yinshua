package com.sqx.app.photo.service;

import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.enums.ClientEnum;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.service.PayNotifyUrlHelper;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.utils.RequestUtil;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.domain.bo.PhotoOrderPayBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.constants.PayConstant;
import com.sqx.common.pay.domain.UnifiedPayRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayTradeType;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 相册订单第三方支付拉起
 */
@Slf4j
@Service
public class PhotoOrderLaunchPayService {

    private static final String NOTIFY_URL = BaseConstant.PAY_NOTIFY_URL;

    @Resource
    private IPayService iPayService;
    @Resource
    private IUserService userService;
    @Resource
    private PhotoOrderPayService photoOrderPayService;
    @Resource
    private AiphotoAppProperties aiphotoAppProperties;

    public String launchPay(Long userId, PhotoOrder order, PhotoOrderPayBo bo) {
        aiphotoAppProperties.ensurePayChannelSupported(bo.getPayChannel(), bo.getPlatform());
        photoOrderPayService.validateBeforePay(buildBusinessParam(userId, order, bo));
        UnifiedPayRequest request = buildUnifiedPayRequest(userId, order, bo);
        persistPayMeta(order, request, bo.getPayChannel());
        log.info("拉起相册订单支付 orderNo={} channel={} tradeType={} notifyUrl={}",
                request.getOrderNo(), request.getChannel(), request.getTradeType(), request.getNotifyUrl());
        try {
            return iPayService.unifiedPay(request);
        } catch (Exception e) {
            throw new BizException("拉起支付失败");
        }
    }

    private void persistPayMeta(PhotoOrder order, UnifiedPayRequest request, String payChannel) {
        if (order == null || order.getId() == null) {
            return;
        }
        PhotoOrder update = new PhotoOrder();
        update.setId(order.getId());
        update.setPayChannel(mapPayChannel(payChannel));
        if (Objects.equals(PayChannel.WX.getValue(), request.getChannel()) && StringUtils.isNotBlank(request.getAppId())) {
            update.setPayAppId(request.getAppId());
        }
        photoOrderPayService.updatePayMeta(update);
        order.setPayChannel(update.getPayChannel());
        if (StringUtils.isNotBlank(update.getPayAppId())) {
            order.setPayAppId(update.getPayAppId());
        }
    }

    private BusinessParam buildBusinessParam(Long userId, PhotoOrder order, PhotoOrderPayBo bo) {
        BusinessParam param = new BusinessParam();
        param.setOrderNo(order.getOrderNo());
        param.setUserId(userId);
        param.setBusinessType(order.getOrderType());
        param.setTradeType(resolveTradeType(bo.getPayChannel(), bo.getPlatform()));
        param.setRedirectUri(StringUtils.defaultIfBlank(bo.getRedirectUri(), "/"));
        param.setAmount(order.getPayAmount());
        param.setChannel(mapPayChannel(bo.getPayChannel()));
        param.setOpenId(resolveOpenId(userId, bo.getPayChannel(), bo.getPlatform()));
        return param;
    }

    private UnifiedPayRequest buildUnifiedPayRequest(Long userId, PhotoOrder order, PhotoOrderPayBo bo) {
        BusinessParam param = buildBusinessParam(userId, order, bo);
        String clientType = RequestUtil.getClientType();
        ClientEnum client = ClientEnum.fromCode(StringUtils.defaultIfBlank(clientType, ClientEnum.USER.getCode()));
        PayChannel payChannel = PayChannel.fromCode(param.getChannel());
        BusinessType businessType = BusinessType.fromCode(param.getBusinessType());
        return UnifiedPayRequest.builder()
                .orderNo(param.getOrderNo())
                .tradeType(param.getTradeType())
                .amount(param.getAmount())
                .channel(param.getChannel())
                .returnUrl(param.getRedirectUri())
                .clientIp("127.0.0.1")
                .openId(param.getOpenId())
                .notifyUrl(PayNotifyUrlHelper.build(client.getDomain(), String.format(NOTIFY_URL, payChannel.getValue())))
                .subject(businessType.getDesc())
                .appId(getWxAppId(param.getTradeType()))
                .build();
    }

    private String mapPayChannel(String payChannel) {
        if (Objects.equals("wechat", payChannel)) {
            return PayChannel.WX.getValue();
        }
        if (Objects.equals("alipay", payChannel)) {
            return PayChannel.ALI.getValue();
        }
        throw new BizException("不支持的支付渠道");
    }

    private String resolveTradeType(String payChannel, String platform) {
        if (Objects.equals("alipay", payChannel)) {
            return Objects.equals("app", platform) ? PayTradeType.APP.getCode() : PayTradeType.H5.getCode();
        }
        if (Objects.equals("mp", platform)) {
            return PayTradeType.JSAPI.getCode();
        }
        if (Objects.equals("mp-account", platform)) {
            return PayTradeType.JSAPI.getCode();
        }
        if (Objects.equals("app", platform)) {
            return PayTradeType.APP.getCode();
        }
        return PayTradeType.H5.getCode();
    }

    private String resolveOpenId(Long userId, String payChannel, String platform) {
        if (!Objects.equals("wechat", payChannel) || userId == null) {
            return null;
        }
        UserEntity user = userService.getById(userId);
        if (user == null) {
            return null;
        }
        if (Objects.equals("mp-account", platform)) {
            return user.getMpOpenId();
        }
        return user.getMaOpenId();
    }

    private String getWxAppId(String tradeType) {
        if (Objects.equals(tradeType, PayTradeType.JSAPI.getCode())) {
            return ConfigUtil.getConfigValue(PayConstant.Wx.User.MA_APP_ID);
        }
        if (Objects.equals(tradeType, PayTradeType.H5.getCode())) {
            return ConfigUtil.getConfigValue("pay_wx_h5_app_id");
        }
        if (Objects.equals(tradeType, PayTradeType.APP.getCode())) {
            return ConfigUtil.getConfigValue("pay_wx_app_id");
        }
        throw new BizException("不支持的交易类型");
    }
}
