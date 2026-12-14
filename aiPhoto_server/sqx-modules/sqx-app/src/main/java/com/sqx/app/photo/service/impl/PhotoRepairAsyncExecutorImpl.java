package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.enums.RepairTaskStatusEnum;
import com.sqx.app.photo.service.PhotoRepairAsyncExecutor;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.app.utils.WeatherAiService;
import com.sqx.common.core.utils.GenUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 修复任务异步执行器实现
 */
@Slf4j
@Service
public class PhotoRepairAsyncExecutorImpl implements PhotoRepairAsyncExecutor {

    @Resource
    private IPhotoRepairTaskService photoRepairTaskService;
    @Resource
    private IPhotoRepairRecordService photoRepairRecordService;
    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private IPhotoServiceProductService photoServiceProductService;
    @Resource
    private IUserService userService;
    @Resource
    private IPhotoInviteRewardService photoInviteRewardService;
    @Resource
    private WeatherAiService weatherAiService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;

    @Override
    @Async("asyncServiceExecutor")
    public void processRepairAsync(Long taskId, String prompt) {
        PhotoRepairTask task = loadTaskWithRetry(taskId);
        if (task == null) {
            log.error("修复任务不存在或读取超时 taskId={}", taskId);
            markTaskFailed(taskId, "任务初始化失败，请重新上传");
            return;
        }
        try {
            log.info("开始异步修复任务 taskId={}", taskId);
            updateProgress(taskId, 35);
            String resultUrl = weatherAiService.repairPhotoImage(task.getOriginUrl(), prompt);
            if (weatherAiService.isTempAiImageUrl(resultUrl)) {
                log.warn("修复完成，结果为豆包临时链接（服务端无法转存OSS） taskId={} url={}", taskId, resultUrl);
            } else {
                resultUrl = weatherAiService.ensureOssResultUrl(resultUrl);
            }
            updateProgress(taskId, 88);

            task.setResultUrl(resultUrl);
            task.setProgress(100);
            task.setStatus(RepairTaskStatusEnum.SUCCESS.getCode());
            task.setFinishTime(LocalDateTime.now());
            photoRepairTaskService.updateById(task);

            PhotoRepairRecord record = photoRepairRecordService.getOne(new LambdaQueryWrapper<PhotoRepairRecord>()
                    .eq(PhotoRepairRecord::getTaskId, taskId).last("limit 1"));
            if (record != null) {
                record.setResultUrl(resultUrl);
                record.setThumbUrl(resultUrl);
                photoRepairRecordService.updateById(record);
            }
            createPendingRepairOrder(task, record);
            log.info("修复任务完成 taskId={}", taskId);
        } catch (Exception e) {
            log.error("修复任务处理失败 taskId={}", taskId, e);
            markTaskFailed(taskId, buildFailReason(e));
        }
    }

    private String buildFailReason(Exception e) {
        String message = e.getMessage();
        if (StringUtils.isBlank(message)) {
            return "修复失败，请稍后重试";
        }
        if (message.contains("byteimg.com") || message.contains("Seedream") || message.contains("doubao_image_model")) {
            return StringUtils.left(message, 500);
        }
        return StringUtils.left(message, 500);
    }

    private PhotoRepairTask loadTaskWithRetry(Long taskId) {
        for (int i = 0; i < 5; i++) {
            PhotoRepairTask task = photoRepairTaskService.getById(taskId);
            if (task != null) {
                return task;
            }
            try {
                Thread.sleep(200L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }

    private void markTaskFailed(Long taskId, String failReason) {
        PhotoRepairTask task = photoRepairTaskService.getById(taskId);
        PhotoRepairTask update = new PhotoRepairTask();
        update.setId(taskId);
        update.setStatus(RepairTaskStatusEnum.FAILED.getCode());
        update.setFailReason(failReason);
        update.setFinishTime(LocalDateTime.now());
        photoRepairTaskService.updateById(update);
        if (task != null && task.getUserId() != null) {
            PhotoRepairRecord record = photoRepairRecordService.getOne(new LambdaQueryWrapper<PhotoRepairRecord>()
                    .eq(PhotoRepairRecord::getTaskId, taskId).last("limit 1"));
            photoUserNotifyService.notifyRepairFailed(task.getUserId(),
                    record != null ? record.getId() : null, failReason);
        }
    }

    private void updateProgress(Long taskId, int progress) {
        PhotoRepairTask update = new PhotoRepairTask();
        update.setId(taskId);
        update.setProgress(progress);
        photoRepairTaskService.updateById(update);
    }

    private void createPendingRepairOrder(PhotoRepairTask task, PhotoRepairRecord record) {
        if (record == null || task.getUserId() == null) {
            return;
        }
        UserEntity user = userService.getById(task.getUserId());
        if (isVipActive(user)) {
            return;
        }
        if (hasRewardTimes(task.getUserId())) {
            return;
        }
        if (isFirstRepairOrder(task.getUserId())) {
            return;
        }
        long exists = photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getRepairRecordId, record.getId())
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode()));
        if (exists > 0) {
            return;
        }
        PhotoServiceProduct service = photoServiceProductService.getById(task.getServiceId());
        PhotoOrder order = new PhotoOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(task.getUserId());
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        order.setBizId(record.getId());
        order.setRepairRecordId(record.getId());
        order.setServiceId(task.getServiceId());
        order.setTitle((service != null ? service.getServiceName() : "修复") + "服务订单");
        BigDecimal amount = service != null ? service.getPrice() : new BigDecimal("9.90");
        order.setAmount(amount);
        order.setPayAmount(amount);
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayStatus("unpaid");
        photoOrderService.save(order);
    }

    private boolean isVipActive(UserEntity user) {
        if (user == null || !Objects.equals(user.getIsVip(), 1)) {
            return false;
        }
        return user.getVipExpireTime() == null || user.getVipExpireTime().isAfter(LocalDateTime.now());
    }

    private boolean hasRewardTimes(Long userId) {
        PhotoInviteReward reward = photoInviteRewardService.getOne(new LambdaQueryWrapper<PhotoInviteReward>()
                .eq(PhotoInviteReward::getUserId, userId).last("limit 1"));
        return reward != null && reward.getRewardTimes() != null && reward.getRewardTimes() > 0;
    }

    private boolean isFirstRepairOrder(Long userId) {
        return photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getUserId, userId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())) == 0;
    }
}
