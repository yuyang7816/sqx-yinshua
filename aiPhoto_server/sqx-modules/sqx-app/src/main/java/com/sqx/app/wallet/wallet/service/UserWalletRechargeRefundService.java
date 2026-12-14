package com.sqx.app.wallet.wallet.service;

import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.WalletRechargeExtra;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.enums.PayChannel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

@Slf4j
@Service
public class UserWalletRechargeRefundService {

    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;

    @Transactional(rollbackFor = Exception.class)
    public void refundRecharge(Long transactionId, String reason) {
        UserWalletTransaction transaction = iUserWalletTransactionService.getById(transactionId);
        if (transaction == null) {
            throw new BizException("充值记录不存在");
        }
        if (!Objects.equals(transaction.getTransactionType(), 1)) {
            throw new BizException("仅充值记录支持原路退款");
        }
        if (!Objects.equals(transaction.getStatus(), 2)) {
            throw new BizException("仅已完成的充值可退款");
        }
        WalletRechargeExtra extra = WalletRechargeExtra.parse(transaction.getExtraData());
        if (Boolean.TRUE.equals(extra.getRefunded())) {
            throw new BizException("该充值已退款");
        }
        String orderNo = StringUtils.defaultIfBlank(extra.getOrderNo(), extractOrderNo(transaction.getDescription()));
        if (StringUtils.isBlank(orderNo)) {
            throw new BizException("充值单号缺失，无法原路退款");
        }
        String payChannel = resolvePayChannel(transaction, extra);
        if (!photoOrderChannelRefundService.isOnlineChannel(payChannel)) {
            throw new BizException("该充值非微信/支付宝支付，不支持原路退款");
        }
        int rows = iUserWalletService.decr(transaction.getUserId(), transaction.getAmount());
        if (rows <= 0) {
            throw new BizException("用户钱包余额不足，无法退款");
        }
        photoOrderChannelRefundService.refundByChannel(
                orderNo,
                payChannel,
                extra.getPayAppId(),
                transaction.getAmount(),
                transaction.getAmount(),
                StringUtils.defaultIfBlank(reason, "充值原路退款")
        );
        extra.setRefunded(true);
        transaction.setExtraData(extra.toJson());
        transaction.setDescription(transaction.getDescription() + "，已原路退款");
        iUserWalletTransactionService.updateById(transaction);

        UserWalletTransaction refundTx = new UserWalletTransaction();
        refundTx.setUserId(transaction.getUserId());
        refundTx.setAmount(transaction.getAmount());
        refundTx.setTransactionType(3);
        refundTx.setDirection(2);
        refundTx.setBizType(5);
        refundTx.setStatus(2);
        refundTx.setTitle("充值退款");
        refundTx.setDescription("充值单号：" + orderNo + "，原路退回" + photoOrderChannelRefundService.mapPayChannelText(payChannel));
        refundTx.setExtraData(extra.toJson());
        iUserWalletTransactionService.save(refundTx);
    }

    public boolean canRefundRecharge(UserWalletTransaction transaction) {
        if (transaction == null) {
            return false;
        }
        if (!Objects.equals(transaction.getTransactionType(), 1) || !Objects.equals(transaction.getStatus(), 2)) {
            return false;
        }
        WalletRechargeExtra extra = WalletRechargeExtra.parse(transaction.getExtraData());
        if (Boolean.TRUE.equals(extra.getRefunded())) {
            return false;
        }
        return photoOrderChannelRefundService.isOnlineChannel(resolvePayChannel(transaction, extra));
    }

    private String resolvePayChannel(UserWalletTransaction transaction, WalletRechargeExtra extra) {
        if (StringUtils.isNotBlank(extra.getPayChannel())) {
            return extra.getPayChannel();
        }
        String description = StringUtils.defaultString(transaction.getDescription());
        if (description.contains("支付方式：wx")) {
            return PayChannel.WX.getValue();
        }
        if (description.contains("支付方式：ali")) {
            return PayChannel.ALI.getValue();
        }
        return "";
    }

    private String extractOrderNo(String description) {
        if (StringUtils.isBlank(description)) {
            return "";
        }
        String marker = "充值单号：";
        int index = description.indexOf(marker);
        if (index < 0) {
            return "";
        }
        String tail = description.substring(index + marker.length());
        int comma = tail.indexOf('，');
        return comma >= 0 ? tail.substring(0, comma).trim() : tail.trim();
    }
}
