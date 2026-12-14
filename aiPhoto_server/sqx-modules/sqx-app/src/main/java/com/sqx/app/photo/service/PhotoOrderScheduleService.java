package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.base.utils.SysConfigUtil;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务
 */
@Slf4j
@Service
public class PhotoOrderScheduleService {

    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;

    public void closeExpiredPendingOrders() {
        int hours = SysConfigUtil.getIntConfigValue(SysConfigConstant.Aiphoto.ORDER_PAY_EXPIRE_HOURS, 24);
        if (hours <= 0) {
            return;
        }
        LocalDateTime expireBefore = LocalDateTime.now().minusHours(hours);
        List<PhotoOrder> orders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.PENDING_PAY.getCode())
                .lt(PhotoOrder::getCreateTime, expireBefore));
        for (PhotoOrder order : orders) {
            order.setOrderStatus(PhotoOrderStatusEnum.CANCELED.getCode());
            order.setCancelTime(LocalDateTime.now());
            photoOrderService.updateById(order);
            photoUserNotifyService.notifyOrderCanceled(order);
        }
        if (!orders.isEmpty()) {
            log.info("自动关闭超时待支付订单 {} 笔", orders.size());
        }
    }

    public void autoConfirmReceiveShippedOrders() {
        int days = SysConfigUtil.getIntConfigValue(SysConfigConstant.Aiphoto.ORDER_AUTO_RECEIVE_DAYS, 7);
        if (days <= 0) {
            return;
        }
        LocalDateTime receiveBefore = LocalDateTime.now().minusDays(days);
        List<PhotoOrder> orders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.SHIPPED.getCode())
                .and(wrapper -> wrapper.lt(PhotoOrder::getShipTime, receiveBefore)
                        .or(w -> w.isNull(PhotoOrder::getShipTime).lt(PhotoOrder::getUpdateTime, receiveBefore))));
        for (PhotoOrder order : orders) {
            order.setOrderStatus(PhotoOrderStatusEnum.COMPLETED.getCode());
            order.setLogisticsStatus("received");
            order.setReceiveTime(LocalDateTime.now());
            photoOrderService.updateById(order);
        }
        if (!orders.isEmpty()) {
            log.info("自动确认收货冲印订单 {} 笔", orders.size());
        }
    }
}
