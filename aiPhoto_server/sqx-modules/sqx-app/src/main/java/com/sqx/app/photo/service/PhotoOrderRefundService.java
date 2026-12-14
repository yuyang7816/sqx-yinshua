package com.sqx.app.photo.service;

import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * 订单退款
 */
@Service
public class PhotoOrderRefundService {

    private static final Set<String> REFUNDABLE_STATUS = new HashSet<>(Arrays.asList(
            PhotoOrderStatusEnum.PAID.getCode(),
            PhotoOrderStatusEnum.DOING.getCode(),
            PhotoOrderStatusEnum.SHIPPED.getCode(),
            PhotoOrderStatusEnum.COMPLETED.getCode(),
            PhotoOrderStatusEnum.DONE.getCode()
    ));

    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private IUserWalletService userWalletService;
    @Resource
    private PhotoWalletLedgerService photoWalletLedgerService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;
    @Resource
    private IUserService userService;
    @Resource
    private IVipPlanService vipPlanService;
    @Resource
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;

    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(PhotoOrderRefundBo bo) {
        PhotoOrder order = photoOrderService.getById(bo.getId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (PhotoOrderStatusEnum.REFUNDED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("订单已退款");
        }
        if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            throw new BizException("待支付订单请直接关闭");
        }
        if (PhotoOrderStatusEnum.CANCELED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("订单已取消");
        }
        if (!"paid".equals(order.getPayStatus())) {
            throw new BizException("仅已支付订单可退款");
        }
        if (!REFUNDABLE_STATUS.contains(order.getOrderStatus())) {
            throw new BizException("当前订单状态不可退款");
        }
        if (PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())
                && PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("已发货冲印订单请先联系用户拒收后再退款");
        }
        BigDecimal refundAmount = order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount();
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            applyRefundStatus(order, bo.getReason());
            return;
        }
        String payChannel = StringUtils.trimToEmpty(order.getPayChannel());
        boolean refundToBalance = Objects.equals("balance", payChannel)
                || Boolean.TRUE.equals(bo.getRefundToBalance());
        if (!refundToBalance && photoOrderChannelRefundService.isOnlineChannel(payChannel)) {
            String refundTradeNo = photoOrderChannelRefundService.refund(order, refundAmount, bo.getReason());
            if (StringUtils.isNotBlank(refundTradeNo)) {
                order.setRemark(appendRemark(order.getRemark(), "退款流水:" + refundTradeNo));
            }
        } else if (refundToBalance) {
            userWalletService.incr(order.getUserId(), refundAmount);
            photoWalletLedgerService.recordRefund(order.getUserId(), order, refundAmount);
        } else {
            throw new BizException("订单支付渠道未知，无法原路退款，请勾选退回钱包余额");
        }
        rollbackVipIfNeeded(order);
        applyRefundStatus(order, bo.getReason());
        photoUserNotifyService.notifyOrderRefunded(order);
    }

    private void applyRefundStatus(PhotoOrder order, String reason) {
        order.setOrderStatus(PhotoOrderStatusEnum.REFUNDED.getCode());
        order.setPayStatus("refunded");
        order.setRefundTime(LocalDateTime.now());
        if (StringUtils.isNotBlank(reason)) {
            order.setRemark(appendRemark(order.getRemark(), "退款原因:" + reason.trim()));
        }
        photoOrderService.updateById(order);
    }

    private void rollbackVipIfNeeded(PhotoOrder order) {
        if (!PhotoOrderTypeEnum.VIP.getCode().equals(order.getOrderType()) || order.getUserId() == null) {
            return;
        }
        UserEntity user = userService.getById(order.getUserId());
        if (user == null) {
            return;
        }
        VipPlan plan = order.getVipPlanId() != null ? vipPlanService.getById(order.getVipPlanId()) : null;
        int months = plan != null && plan.getMonth() != null && plan.getMonth() > 0 ? plan.getMonth() : 1;
        LocalDateTime expire = user.getVipExpireTime();
        if (expire != null) {
            expire = expire.minusMonths(months);
            user.setVipExpireTime(expire.isBefore(LocalDateTime.now()) ? LocalDateTime.now() : expire);
        }
        if (user.getVipExpireTime() == null || !user.getVipExpireTime().isAfter(LocalDateTime.now())) {
            user.setIsVip(0);
            user.setUserType(1);
        }
        userService.updateById(user);
    }

    private String appendRemark(String origin, String append) {
        if (StringUtils.isBlank(append)) {
            return origin;
        }
        if (StringUtils.isBlank(origin)) {
            return append;
        }
        return origin + " | " + append;
    }
}
