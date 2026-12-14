package com.sqx.app.wallet.wallet.domain;

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;

/**
 * 钱包充值扩展字段
 */
public class WalletRechargeExtra {

    private String orderNo;
    private String businessType;
    private String payChannel;
    private String payAppId;
    private String payTradeNo;
    private Boolean refunded;

    public static WalletRechargeExtra parse(String extraData) {
        WalletRechargeExtra extra = new WalletRechargeExtra();
        if (StringUtils.isBlank(extraData)) {
            return extra;
        }
        try {
            JSONObject json = JSONObject.parseObject(extraData);
            if (json == null) {
                return extra;
            }
            extra.orderNo = json.getString("orderNo");
            extra.businessType = json.getString("businessType");
            extra.payChannel = json.getString("payChannel");
            extra.payAppId = json.getString("payAppId");
            extra.payTradeNo = json.getString("payTradeNo");
            extra.refunded = json.getBoolean("refunded");
        } catch (Exception ignored) {
            // ignore malformed extra data
        }
        return extra;
    }

    public String toJson() {
        JSONObject json = new JSONObject();
        if (StringUtils.isNotBlank(orderNo)) {
            json.put("orderNo", orderNo);
        }
        if (StringUtils.isNotBlank(businessType)) {
            json.put("businessType", businessType);
        }
        if (StringUtils.isNotBlank(payChannel)) {
            json.put("payChannel", payChannel);
        }
        if (StringUtils.isNotBlank(payAppId)) {
            json.put("payAppId", payAppId);
        }
        if (StringUtils.isNotBlank(payTradeNo)) {
            json.put("payTradeNo", payTradeNo);
        }
        if (refunded != null && refunded) {
            json.put("refunded", refunded);
        }
        return json.toJSONString();
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getPayChannel() {
        return payChannel;
    }

    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }

    public String getPayAppId() {
        return payAppId;
    }

    public void setPayAppId(String payAppId) {
        this.payAppId = payAppId;
    }

    public String getPayTradeNo() {
        return payTradeNo;
    }

    public void setPayTradeNo(String payTradeNo) {
        this.payTradeNo = payTradeNo;
    }

    public Boolean getRefunded() {
        return refunded;
    }

    public void setRefunded(Boolean refunded) {
        this.refunded = refunded;
    }
}
