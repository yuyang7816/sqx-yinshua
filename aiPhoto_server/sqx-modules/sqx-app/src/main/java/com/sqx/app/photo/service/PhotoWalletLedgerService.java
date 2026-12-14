package com.sqx.app.photo.service;

import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 相册业务钱包流水
 */
@Slf4j
@Service
public class PhotoWalletLedgerService {

    @Resource
    private IUserWalletTransactionService userWalletTransactionService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;

    public void recordBalancePay(Long userId, PhotoOrder order) {
        if (userId == null || order == null || order.getPayAmount() == null) {
            return;
        }
        saveTransaction(userId, order.getPayAmount(), 2, 2, order.getId(), resolveBizType(order.getOrderType()),
                "余额支付-" + StringUtils.defaultIfBlank(order.getTitle(), "订单"),
                "订单号：" + order.getOrderNo());
    }

    public void recordVipPurchase(Long userId, PhotoOrder order) {
        if (userId == null || order == null || order.getPayAmount() == null) {
            return;
        }
        saveTransaction(userId, order.getPayAmount(), 2, 2, order.getId(), 1,
                "会员购买-" + StringUtils.defaultIfBlank(order.getTitle(), "VIP"),
                "订单号：" + order.getOrderNo() + "，支付方式：" + StringUtils.defaultIfBlank(order.getPayChannel(), "-"));
    }

    public void recordRefund(Long userId, PhotoOrder order, BigDecimal amount) {
        if (userId == null || order == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        saveTransaction(userId, amount, 3, 1, order.getId(), 5,
                "订单退款-" + StringUtils.defaultIfBlank(order.getTitle(), "订单"),
                "订单号：" + order.getOrderNo());
    }

    private Integer resolveBizType(String orderType) {
        if ("vip".equals(orderType)) {
            return 1;
        }
        return 2;
    }

    private void saveTransaction(Long userId, BigDecimal amount, int transactionType, int direction,
                               Long bizId, int bizType, String title, String description) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(amount);
        transaction.setTransactionType(transactionType);
        transaction.setDirection(direction);
        transaction.setBizId(bizId);
        transaction.setBizType(bizType);
        transaction.setStatus(2);
        transaction.setTitle(title);
        transaction.setDescription(description);
        try {
            userWalletTransactionService.save(transaction);
            notifyWalletTransaction(userId, transaction);
        } catch (Exception e) {
            log.warn("保存钱包流水失败 userId={} bizId={}", userId, bizId, e);
        }
    }

    private void notifyWalletTransaction(Long userId, UserWalletTransaction transaction) {
        if (userId == null || transaction == null) {
            return;
        }
        if (Objects.equals(transaction.getBizType(), 5)) {
            return;
        }
        String amountText = transaction.getAmount() == null ? "-" :
                "¥" + transaction.getAmount().stripTrailingZeros().toPlainString();
        String title = StringUtils.defaultIfBlank(transaction.getTitle(), "钱包动账");
        String content = StringUtils.defaultIfBlank(transaction.getDescription(), title + " " + amountText);
        photoUserNotifyService.notifyWalletChange(userId, title, content, "/package/user/payment-records");
    }
}
