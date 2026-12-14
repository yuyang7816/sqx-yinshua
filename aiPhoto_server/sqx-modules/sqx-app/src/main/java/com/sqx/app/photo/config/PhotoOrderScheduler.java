package com.sqx.app.photo.config;

import com.sqx.app.photo.service.PhotoOrderScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 订单定时调度
 */
@Slf4j
@Component
public class PhotoOrderScheduler {

    @Resource
    private PhotoOrderScheduleService photoOrderScheduleService;

    @Scheduled(cron = "0 0 * * * ?")
    public void closeExpiredPendingOrders() {
        try {
            photoOrderScheduleService.closeExpiredPendingOrders();
        } catch (Exception e) {
            log.error("自动关闭超时待支付订单失败", e);
        }
    }

    @Scheduled(cron = "0 30 2 * * ?")
    public void autoConfirmReceiveShippedOrders() {
        try {
            photoOrderScheduleService.autoConfirmReceiveShippedOrders();
        } catch (Exception e) {
            log.error("自动确认收货失败", e);
        }
    }
}
