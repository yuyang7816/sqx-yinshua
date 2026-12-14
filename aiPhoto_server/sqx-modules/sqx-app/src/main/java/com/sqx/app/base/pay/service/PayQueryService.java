package com.sqx.app.base.pay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.pay.domain.bo.PayQueryStatusBo;
import com.sqx.app.base.pay.domain.vo.PayQueryStatusVo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.domain.WalletRechargeExtra;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class PayQueryService {

    @Resource
    private PhotoOrderPayService photoOrderPayService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;
    @Resource
    private PayReconcileService payReconcileService;

    public PayQueryStatusVo queryStatus(Long userId, PayQueryStatusBo bo) {
        if (userId == null) {
            throw new BizException("请先登录");
        }
        String bizType = StringUtils.trimToEmpty(bo.getBizType());
        if (Objects.equals("order", bizType)) {
            return queryOrderStatus(userId, bo);
        }
        if (Objects.equals("recharge", bizType)) {
            return queryRechargeStatus(userId, bo);
        }
        throw new BizException("不支持的业务类型");
    }

    private PayQueryStatusVo queryOrderStatus(Long userId, PayQueryStatusBo bo) {
        PhotoOrder order = resolveOrder(bo);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权查询该订单");
        }
        PayQueryStatusVo vo = new PayQueryStatusVo();
        vo.setBizType("order");
        vo.setOrderNo(order.getOrderNo());
        vo.setAmount(order.getPayAmount());
        vo.setTitle(StringUtils.defaultIfBlank(order.getTitle(), "订单支付"));
        vo.setPayChannel(order.getPayChannel());
        vo.setPayChannelText(photoOrderChannelRefundService.mapPayChannelText(order.getPayChannel()));
        mapOrderPayStatus(order, vo);
        if ("pending".equals(vo.getStatus()) && payReconcileService.reconcileOrder(order)) {
            order = resolveOrder(bo);
            mapOrderPayStatus(order, vo);
            vo.setPayChannel(order.getPayChannel());
            vo.setPayChannelText(photoOrderChannelRefundService.mapPayChannelText(order.getPayChannel()));
        }
        return vo;
    }

    private PayQueryStatusVo queryRechargeStatus(Long userId, PayQueryStatusBo bo) {
        if (StringUtils.isBlank(bo.getOrderNo())) {
            throw new BizException("充值单号不能为空");
        }
        UserWalletTransaction transaction = iUserWalletTransactionService.getOne(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getTransactionType, 1)
                .like(UserWalletTransaction::getExtraData, bo.getOrderNo())
                .orderByDesc(UserWalletTransaction::getCreateTime)
                .last("limit 1"));
        if (transaction == null) {
            throw new BizException("充值单不存在");
        }
        if (!Objects.equals(transaction.getUserId(), userId)) {
            throw new BizException("无权查询该充值单");
        }
        PayQueryStatusVo vo = new PayQueryStatusVo();
        vo.setBizType("recharge");
        vo.setOrderNo(bo.getOrderNo());
        vo.setAmount(transaction.getAmount());
        vo.setTitle(StringUtils.defaultIfBlank(transaction.getTitle(), "余额充值"));
        mapRechargePayStatus(transaction, vo);
        if ("pending".equals(vo.getStatus()) && payReconcileService.reconcileRecharge(transaction)) {
            transaction = iUserWalletTransactionService.getById(transaction.getId());
            mapRechargePayStatus(transaction, vo);
        }
        return vo;
    }

    private PhotoOrder resolveOrder(PayQueryStatusBo bo) {
        if (bo.getOrderId() != null) {
            return photoOrderPayService.getById(bo.getOrderId());
        }
        if (StringUtils.isNotBlank(bo.getOrderNo())) {
            return photoOrderPayService.getByOrderNo(bo.getOrderNo());
        }
        throw new BizException("订单号或订单ID不能为空");
    }

    private void mapOrderPayStatus(PhotoOrder order, PayQueryStatusVo vo) {
        if ("refunded".equals(order.getPayStatus())) {
            vo.setStatus("refunded");
            vo.setStatusText("已退款");
            vo.setMessage("订单已退款");
            return;
        }
        if ("paid".equals(order.getPayStatus())) {
            vo.setStatus("paid");
            vo.setStatusText("支付成功");
            vo.setMessage("支付已完成");
            return;
        }
        if (PhotoOrderStatusEnum.CANCELED.getCode().equals(order.getOrderStatus())) {
            vo.setStatus("canceled");
            vo.setStatusText("已取消");
            vo.setMessage("订单已取消");
            return;
        }
        vo.setStatus("pending");
        vo.setStatusText("待支付");
        vo.setMessage("支付结果确认中，请稍候");
    }

    private void mapRechargePayStatus(UserWalletTransaction transaction, PayQueryStatusVo vo) {
        Integer status = transaction.getStatus();
        if (Objects.equals(status, 2)) {
            vo.setStatus("paid");
            vo.setStatusText("充值成功");
            vo.setMessage("充值已到账");
            vo.setPayChannel(resolveRechargePayChannel(transaction));
            vo.setPayChannelText(photoOrderChannelRefundService.mapPayChannelText(vo.getPayChannel()));
            return;
        }
        if (Objects.equals(status, 3)) {
            vo.setStatus("canceled");
            vo.setStatusText("已取消");
            vo.setMessage("充值已取消");
            return;
        }
        if (Objects.equals(status, 4)) {
            vo.setStatus("failed");
            vo.setStatusText("充值失败");
            vo.setMessage("充值失败，请重试");
            return;
        }
        vo.setStatus("pending");
        vo.setStatusText("待支付");
        vo.setMessage("支付结果确认中，请稍候");
        vo.setPayChannel(resolveRechargePayChannel(transaction));
        vo.setPayChannelText(photoOrderChannelRefundService.mapPayChannelText(vo.getPayChannel()));
    }

    private String resolveRechargePayChannel(UserWalletTransaction transaction) {
        return WalletRechargeExtra.parse(transaction.getExtraData()).getPayChannel();
    }
}
