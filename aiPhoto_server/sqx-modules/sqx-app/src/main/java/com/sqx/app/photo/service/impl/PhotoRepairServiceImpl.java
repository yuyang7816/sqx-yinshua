package com.sqx.app.photo.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.CreateRepairTaskBo;
import com.sqx.app.photo.domain.bo.RepairPersistResultBo;
import com.sqx.app.photo.domain.bo.RepairRecordPageBo;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.domain.vo.RepairRecordVo;
import com.sqx.app.photo.domain.vo.RepairTaskVo;
import com.sqx.app.photo.domain.vo.SaveOriginVo;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.enums.PrintMakingStatusEnum;
import com.sqx.app.photo.enums.RepairTaskStatusEnum;
import com.sqx.app.photo.service.PhotoRepairAsyncExecutor;
import com.sqx.app.photo.service.PhotoRepairService;
import com.sqx.app.utils.WeatherAiService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 修复业务服务实现
 */
@Slf4j
@Service
public class PhotoRepairServiceImpl implements PhotoRepairService {

    @Resource
    private IPhotoServiceProductService photoServiceProductService;
    @Resource
    private IPhotoRepairTaskService photoRepairTaskService;
    @Resource
    private IPhotoRepairRecordService photoRepairRecordService;
    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private IPhotoReviewService photoReviewService;
    @Resource
    private IPhotoInviteRewardService photoInviteRewardService;
    @Resource
    private IUserService userService;
    @Resource
    private PhotoRepairAsyncExecutor photoRepairAsyncExecutor;
    @Resource
    private WeatherAiService weatherAiService;
    @Resource
    private IPhotoPrintOrderItemService photoPrintOrderItemService;

    private static final List<String> ACTIVE_PRINT_ORDER_STATUS = Arrays.asList(
            PhotoOrderStatusEnum.PENDING_PAY.getCode(),
            PhotoOrderStatusEnum.DOING.getCode(),
            PhotoOrderStatusEnum.SHIPPED.getCode()
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RepairTaskVo createTask(Long userId, CreateRepairTaskBo bo) {
        PhotoServiceProduct service = resolveService(bo.getServiceId(), bo.getServiceCode());
        if (service == null || !Objects.equals(service.getStatus(), 1)) {
            throw new BizException("修复服务不存在或已下架");
        }

        PhotoRepairTask task = new PhotoRepairTask();
        task.setTaskNo(GenUtil.genOrderNo());
        task.setUserId(userId);
        task.setServiceId(service.getId());
        task.setSourceType(StringUtils.defaultIfBlank(bo.getSourceType(), "album"));
        task.setOriginUrl(bo.getOriginUrl());
        task.setProgress(12);
        task.setStatus(RepairTaskStatusEnum.PROCESSING.getCode());
        task.setEngineProvider("doubao");
        task.setSubmitTime(LocalDateTime.now());
        photoRepairTaskService.save(task);

        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setUserId(userId);
        record.setTaskId(task.getId());
        record.setServiceId(service.getId());
        record.setTitle(service.getServiceName() + "修复");
        record.setSourceType(task.getSourceType());
        record.setOriginUrl(bo.getOriginUrl());
        record.setThumbUrl(bo.getOriginUrl());
        record.setSavedFlag(0);
        record.setRecordStatus("normal");
        photoRepairRecordService.save(record);

        dispatchRepairTask(task.getId(), service.getAiPrompt());

        RepairTaskVo vo = buildTaskVo(task, record, service);
        vo.setNeedRepairOrder(true);
        return vo;
    }

    @Override
    public RepairTaskVo getTaskStatus(Long userId, Long taskId) {
        PhotoRepairTask task = photoRepairTaskService.getById(taskId);
        if (task == null) {
            throw new BizException("修复任务不存在");
        }
        if (userId != null && task.getUserId() != null && !Objects.equals(task.getUserId(), userId)) {
            throw new BizException("无权查看该任务");
        }
        PhotoRepairRecord record = photoRepairRecordService.getOne(new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(PhotoRepairRecord::getTaskId, taskId).last("limit 1"));
        PhotoServiceProduct service = photoServiceProductService.getById(task.getServiceId());
        return buildTaskVo(task, record, service);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void persistClientResult(Long userId, RepairPersistResultBo bo) {
        PhotoRepairTask task = photoRepairTaskService.getById(bo.getTaskId());
        if (task == null) {
            throw new BizException("修复任务不存在");
        }
        if (userId != null && task.getUserId() != null && !Objects.equals(task.getUserId(), userId)) {
            throw new BizException("无权操作该任务");
        }
        if (!RepairTaskStatusEnum.SUCCESS.getCode().equals(task.getStatus())) {
            throw new BizException("任务未完成，无法转存结果");
        }
        String resultUrl = StringUtils.trimToEmpty(bo.getResultUrl());
        if (weatherAiService.isTempAiImageUrl(resultUrl)) {
            throw new BizException("请上传 OSS 地址，不能使用临时图片链接");
        }
        if (!resultUrl.startsWith("http://") && !resultUrl.startsWith("https://")) {
            throw new BizException("结果图地址无效");
        }
        updatePersistedResultUrl(loadRepairRecord(task.getId()), resultUrl);
    }

    private PhotoRepairRecord loadRepairRecord(Long taskId) {
        PhotoRepairRecord record = photoRepairRecordService.getOne(new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(PhotoRepairRecord::getTaskId, taskId).last("limit 1"));
        if (record == null) {
            throw new BizException("修复记录不存在");
        }
        return record;
    }

    @Override
    public IPage<RepairRecordVo> recordPage(Long userId, RepairRecordPageBo bo) {
        Page<PhotoRepairRecord> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        List<Long> pendingPayRecordIds = resolvePendingPayRecordIds(userId);
        LambdaQueryWrapper<PhotoRepairRecord> wrapper = new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(userId != null, PhotoRepairRecord::getUserId, userId)
                .orderByDesc(PhotoRepairRecord::getCreateTime);
        applyRecordFilter(wrapper, userId, bo, pendingPayRecordIds);
        IPage<PhotoRepairRecord> dataPage = photoRepairRecordService.page(page, wrapper);
        if (dataPage.getRecords().isEmpty()) {
            return PageUtil.copyPage(dataPage, Collections.emptyList());
        }
        RecordVoContext context = buildRecordVoContext(dataPage.getRecords());
        List<RepairRecordVo> records = dataPage.getRecords().stream()
                .map(item -> toRecordVo(item, userId, context, false))
                .collect(Collectors.toList());
        return PageUtil.copyPage(dataPage, records);
    }

    @Override
    public RepairRecordVo recordInfo(Long userId, Long recordId) {
        PhotoRepairRecord record = photoRepairRecordService.getById(recordId);
        if (record == null) {
            throw new BizException("修复记录不存在");
        }
        if (userId != null && record.getUserId() != null && !Objects.equals(record.getUserId(), userId)) {
            throw new BizException("无权查看该记录");
        }
        return toRecordVo(record, userId, null, true);
    }

    @Override
    public void streamResultImage(Long recordId, HttpServletResponse response) throws IOException {
        PhotoRepairRecord record = photoRepairRecordService.getById(recordId);
        if (record == null || StringUtils.isBlank(record.getResultUrl())) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            byte[] content = weatherAiService.downloadResultImage(record.getResultUrl());
            String ossUrl = weatherAiService.tryPersistResultBytes(content, record.getResultUrl());
            if (!StringUtils.equals(ossUrl, record.getResultUrl())) {
                updatePersistedResultUrl(record, ossUrl);
            }
            response.setContentType("image/jpeg");
            response.setHeader("Cache-Control", "public, max-age=600");
            response.getOutputStream().write(content);
            response.flushBuffer();
        } catch (Exception e) {
            log.warn("代理输出修复结果失败 recordId={}", recordId, e);
            response.sendError(HttpServletResponse.SC_BAD_GATEWAY);
        }
    }

    private void refreshTempResultUrl(PhotoRepairRecord record) {
        if (record == null || StringUtils.isBlank(record.getResultUrl())) {
            return;
        }
        String ossUrl = weatherAiService.ensureOssResultUrl(record.getResultUrl());
        if (StringUtils.isBlank(ossUrl) || StringUtils.equals(ossUrl, record.getResultUrl())) {
            return;
        }
        updatePersistedResultUrl(record, ossUrl);
    }

    private void updatePersistedResultUrl(PhotoRepairRecord record, String ossUrl) {
        if (record == null) {
            return;
        }
        record.setResultUrl(ossUrl);
        record.setThumbUrl(ossUrl);
        photoRepairRecordService.updateById(record);
        if (record.getTaskId() != null) {
            PhotoRepairTask task = photoRepairTaskService.getById(record.getTaskId());
            if (task != null) {
                task.setResultUrl(ossUrl);
                photoRepairTaskService.updateById(task);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaveOriginVo saveOrigin(Long userId, Long recordId) {
        PhotoRepairRecord record = photoRepairRecordService.getById(recordId);
        if (record == null) {
            throw new BizException("修复记录不存在");
        }
        if (userId != null && record.getUserId() != null && !Objects.equals(record.getUserId(), userId)) {
            throw new BizException("无权操作该记录");
        }
        SaveOriginVo vo = new SaveOriginVo();
        if (Objects.equals(record.getSavedFlag(), 1)) {
            vo.setSaved(true);
            vo.setFree(true);
            vo.setMessage("该结果已保存");
            return vo;
        }
        UserEntity user = userId != null ? userService.getById(userId) : null;
        if (isVipActive(user)) {
            markSaved(record);
            vo.setSaved(true);
            vo.setFree(true);
            vo.setVipBenefit(true);
            vo.setMessage("会员免费保存成功");
            return vo;
        }
        PhotoInviteReward reward = userId != null ? photoInviteRewardService.getOne(new LambdaQueryWrapper<PhotoInviteReward>()
                .eq(PhotoInviteReward::getUserId, userId).last("limit 1")) : null;
        if (reward != null && reward.getRewardTimes() != null && reward.getRewardTimes() > 0) {
            reward.setRewardTimes(reward.getRewardTimes() - 1);
            photoInviteRewardService.updateById(reward);
            markSaved(record);
            settleRepairOrder(record.getId());
            vo.setSaved(true);
            vo.setFree(true);
            vo.setUseReward(true);
            vo.setMessage("已使用邀请奖励保存");
            return vo;
        }
        PhotoOrder paidOrder = photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getRepairRecordId, recordId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())
                .in(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.PAID.getCode(), PhotoOrderStatusEnum.DOING.getCode(),
                        PhotoOrderStatusEnum.COMPLETED.getCode(), PhotoOrderStatusEnum.DONE.getCode())
                .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
        if (paidOrder != null) {
            markSaved(record);
            vo.setSaved(true);
            vo.setFree(true);
            vo.setMessage("修复服务已支付，保存成功");
            return vo;
        }
        PhotoOrder pending = getPendingRepairOrder(recordId);
        if (pending != null) {
            vo.setNeedPay(true);
            vo.setMessage("请先完成修复服务支付");
            return vo;
        }
        vo.setNeedPay(true);
        vo.setMessage("请支付后保存原图");
        return vo;
    }

    @Override
    public void retryTask(Long taskId) {
        PhotoRepairTask task = photoRepairTaskService.getById(taskId);
        if (task == null) {
            throw new BizException("修复任务不存在");
        }
        PhotoServiceProduct service = photoServiceProductService.getById(task.getServiceId());
        task.setStatus(RepairTaskStatusEnum.PROCESSING.getCode());
        task.setProgress(12);
        task.setFailReason(null);
        task.setResultUrl(null);
        photoRepairTaskService.updateById(task);
        photoRepairAsyncExecutor.processRepairAsync(taskId, service != null ? service.getAiPrompt() : null);
    }

    private void markSaved(PhotoRepairRecord record) {
        record.setSavedFlag(1);
        record.setSavedAt(LocalDateTime.now());
        record.setRecordStatus("saved");
        photoRepairRecordService.updateById(record);
    }

    private void settleRepairOrder(Long recordId) {
        PhotoOrder pending = getPendingRepairOrder(recordId);
        if (pending == null) {
            return;
        }
        pending.setOrderStatus(PhotoOrderStatusEnum.DONE.getCode());
        pending.setPayStatus("paid");
        pending.setPayTime(LocalDateTime.now());
        photoOrderService.updateById(pending);
    }

    private PhotoOrder getPendingRepairOrder(Long recordId) {
        return photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getRepairRecordId, recordId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.PENDING_PAY.getCode())
                .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
    }

    private boolean isVipActive(UserEntity user) {
        if (user == null || !Objects.equals(user.getIsVip(), 1)) {
            return false;
        }
        return user.getVipExpireTime() == null || user.getVipExpireTime().isAfter(LocalDateTime.now());
    }

    private void applyRecordFilter(LambdaQueryWrapper<PhotoRepairRecord> wrapper, Long userId,
                                   RepairRecordPageBo bo, List<Long> pendingPayRecordIds) {
        String savedStatus = StringUtils.defaultIfBlank(bo.getSavedStatus(), "all");
        if ("saved".equals(savedStatus)) {
            wrapper.eq(PhotoRepairRecord::getSavedFlag, 1);
        } else if ("unsaved".equals(savedStatus)) {
            wrapper.eq(PhotoRepairRecord::getSavedFlag, 0);
        }

        String filterStatus = StringUtils.defaultIfBlank(bo.getFilterStatus(), "all");
        if ("all".equals(filterStatus)) {
            return;
        }
        if ("pending_pay".equals(filterStatus)) {
            applyPendingPayFilter(wrapper, pendingPayRecordIds);
            return;
        }
        if ("processing".equals(filterStatus)) {
            wrapper.and(item -> item.isNull(PhotoRepairRecord::getResultUrl)
                    .or().eq(PhotoRepairRecord::getResultUrl, ""));
            excludePendingPayRecords(wrapper, pendingPayRecordIds);
            return;
        }
        if ("completed".equals(filterStatus)) {
            wrapper.isNotNull(PhotoRepairRecord::getResultUrl).ne(PhotoRepairRecord::getResultUrl, "");
            excludePendingPayRecords(wrapper, pendingPayRecordIds);
            return;
        }
        if ("can_review".equals(filterStatus)) {
            wrapper.isNotNull(PhotoRepairRecord::getResultUrl).ne(PhotoRepairRecord::getResultUrl, "");
            excludePendingPayRecords(wrapper, pendingPayRecordIds);
            wrapper.apply("NOT EXISTS (SELECT 1 FROM photo_review pr WHERE pr.repair_record_id = photo_repair_record.id)");
            return;
        }
        if ("unsaved".equals(filterStatus)) {
            wrapper.eq(PhotoRepairRecord::getSavedFlag, 0);
            return;
        }
        if ("saved".equals(filterStatus)) {
            wrapper.eq(PhotoRepairRecord::getSavedFlag, 1);
        }
    }

    private void applyPendingPayFilter(LambdaQueryWrapper<PhotoRepairRecord> wrapper, List<Long> recordIds) {
        if (recordIds.isEmpty()) {
            wrapper.eq(PhotoRepairRecord::getId, -1L);
            return;
        }
        wrapper.in(PhotoRepairRecord::getId, recordIds);
    }

    private void excludePendingPayRecords(LambdaQueryWrapper<PhotoRepairRecord> wrapper, List<Long> recordIds) {
        if (!recordIds.isEmpty()) {
            wrapper.notIn(PhotoRepairRecord::getId, recordIds);
        }
    }

    private List<Long> resolvePendingPayRecordIds(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                        .eq(PhotoOrder::getUserId, userId)
                        .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())
                        .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.PENDING_PAY.getCode())
                        .isNotNull(PhotoOrder::getRepairRecordId))
                .stream()
                .map(PhotoOrder::getRepairRecordId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private RepairRecordVo toRecordVo(PhotoRepairRecord record, Long userId, RecordVoContext context, boolean refreshUrl) {
        if (refreshUrl) {
            refreshTempResultUrl(record);
        }
        RepairRecordVo vo = new RepairRecordVo();
        BeanUtils.copyProperties(record, vo);
        vo.setFilePath(record.getOriginUrl());
        String accessibleResultUrl = resolveAccessibleResultUrl(record);
        vo.setResultFilePath(accessibleResultUrl);
        vo.setThumbUrl(StringUtils.defaultIfBlank(accessibleResultUrl, record.getOriginUrl()));
        vo.setSaved(Objects.equals(record.getSavedFlag(), 1));
        vo.setSavedText(vo.getSaved() ? "已保存原图" : "未保存原图");
        PhotoServiceProduct service = context != null
                ? context.serviceMap.get(record.getServiceId())
                : photoServiceProductService.getById(record.getServiceId());
        if (service != null) {
            vo.setServiceTitle(service.getServiceName());
            vo.setServicePrice(service.getPrice());
            vo.setServicePriceText(StringUtils.defaultIfBlank(service.getPriceText(),
                    service.getPrice() == null ? null : "¥" + service.getPrice().stripTrailingZeros().toPlainString()));
        }
        PhotoOrder pending = context != null
                ? context.pendingRepairOrderMap.get(record.getId())
                : getPendingRepairOrder(record.getId());
        if (pending != null) {
            vo.setPendingRepairOrderId(pending.getId());
            vo.setPendingRepairOrderPrice("¥" + pending.getPayAmount());
            vo.setRecordStatus("pending_pay");
            vo.setOrderStatus(pending.getOrderStatus());
            vo.setOrderStatusText("待支付");
        }
        PhotoOrder repairOrder = context != null
                ? context.latestRepairOrderMap.get(record.getId())
                : photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                        .eq(PhotoOrder::getRepairRecordId, record.getId())
                        .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())
                        .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
        if (repairOrder != null) {
            vo.setRepairOrderId(repairOrder.getId());
            vo.setOrderNo(repairOrder.getOrderNo());
            if (pending == null) {
                vo.setOrderStatus(repairOrder.getOrderStatus());
                vo.setOrderStatusText(mapRepairOrderStatusText(repairOrder.getOrderStatus()));
            }
        }
        if (record.getTaskId() != null) {
            PhotoRepairTask task = context != null
                    ? context.taskMap.get(record.getTaskId())
                    : photoRepairTaskService.getById(record.getTaskId());
            if (task != null) {
                vo.setTaskStatus(task.getStatus());
                vo.setTaskStatusText(mapTaskStatusText(task.getStatus()));
                if (pending == null && StringUtils.isBlank(record.getResultUrl())) {
                    vo.setRecordStatus("processing");
                }
            }
        }
        if (pending == null && StringUtils.isNotBlank(record.getResultUrl())) {
            vo.setRecordStatus(vo.getSaved() ? "saved" : "unsaved");
        }
        vo.setRecordStatusText(mapRecordStatusText(vo.getRecordStatus()));
        boolean reviewed = context != null
                ? context.reviewedRecordIds.contains(record.getId())
                : photoReviewService.count(new LambdaQueryWrapper<PhotoReview>()
                        .eq(PhotoReview::getRepairRecordId, record.getId())) > 0;
        vo.setReviewed(reviewed);
        vo.setCanReview(StringUtils.isNotBlank(accessibleResultUrl) && !reviewed);
        if (context != null) {
            fillPrintOrderInfoFromContext(vo, record.getId(), context);
        } else {
            fillPrintOrderInfo(vo, record.getId());
        }
        fillMergePrintFlags(vo, record, pending);
        return vo;
    }

    private RecordVoContext buildRecordVoContext(List<PhotoRepairRecord> records) {
        List<Long> recordIds = records.stream()
                .map(PhotoRepairRecord::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (recordIds.isEmpty()) {
            return RecordVoContext.empty();
        }
        Set<Long> serviceIds = records.stream()
                .map(PhotoRepairRecord::getServiceId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, PhotoServiceProduct> serviceMap = serviceIds.isEmpty()
                ? Collections.emptyMap()
                : photoServiceProductService.listByIds(serviceIds).stream()
                .collect(Collectors.toMap(PhotoServiceProduct::getId, item -> item, (left, right) -> left));

        Set<Long> taskIds = records.stream()
                .map(PhotoRepairRecord::getTaskId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, PhotoRepairTask> taskMap = taskIds.isEmpty()
                ? Collections.emptyMap()
                : photoRepairTaskService.listByIds(taskIds).stream()
                .collect(Collectors.toMap(PhotoRepairTask::getId, item -> item, (left, right) -> left));

        List<PhotoOrder> repairOrders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .in(PhotoOrder::getRepairRecordId, recordIds)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())
                .orderByDesc(PhotoOrder::getCreateTime));
        Map<Long, PhotoOrder> pendingRepairOrderMap = new HashMap<>();
        Map<Long, PhotoOrder> latestRepairOrderMap = new HashMap<>();
        for (PhotoOrder order : repairOrders) {
            Long recordId = order.getRepairRecordId();
            if (recordId == null) {
                continue;
            }
            latestRepairOrderMap.putIfAbsent(recordId, order);
            if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
                pendingRepairOrderMap.putIfAbsent(recordId, order);
            }
        }

        List<PhotoOrder> directPrintOrders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .in(PhotoOrder::getRepairRecordId, recordIds)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                .orderByDesc(PhotoOrder::getCreateTime));
        List<PhotoPrintOrderItem> printItems = photoPrintOrderItemService.list(new LambdaQueryWrapper<PhotoPrintOrderItem>()
                .in(PhotoPrintOrderItem::getRepairRecordId, recordIds)
                .orderByDesc(PhotoPrintOrderItem::getId));
        Set<Long> printOrderIds = printItems.stream()
                .map(PhotoPrintOrderItem::getOrderId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, PhotoOrder> printOrderMap = printOrderIds.isEmpty()
                ? new HashMap<>()
                : photoOrderService.listByIds(printOrderIds).stream()
                .collect(Collectors.toMap(PhotoOrder::getId, item -> item, (left, right) -> left));
        for (PhotoOrder order : directPrintOrders) {
            printOrderMap.putIfAbsent(order.getId(), order);
        }

        Map<Long, List<PhotoOrder>> directPrintOrdersByRecord = directPrintOrders.stream()
                .filter(item -> item.getRepairRecordId() != null)
                .collect(Collectors.groupingBy(PhotoOrder::getRepairRecordId));
        Map<Long, List<PhotoPrintOrderItem>> printItemsByRecord = printItems.stream()
                .filter(item -> item.getRepairRecordId() != null)
                .collect(Collectors.groupingBy(PhotoPrintOrderItem::getRepairRecordId));

        Map<Long, PhotoOrder> activePrintOrderMap = new HashMap<>();
        Map<Long, PhotoOrder> displayPrintOrderMap = new HashMap<>();
        for (Long recordId : recordIds) {
            PhotoOrder activeOrder = resolveActivePrintOrder(recordId, directPrintOrdersByRecord.get(recordId),
                    printItemsByRecord.get(recordId), printOrderMap);
            PhotoOrder displayOrder = resolveDisplayPrintOrder(recordId, activeOrder,
                    directPrintOrdersByRecord.get(recordId), printItemsByRecord.get(recordId), printOrderMap);
            if (activeOrder != null) {
                activePrintOrderMap.put(recordId, activeOrder);
            }
            if (displayOrder != null) {
                displayPrintOrderMap.put(recordId, displayOrder);
            }
        }

        Set<Long> reviewedRecordIds = photoReviewService.list(new LambdaQueryWrapper<PhotoReview>()
                        .in(PhotoReview::getRepairRecordId, recordIds)
                        .select(PhotoReview::getRepairRecordId))
                .stream()
                .map(PhotoReview::getRepairRecordId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return new RecordVoContext(serviceMap, taskMap, pendingRepairOrderMap, latestRepairOrderMap,
                activePrintOrderMap, displayPrintOrderMap, reviewedRecordIds);
    }

    private PhotoOrder resolveActivePrintOrder(Long recordId, List<PhotoOrder> directPrintOrders,
                                               List<PhotoPrintOrderItem> printItems,
                                               Map<Long, PhotoOrder> printOrderMap) {
        if (directPrintOrders != null) {
            for (PhotoOrder order : directPrintOrders) {
                if (ACTIVE_PRINT_ORDER_STATUS.contains(order.getOrderStatus())) {
                    return order;
                }
            }
        }
        if (printItems == null) {
            return null;
        }
        for (PhotoPrintOrderItem item : printItems) {
            PhotoOrder order = printOrderMap.get(item.getOrderId());
            if (order != null
                    && PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())
                    && ACTIVE_PRINT_ORDER_STATUS.contains(order.getOrderStatus())) {
                return order;
            }
        }
        return null;
    }

    private PhotoOrder resolveDisplayPrintOrder(Long recordId, PhotoOrder activeOrder, List<PhotoOrder> directPrintOrders,
                                                List<PhotoPrintOrderItem> printItems,
                                                Map<Long, PhotoOrder> printOrderMap) {
        if (activeOrder != null) {
            return activeOrder;
        }
        if (printItems != null) {
            for (PhotoPrintOrderItem item : printItems) {
                PhotoOrder order = printOrderMap.get(item.getOrderId());
                if (order != null) {
                    return order;
                }
            }
        }
        if (directPrintOrders != null && !directPrintOrders.isEmpty()) {
            return directPrintOrders.get(0);
        }
        return null;
    }

    private void fillPrintOrderInfoFromContext(RepairRecordVo vo, Long recordId, RecordVoContext context) {
        if (recordId == null) {
            vo.setHasActivePrintOrder(false);
            return;
        }
        PhotoOrder activeOrder = context.activePrintOrderMap.get(recordId);
        PhotoOrder displayOrder = context.displayPrintOrderMap.get(recordId);
        vo.setHasActivePrintOrder(activeOrder != null);
        if (displayOrder == null) {
            return;
        }
        vo.setPrintOrderId(displayOrder.getId());
        vo.setPrintOrderStatus(displayOrder.getOrderStatus());
        vo.setPrintOrderStatusText(mapPrintOrderStatusText(displayOrder));
        vo.setPrintMakingStatus(displayOrder.getLogisticsStatus());
        vo.setPrintMakingStatusText(PrintMakingStatusEnum.resolveText(displayOrder.getLogisticsStatus()));
    }

    private static final class RecordVoContext {
        private final Map<Long, PhotoServiceProduct> serviceMap;
        private final Map<Long, PhotoRepairTask> taskMap;
        private final Map<Long, PhotoOrder> pendingRepairOrderMap;
        private final Map<Long, PhotoOrder> latestRepairOrderMap;
        private final Map<Long, PhotoOrder> activePrintOrderMap;
        private final Map<Long, PhotoOrder> displayPrintOrderMap;
        private final Set<Long> reviewedRecordIds;

        private RecordVoContext(Map<Long, PhotoServiceProduct> serviceMap,
                                Map<Long, PhotoRepairTask> taskMap,
                                Map<Long, PhotoOrder> pendingRepairOrderMap,
                                Map<Long, PhotoOrder> latestRepairOrderMap,
                                Map<Long, PhotoOrder> activePrintOrderMap,
                                Map<Long, PhotoOrder> displayPrintOrderMap,
                                Set<Long> reviewedRecordIds) {
            this.serviceMap = serviceMap;
            this.taskMap = taskMap;
            this.pendingRepairOrderMap = pendingRepairOrderMap;
            this.latestRepairOrderMap = latestRepairOrderMap;
            this.activePrintOrderMap = activePrintOrderMap;
            this.displayPrintOrderMap = displayPrintOrderMap;
            this.reviewedRecordIds = reviewedRecordIds;
        }

        private static RecordVoContext empty() {
            return new RecordVoContext(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(),
                    Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), Collections.emptySet());
        }
    }

    private void fillPrintOrderInfo(RepairRecordVo vo, Long recordId) {
        if (recordId == null) {
            vo.setHasActivePrintOrder(false);
            return;
        }
        PhotoOrder activeOrder = findActivePrintOrderForRecord(recordId);
        PhotoOrder displayOrder = activeOrder;
        if (displayOrder == null) {
            PhotoPrintOrderItem latestItem = photoPrintOrderItemService.getOne(new LambdaQueryWrapper<PhotoPrintOrderItem>()
                    .eq(PhotoPrintOrderItem::getRepairRecordId, recordId)
                    .orderByDesc(PhotoPrintOrderItem::getId).last("limit 1"));
            if (latestItem != null) {
                displayOrder = photoOrderService.getById(latestItem.getOrderId());
            }
        }
        if (displayOrder == null) {
            displayOrder = photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                    .eq(PhotoOrder::getRepairRecordId, recordId)
                    .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                    .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
        }
        vo.setHasActivePrintOrder(activeOrder != null);
        if (displayOrder == null) {
            return;
        }
        vo.setPrintOrderId(displayOrder.getId());
        vo.setPrintOrderStatus(displayOrder.getOrderStatus());
        vo.setPrintOrderStatusText(mapPrintOrderStatusText(displayOrder));
        vo.setPrintMakingStatus(displayOrder.getLogisticsStatus());
        vo.setPrintMakingStatusText(PrintMakingStatusEnum.resolveText(displayOrder.getLogisticsStatus()));
    }

    private void fillMergePrintFlags(RepairRecordVo vo, PhotoRepairRecord record, PhotoOrder pending) {
        if (pending != null) {
            vo.setCanMergePrint(false);
            vo.setCannotMergePrintReason("修复服务待支付");
            return;
        }
        if (StringUtils.isBlank(record.getResultUrl())) {
            vo.setCanMergePrint(false);
            vo.setCannotMergePrintReason("修复未完成");
            return;
        }
        if (Boolean.TRUE.equals(vo.getHasActivePrintOrder())) {
            vo.setCanMergePrint(false);
            vo.setCannotMergePrintReason("已有进行中的冲印订单");
            return;
        }
        vo.setCanMergePrint(true);
        vo.setCannotMergePrintReason("");
    }

    private PhotoOrder findActivePrintOrderForRecord(Long recordId) {
        PhotoOrder direct = photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getRepairRecordId, recordId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                .in(PhotoOrder::getOrderStatus, ACTIVE_PRINT_ORDER_STATUS)
                .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
        if (direct != null) {
            return direct;
        }
        List<PhotoPrintOrderItem> items = photoPrintOrderItemService.list(new LambdaQueryWrapper<PhotoPrintOrderItem>()
                .eq(PhotoPrintOrderItem::getRepairRecordId, recordId)
                .orderByDesc(PhotoPrintOrderItem::getId));
        for (PhotoPrintOrderItem item : items) {
            PhotoOrder order = photoOrderService.getById(item.getOrderId());
            if (order != null
                    && PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())
                    && ACTIVE_PRINT_ORDER_STATUS.contains(order.getOrderStatus())) {
                return order;
            }
        }
        return null;
    }

    private String mapPrintOrderStatusText(PhotoOrder order) {
        if (order == null) {
            return null;
        }
        if (PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())) {
            return PrintMakingStatusEnum.resolveText(order.getLogisticsStatus());
        }
        for (PhotoOrderStatusEnum statusEnum : PhotoOrderStatusEnum.values()) {
            if (statusEnum.getCode().equals(order.getOrderStatus())) {
                return statusEnum.getDesc();
            }
        }
        return order.getOrderStatus();
    }

    private String mapRecordStatusText(String recordStatus) {
        if ("pending_pay".equals(recordStatus)) {
            return "待支付";
        }
        if ("processing".equals(recordStatus)) {
            return "修复中";
        }
        if ("saved".equals(recordStatus)) {
            return "已保存";
        }
        if ("unsaved".equals(recordStatus)) {
            return "未保存";
        }
        if ("normal".equals(recordStatus)) {
            return "正常";
        }
        return recordStatus;
    }

    private String mapRepairOrderStatusText(String orderStatus) {
        if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(orderStatus)) {
            return "待支付";
        }
        if (PhotoOrderStatusEnum.DOING.getCode().equals(orderStatus)
                || PhotoOrderStatusEnum.PROCESSING.getCode().equals(orderStatus)) {
            return "处理中";
        }
        if (PhotoOrderStatusEnum.COMPLETED.getCode().equals(orderStatus)
                || PhotoOrderStatusEnum.DONE.getCode().equals(orderStatus)) {
            return "已完成";
        }
        if (PhotoOrderStatusEnum.CANCELED.getCode().equals(orderStatus)) {
            return "已取消";
        }
        return "已支付";
    }

    private String mapTaskStatusText(String taskStatus) {
        if (StringUtils.isBlank(taskStatus)) {
            return taskStatus;
        }
        for (RepairTaskStatusEnum statusEnum : RepairTaskStatusEnum.values()) {
            if (statusEnum.getCode().equals(taskStatus)) {
                return statusEnum.getDesc();
            }
        }
        return taskStatus;
    }

    private String resolveAccessibleResultUrl(PhotoRepairRecord record) {
        String resultUrl = record.getResultUrl();
        if (StringUtils.isBlank(resultUrl)) {
            return null;
        }
        return resultUrl;
    }

    private RepairTaskVo buildTaskVo(PhotoRepairTask task, PhotoRepairRecord record, PhotoServiceProduct service) {
        RepairTaskVo vo = new RepairTaskVo();
        vo.setTaskId(task.getId());
        vo.setTaskNo(task.getTaskNo());
        vo.setRecordId(record != null ? record.getId() : null);
        vo.setServiceId(task.getServiceId());
        vo.setOriginUrl(task.getOriginUrl());
        String resultUrl = record != null && StringUtils.isNotBlank(record.getResultUrl())
                ? record.getResultUrl()
                : task.getResultUrl();
        vo.setResultUrl(resultUrl);
        vo.setNeedClientPersist(StringUtils.isNotBlank(resultUrl) && weatherAiService.isTempAiImageUrl(resultUrl));
        vo.setProgress(task.getProgress());
        vo.setStatus(task.getStatus());
        vo.setFailReason(task.getFailReason());
        vo.setSubmitTime(task.getSubmitTime());
        vo.setFinishTime(task.getFinishTime());
        if (service != null) {
            vo.setServiceName(service.getServiceName());
            vo.setServicePrice(service.getPrice());
        }
        return vo;
    }

    private PhotoServiceProduct resolveService(Long serviceId, String serviceCode) {
        if (serviceId != null) {
            return photoServiceProductService.getById(serviceId);
        }
        if (StringUtils.isNotBlank(serviceCode)) {
            return photoServiceProductService.getOne(new LambdaQueryWrapper<PhotoServiceProduct>()
                    .eq(PhotoServiceProduct::getServiceCode, serviceCode).last("limit 1"));
        }
        return photoServiceProductService.getOne(new LambdaQueryWrapper<PhotoServiceProduct>()
                .eq(PhotoServiceProduct::getStatus, 1).orderByAsc(PhotoServiceProduct::getSort).last("limit 1"));
    }

    /**
     * 事务提交后再触发异步修复，避免 @Async 线程读不到未提交的任务记录
     */
    private void dispatchRepairTask(Long taskId, String prompt) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    photoRepairAsyncExecutor.processRepairAsync(taskId, prompt);
                }
            });
            return;
        }
        photoRepairAsyncExecutor.processRepairAsync(taskId, prompt);
    }
}
