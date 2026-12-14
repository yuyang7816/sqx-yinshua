package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.db.service.IPhotoRepairRecordService;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.entity.PhotoRepairRecord;
import com.sqx.app.photo.enums.PrintMakingStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 相册订单支付处理
 */
@Service
public class PhotoOrderPayService {

    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private IVipPlanService vipPlanService;
    @Resource
    private IUserService userService;
    @Resource
    private IPhotoRepairRecordService photoRepairRecordService;
    @Resource
    private PhotoWalletLedgerService photoWalletLedgerService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;

    public PhotoOrder getByOrderNo(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            return null;
        }
        return photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderNo, orderNo)
                .last("limit 1"));
    }

    public PhotoOrder getById(Long orderId) {
        if (orderId == null) {
            return null;
        }
        return photoOrderService.getById(orderId);
    }

    public void updatePayMeta(PhotoOrder order) {
        if (order == null || order.getId() == null) {
            return;
        }
        photoOrderService.updateById(order);
    }

    public void validateBeforePay(BusinessParam param) {
        if (StringUtils.isBlank(param.getOrderNo())) {
            throw new BizException("订单编号不能为空");
        }
        PhotoOrder order = getByOrderNo(param.getOrderNo());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            throw new BizException("订单状态不可支付");
        }
        if (param.getUserId() != null && !Objects.equals(order.getUserId(), param.getUserId())) {
            throw new BizException("无权支付该订单");
        }
        if (param.getAmount() != null && order.getPayAmount().compareTo(param.getAmount()) != 0) {
            throw new BizException("订单金额不匹配");
        }
        BusinessType businessType = BusinessType.fromCode(param.getBusinessType());
        if (!Objects.equals(businessType.getCode(), order.getOrderType())) {
            throw new BizException("业务类型与订单不匹配");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyPaySuccess(String orderNo, String payChannel, String tradeNo) {
        PhotoOrder order = getByOrderNo(orderNo);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            return;
        }
        applyPaySuccess(order, payChannel, tradeNo);
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyPaySuccess(PhotoOrder order, String payChannel, String tradeNo) {
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            return;
        }
        order.setPayChannel(StringUtils.defaultIfBlank(payChannel, order.getPayChannel()));
        order.setPayStatus("paid");
        order.setPayTime(LocalDateTime.now());
        if (StringUtils.isNotBlank(tradeNo)) {
            order.setPayTradeNo(tradeNo);
            order.setRemark(appendRemark(order.getRemark(), "支付流水:" + tradeNo));
        }
        if (PhotoOrderTypeEnum.REPAIR.getCode().equals(order.getOrderType())) {
            order.setOrderStatus(PhotoOrderStatusEnum.DONE.getCode());
        } else if (PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            order.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
            order.setLogisticsStatus(PrintMakingStatusEnum.PENDING_MAKE.getCode());
            grantPrintSaveBenefit(order);
        } else if (PhotoOrderTypeEnum.VIP.getCode().equals(order.getOrderType())) {
            order.setOrderStatus(PhotoOrderStatusEnum.COMPLETED.getCode());
            activateVip(order);
        } else {
            order.setOrderStatus(PhotoOrderStatusEnum.PAID.getCode());
        }
        photoOrderService.updateById(order);
        if (PhotoOrderTypeEnum.VIP.getCode().equals(order.getOrderType())) {
            photoWalletLedgerService.recordVipPurchase(order.getUserId(), order);
        }
        photoUserNotifyService.notifyOrderPaid(order);
    }

    private void grantPrintSaveBenefit(PhotoOrder order) {
        if (order.getRepairRecordId() == null) {
            return;
        }
        String remark = order.getRemark();
        if (StringUtils.isNotBlank(remark) && remark.contains("含数字保存")) {
            PhotoRepairRecord record = photoRepairRecordService.getById(order.getRepairRecordId());
            if (record == null || Objects.equals(record.getSavedFlag(), 1)) {
                return;
            }
            record.setSavedFlag(1);
            record.setSavedAt(LocalDateTime.now());
            record.setRecordStatus("saved");
            photoRepairRecordService.updateById(record);
        }
    }

    private void activateVip(PhotoOrder order) {
        if (order.getVipPlanId() == null) {
            return;
        }
        VipPlan plan = vipPlanService.getById(order.getVipPlanId());
        UserEntity user = userService.getById(order.getUserId());
        if (user == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime base = user.getVipExpireTime();
        if (base == null || base.isBefore(now)) {
            base = now;
        }
        int months = plan != null && plan.getMonth() != null && plan.getMonth() > 0 ? plan.getMonth() : 1;
        user.setVipExpireTime(base.plusMonths(months));
        user.setIsVip(1);
        user.setUserType(2);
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
