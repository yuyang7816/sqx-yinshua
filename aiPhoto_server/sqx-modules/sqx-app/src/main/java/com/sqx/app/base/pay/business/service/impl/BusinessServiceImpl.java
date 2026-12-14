package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.base.pay.business.service.BusinessService;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.wallet.wallet.service.UserWalletBizService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 支付前业务校验
 */
@Service
public class BusinessServiceImpl implements BusinessService {

    @Resource
    private PhotoOrderPayService photoOrderPayService;
    @Resource
    private UserWalletBizService userWalletBizService;

    @Override
    public void process(BusinessParam param) {
        if (Objects.equals(BusinessType.WALLET.getCode(), param.getBusinessType())) {
            userWalletBizService.validateRechargeBeforePay(param);
            return;
        }
        photoOrderPayService.validateBeforePay(param);
    }
}
