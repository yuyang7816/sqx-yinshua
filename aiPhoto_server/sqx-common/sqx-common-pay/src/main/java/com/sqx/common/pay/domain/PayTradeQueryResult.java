package com.sqx.common.pay.domain;

import lombok.Data;

/**
 * 渠道支付状态查询结果
 */
@Data
public class PayTradeQueryResult {

    private boolean paid;

    private String tradeNo;
}
