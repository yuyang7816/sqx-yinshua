package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.domain.vo.PhotoAdminNotifyVo;
import com.sqx.app.photo.domain.vo.PhotoBusinessReportVo;
import com.sqx.app.photo.domain.vo.PhotoBusinessTrendVo;
import com.sqx.app.photo.domain.vo.PhotoDailyTrendVo;
import com.sqx.app.photo.domain.vo.PhotoOrderStatusStatVo;
import com.sqx.app.photo.domain.vo.PhotoCaseVo;
import com.sqx.app.photo.domain.vo.PhotoInviteManageVo;
import com.sqx.app.photo.domain.vo.PhotoOrderVo;
import com.sqx.app.photo.domain.vo.PhotoServiceProductVo;
import com.sqx.app.photo.domain.vo.PhotoReviewVo;
import com.sqx.app.photo.domain.vo.RepairRecordVo;
import com.sqx.app.photo.domain.vo.RepairTaskVo;
import com.sqx.app.photo.enums.PrintMakingStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.enums.RepairTaskStatusEnum;
import com.sqx.app.photo.enums.ReviewStatusEnum;
import com.sqx.app.photo.service.PhotoManageService;
import com.sqx.app.photo.service.PhotoOrderService;
import com.sqx.app.photo.service.PhotoOrderRefundService;
import com.sqx.app.photo.service.PhotoRepairAsyncExecutor;
import com.sqx.app.photo.service.PhotoRepairService;
import com.sqx.app.photo.service.PhotoCsService;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端业务服务实现
 */
@Service
public class PhotoManageServiceImpl implements PhotoManageService {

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
    private IPhotoFeedbackService photoFeedbackService;
    @Resource
    private IPhotoCaseDisplayService photoCaseDisplayService;
    @Resource
    private IPhotoContentConfigService photoContentConfigService;
    @Resource
    private PhotoRepairService photoRepairService;
    @Resource
    private PhotoOrderService photoOrderBizService;
    @Resource
    private PhotoRepairAsyncExecutor photoRepairAsyncExecutor;
    @Resource
    private IUserService userService;
    @Resource
    private PhotoCsService photoCsService;
    @Resource
    private IPhotoInviteFriendService photoInviteFriendService;
    @Resource
    private PhotoOrderRefundService photoOrderRefundService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;
    @Resource
    private IPhotoOrderRefundApplyService photoOrderRefundApplyService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;

    @Override
    public PhotoAdminNotifyVo notifyCounts() {
        PhotoAdminNotifyVo vo = new PhotoAdminNotifyVo();
        vo.setCsUnreadCount(photoCsService.getAdminUnreadCount());
        vo.setPendingOrderCount(countPendingBusinessOrders());
        vo.setPendingFeedbackCount((int) photoFeedbackService.count(new LambdaQueryWrapper<PhotoFeedback>()
                .eq(PhotoFeedback::getStatus, "pending")));
        vo.setPendingRefundApplyCount((int) photoOrderRefundApplyService.count(new LambdaQueryWrapper<PhotoOrderRefundApply>()
                .eq(PhotoOrderRefundApply::getStatus, "pending")));
        vo.setPendingWithdrawCount((int) iWithdrawRecordService.count(new LambdaQueryWrapper<WithdrawRecord>()
                .eq(WithdrawRecord::getStatus, 1)));
        return vo;
    }

    private int countPendingBusinessOrders() {
        return (int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .in(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode(), PhotoOrderTypeEnum.PRINT.getCode())
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.DOING.getCode()));
    }

    @Override
    public IPage<RepairTaskVo> taskPage(PhotoRepairTaskPageBo bo) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(bo.getUserPhone(), bo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyTaskPage(bo);
        }
        Page<PhotoRepairTask> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoRepairTask> wrapper = new LambdaQueryWrapper<PhotoRepairTask>()
                .eq(StringUtils.isNotBlank(bo.getStatus()), PhotoRepairTask::getStatus, bo.getStatus())
                .like(StringUtils.isNotBlank(bo.getTaskNo()), PhotoRepairTask::getTaskNo, StringUtils.trimToEmpty(bo.getTaskNo()))
                .eq(bo.getUserId() != null, PhotoRepairTask::getUserId, bo.getUserId())
                .in(userIds != null, PhotoRepairTask::getUserId, userIds)
                .orderByDesc(PhotoRepairTask::getCreateTime);
        IPage<PhotoRepairTask> dataPage = photoRepairTaskService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream()
                .map(this::buildAdminTaskVo).collect(Collectors.toList()));
    }

    @Override
    public RepairTaskVo taskInfo(Long id) {
        PhotoRepairTask task = photoRepairTaskService.getById(id);
        if (task == null) {
            throw new BizException("修复任务不存在");
        }
        return buildAdminTaskVo(task);
    }

    private RepairTaskVo buildAdminTaskVo(PhotoRepairTask task) {
        RepairTaskVo vo = photoRepairService.getTaskStatus(null, task.getId());
        fillTaskUser(vo, task);
        return vo;
    }

    private void fillTaskUser(RepairTaskVo vo, PhotoRepairTask task) {
        if (task.getUserId() != null) {
            UserEntity user = userService.getById(task.getUserId());
            if (user != null) {
                vo.setUserId(user.getUserId());
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
            }
        }
        PhotoRepairRecord record = photoRepairRecordService.getOne(new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(PhotoRepairRecord::getTaskId, task.getId()).last("limit 1"));
        if (record != null && record.getId() != null) {
            vo.setRecordId(record.getId());
        }
    }

    private RepairRecordVo buildAdminRecordVo(PhotoRepairRecord record) {
        RepairRecordVo vo = photoRepairService.recordInfo(null, record.getId());
        fillRecordUserAndTask(vo, record);
        fillPrintOrderInfo(vo, record.getId());
        return vo;
    }

    private void fillRecordUserAndTask(RepairRecordVo vo, PhotoRepairRecord record) {
        if (record.getUserId() != null) {
            UserEntity user = userService.getById(record.getUserId());
            if (user != null) {
                vo.setUserId(user.getUserId());
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
            }
        }
        if (record.getTaskId() == null) {
            return;
        }
        PhotoRepairTask task = photoRepairTaskService.getById(record.getTaskId());
        if (task == null) {
            return;
        }
        vo.setTaskId(task.getId());
        vo.setTaskNo(task.getTaskNo());
        vo.setTaskStatus(task.getStatus());
        vo.setTaskStatusText(mapTaskStatusText(task.getStatus()));
    }

    private void fillPrintOrderInfo(RepairRecordVo vo, Long recordId) {
        if (recordId == null) {
            vo.setHasActivePrintOrder(false);
            return;
        }
        List<PhotoOrder> printOrders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getRepairRecordId, recordId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                .orderByDesc(PhotoOrder::getCreateTime));
        PhotoOrder activeOrder = printOrders.stream()
                .filter(item -> Arrays.asList(
                        PhotoOrderStatusEnum.PENDING_PAY.getCode(),
                        PhotoOrderStatusEnum.DOING.getCode(),
                        PhotoOrderStatusEnum.SHIPPED.getCode()).contains(item.getOrderStatus()))
                .findFirst()
                .orElse(null);
        PhotoOrder displayOrder = activeOrder != null ? activeOrder : printOrders.stream().findFirst().orElse(null);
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

    private List<Long> resolveUserIdsByPhoneAndNickname(String userPhone, String userNickname) {
        if (StringUtils.isAllBlank(userPhone, userNickname)) {
            return null;
        }
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<UserEntity>()
                .like(StringUtils.isNotBlank(userPhone), UserEntity::getPhone, StringUtils.trimToEmpty(userPhone))
                .like(StringUtils.isNotBlank(userNickname), UserEntity::getUserName, StringUtils.trimToEmpty(userNickname));
        return userService.list(wrapper).stream()
                .map(UserEntity::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<Long> resolveRecordIdsByTask(String taskNo, String taskStatus) {
        if (StringUtils.isAllBlank(taskNo, taskStatus)) {
            return null;
        }
        LambdaQueryWrapper<PhotoRepairTask> taskWrapper = new LambdaQueryWrapper<PhotoRepairTask>()
                .like(StringUtils.isNotBlank(taskNo), PhotoRepairTask::getTaskNo, StringUtils.trimToEmpty(taskNo))
                .eq(StringUtils.isNotBlank(taskStatus), PhotoRepairTask::getStatus, taskStatus);
        List<Long> taskIds = photoRepairTaskService.list(taskWrapper).stream()
                .map(PhotoRepairTask::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (taskIds.isEmpty()) {
            return Collections.emptyList();
        }
        return photoRepairRecordService.list(new LambdaQueryWrapper<PhotoRepairRecord>()
                        .in(PhotoRepairRecord::getTaskId, taskIds)).stream()
                .map(PhotoRepairRecord::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private IPage<RepairRecordVo> emptyRecordPage(RepairRecordPageBo bo) {
        Page<RepairRecordVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }

    private IPage<RepairTaskVo> emptyTaskPage(PhotoRepairTaskPageBo bo) {
        Page<RepairTaskVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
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

    private String mapRepairOrderStatusText(String orderStatus) {
        if (StringUtils.isBlank(orderStatus)) {
            return orderStatus;
        }
        for (PhotoOrderStatusEnum statusEnum : PhotoOrderStatusEnum.values()) {
            if (statusEnum.getCode().equals(orderStatus)) {
                return statusEnum.getDesc();
            }
        }
        return orderStatus;
    }

    @Override
    public void saveService(PhotoServiceProductSaveBo bo) {
        PhotoServiceProduct entity = new PhotoServiceProduct();
        BeanUtils.copyProperties(bo, entity);
        photoServiceProductService.save(entity);
    }

    @Override
    public void updateService(PhotoServiceProductUpdateBo bo) {
        PhotoServiceProduct existing = photoServiceProductService.getById(bo.getId());
        if (existing == null) {
            throw new BizException("服务不存在");
        }
        PhotoServiceProduct entity = new PhotoServiceProduct();
        BeanUtils.copyProperties(bo, entity);
        photoServiceProductService.updateById(entity);
    }

    @Override
    public void deleteService(Long id) {
        photoServiceProductService.removeById(id);
    }

    @Override
    public IPage<PhotoServiceProductVo> servicePage(PhotoServiceProductPageBo bo) {
        Page<PhotoServiceProduct> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoServiceProduct> wrapper = new LambdaQueryWrapper<PhotoServiceProduct>()
                .like(StringUtils.isNotBlank(bo.getServiceName()), PhotoServiceProduct::getServiceName, bo.getServiceName())
                .eq(bo.getStatus() != null, PhotoServiceProduct::getStatus, bo.getStatus())
                .orderByAsc(PhotoServiceProduct::getSort);
        IPage<PhotoServiceProduct> dataPage = photoServiceProductService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(item -> {
            PhotoServiceProductVo vo = new PhotoServiceProductVo();
            fillServiceVo(item, vo);
            return vo;
        }).collect(Collectors.toList()));
    }

    @Override
    public PhotoServiceProductVo serviceInfo(Long id) {
        PhotoServiceProduct entity = photoServiceProductService.getById(id);
        if (entity == null) {
            throw new BizException("服务不存在");
        }
        PhotoServiceProductVo vo = new PhotoServiceProductVo();
        fillServiceVo(entity, vo);
        return vo;
    }

    private void fillServiceVo(PhotoServiceProduct entity, PhotoServiceProductVo vo) {
        BeanUtils.copyProperties(entity, vo);
        vo.setBg(entity.getBgColor());
        vo.setBgColor(entity.getBgColor());
        vo.setTitle(entity.getServiceName());
        vo.setDesc(entity.getServiceDesc());
    }

    @Override
    public IPage<RepairRecordVo> recordPage(RepairRecordPageBo bo) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(bo.getUserPhone(), bo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyRecordPage(bo);
        }
        List<Long> recordIds = resolveRecordIdsByTask(bo.getTaskNo(), bo.getTaskStatus());
        if (recordIds != null && recordIds.isEmpty()) {
            return emptyRecordPage(bo);
        }
        Page<PhotoRepairRecord> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoRepairRecord> wrapper = new LambdaQueryWrapper<PhotoRepairRecord>()
                .in(userIds != null, PhotoRepairRecord::getUserId, userIds)
                .in(recordIds != null, PhotoRepairRecord::getId, recordIds)
                .orderByDesc(PhotoRepairRecord::getCreateTime);
        IPage<PhotoRepairRecord> dataPage = photoRepairRecordService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream()
                .map(this::buildAdminRecordVo).collect(Collectors.toList()));
    }

    @Override
    public IPage<PhotoOrderVo> orderPage(PhotoOrderPageBo bo) {
        return photoOrderBizService.page(null, bo);
    }

    @Override
    public IPage<PhotoOrderVo> vipOrderPage(PhotoOrderPageBo bo) {
        return photoOrderBizService.vipPage(null, bo);
    }

    @Override
    public PhotoOrderVo orderInfo(Long id) {
        return photoOrderBizService.info(null, id);
    }

    @Override
    public void completeOrder(Long id) {
        PhotoOrder order = photoOrderService.getById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            if (PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())) {
                throw new BizException("冲印订单请先填写发货信息");
            }
            order.setOrderStatus(PhotoOrderStatusEnum.COMPLETED.getCode());
            order.setLogisticsStatus("received");
        } else if (PhotoOrderTypeEnum.REPAIR.getCode().equals(order.getOrderType())) {
            order.setOrderStatus(PhotoOrderStatusEnum.DONE.getCode());
        } else {
            order.setOrderStatus(PhotoOrderStatusEnum.COMPLETED.getCode());
        }
        photoOrderService.updateById(order);
    }

    @Override
    public void shipPrintOrder(PhotoOrderShipBo bo) {
        PhotoOrder order = photoOrderService.getById(bo.getId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            throw new BizException("仅冲印订单支持发货");
        }
        if (!PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())) {
            throw new BizException("仅制作中的冲印订单可发货");
        }
        order.setLogisticsCompany(bo.getLogisticsCompany().trim());
        order.setLogisticsNo(bo.getLogisticsNo().trim());
        order.setLogisticsStatus("shipped");
        order.setOrderStatus(PhotoOrderStatusEnum.SHIPPED.getCode());
        order.setShipTime(LocalDateTime.now());
        photoOrderService.updateById(order);
        photoUserNotifyService.notifyPrintShipped(order);
    }

    @Override
    public void closeOrder(Long id) {
        PhotoOrder order = photoOrderService.getById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            throw new BizException("仅待支付订单可关闭");
        }
        order.setOrderStatus(PhotoOrderStatusEnum.CANCELED.getCode());
        order.setCancelTime(LocalDateTime.now());
        photoOrderService.updateById(order);
        photoUserNotifyService.notifyOrderCanceled(order);
    }

    @Override
    public void updateOrderRemark(PhotoOrderRemarkBo bo) {
        PhotoOrder order = photoOrderService.getById(bo.getId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        order.setRemark(bo.getRemark());
        photoOrderService.updateById(order);
    }

    @Override
    public RepairRecordVo recordInfo(Long id) {
        PhotoRepairRecord record = photoRepairRecordService.getById(id);
        if (record == null) {
            throw new BizException("修复记录不存在");
        }
        return buildAdminRecordVo(record);
    }

    @Override
    public void retryTask(Long id) {
        PhotoRepairTask task = photoRepairTaskService.getById(id);
        if (task == null) {
            throw new BizException("修复任务不存在");
        }
        PhotoServiceProduct service = photoServiceProductService.getById(task.getServiceId());
        if (service == null) {
            throw new BizException("修复服务不存在");
        }
        task.setStatus(RepairTaskStatusEnum.PROCESSING.getCode());
        task.setProgress(0);
        task.setFailReason(null);
        task.setResultUrl(null);
        photoRepairTaskService.updateById(task);
        photoRepairAsyncExecutor.processRepairAsync(task.getId(), service.getAiPrompt());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markTaskSuccess(Long id) {
        PhotoRepairTask task = photoRepairTaskService.getById(id);
        if (task == null) {
            throw new BizException("修复任务不存在");
        }
        String resultUrl = StringUtils.defaultIfBlank(task.getResultUrl(), task.getOriginUrl());
        task.setStatus(RepairTaskStatusEnum.SUCCESS.getCode());
        task.setProgress(100);
        task.setFailReason(null);
        task.setFinishTime(LocalDateTime.now());
        if (StringUtils.isBlank(task.getResultUrl()) && StringUtils.isNotBlank(resultUrl)) {
            task.setResultUrl(resultUrl);
        }
        photoRepairTaskService.updateById(task);

        PhotoRepairRecord record = photoRepairRecordService.getOne(new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(PhotoRepairRecord::getTaskId, id).last("limit 1"));
        if (record != null && StringUtils.isNotBlank(resultUrl)) {
            record.setResultUrl(resultUrl);
            record.setThumbUrl(resultUrl);
            photoRepairRecordService.updateById(record);
        }
        if (task.getUserId() != null && record != null) {
            photoUserNotifyService.notifyRepairDone(task.getUserId(), record.getId(), record.getTitle());
        }
    }

    @Override
    public void markTaskFailed(PhotoTaskFailBo bo) {
        PhotoRepairTask task = photoRepairTaskService.getById(bo.getId());
        if (task == null) {
            throw new BizException("修复任务不存在");
        }
        task.setStatus(RepairTaskStatusEnum.FAILED.getCode());
        task.setFailReason(bo.getFailReason());
        photoRepairTaskService.updateById(task);
        PhotoRepairRecord record = photoRepairRecordService.getOne(new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(PhotoRepairRecord::getTaskId, bo.getId()).last("limit 1"));
        if (task.getUserId() != null) {
            photoUserNotifyService.notifyRepairFailed(task.getUserId(),
                    record != null ? record.getId() : null, bo.getFailReason());
        }
    }

    @Override
    public IPage<PhotoReviewVo> reviewPage(PhotoReviewPageBo bo) {
        List<Long> reviewIds = resolveReviewIdsByTaskNo(bo.getTaskNo());
        if (reviewIds != null && reviewIds.isEmpty()) {
            return emptyReviewPage(bo);
        }
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(bo.getUserPhone(), bo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyReviewPage(bo);
        }
        Page<PhotoReview> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoReview> wrapper = new LambdaQueryWrapper<PhotoReview>()
                .eq(StringUtils.isNotBlank(bo.getStatus()), PhotoReview::getStatus, bo.getStatus())
                .eq(StringUtils.isNotBlank(bo.getReviewLevel()), PhotoReview::getReviewLevel, bo.getReviewLevel())
                .in(reviewIds != null, PhotoReview::getId, reviewIds)
                .in(userIds != null, PhotoReview::getUserId, userIds)
                .orderByDesc(PhotoReview::getCreateTime);
        IPage<PhotoReview> dataPage = photoReviewService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(this::reviewToVo).collect(Collectors.toList()));
    }

    private IPage<PhotoReviewVo> emptyReviewPage(PhotoReviewPageBo bo) {
        Page<PhotoReviewVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }

    private PhotoReviewVo reviewToVo(PhotoReview review) {
        PhotoReviewVo vo = new PhotoReviewVo();
        BeanUtils.copyProperties(review, vo);
        vo.setStatusText(mapReviewStatusText(review.getStatus()));
        fillReviewUserAndTask(vo, review);
        if (review.getRepairRecordId() != null) {
            PhotoRepairRecord record = photoRepairRecordService.getById(review.getRepairRecordId());
            if (record != null) {
                vo.setBeforeImage(record.getOriginUrl());
                vo.setAfterImage(StringUtils.defaultIfBlank(record.getResultUrl(), record.getOriginUrl()));
            }
        }
        if (review.getServiceId() != null) {
            PhotoServiceProduct service = photoServiceProductService.getById(review.getServiceId());
            if (service != null) {
                vo.setServiceTitle(service.getServiceName());
            }
        }
        return vo;
    }

    private void fillReviewUserAndTask(PhotoReviewVo vo, PhotoReview review) {
        if (review.getUserId() != null) {
            UserEntity user = userService.getById(review.getUserId());
            if (user != null) {
                vo.setUserId(user.getUserId());
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
            }
        }
        if (review.getRepairRecordId() == null) {
            return;
        }
        PhotoRepairRecord record = photoRepairRecordService.getById(review.getRepairRecordId());
        if (record == null || record.getTaskId() == null) {
            return;
        }
        PhotoRepairTask task = photoRepairTaskService.getById(record.getTaskId());
        if (task == null) {
            return;
        }
        vo.setTaskId(task.getId());
        vo.setTaskNo(task.getTaskNo());
    }

    private List<Long> resolveReviewIdsByTaskNo(String taskNo) {
        if (StringUtils.isBlank(taskNo)) {
            return null;
        }
        List<Long> taskIds = photoRepairTaskService.list(new LambdaQueryWrapper<PhotoRepairTask>()
                        .like(PhotoRepairTask::getTaskNo, StringUtils.trimToEmpty(taskNo))).stream()
                .map(PhotoRepairTask::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (taskIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> recordIds = photoRepairRecordService.list(new LambdaQueryWrapper<PhotoRepairRecord>()
                        .in(PhotoRepairRecord::getTaskId, taskIds)).stream()
                .map(PhotoRepairRecord::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (recordIds.isEmpty()) {
            return Collections.emptyList();
        }
        return photoReviewService.list(new LambdaQueryWrapper<PhotoReview>()
                        .in(PhotoReview::getRepairRecordId, recordIds)).stream()
                .map(PhotoReview::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<Long> resolveCaseIdsByTaskNo(String taskNo) {
        List<Long> reviewIds = resolveReviewIdsByTaskNo(taskNo);
        if (reviewIds == null) {
            return null;
        }
        if (reviewIds.isEmpty()) {
            return Collections.emptyList();
        }
        return photoCaseDisplayService.list(new LambdaQueryWrapper<PhotoCaseDisplay>()
                        .in(PhotoCaseDisplay::getReviewId, reviewIds)).stream()
                .map(PhotoCaseDisplay::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<Long> resolveCaseIdsByUser(String userPhone, String userNickname) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(userPhone, userNickname);
        if (userIds == null) {
            return null;
        }
        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> reviewIds = photoReviewService.list(new LambdaQueryWrapper<PhotoReview>()
                        .in(PhotoReview::getUserId, userIds)).stream()
                .map(PhotoReview::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (reviewIds.isEmpty()) {
            return Collections.emptyList();
        }
        return photoCaseDisplayService.list(new LambdaQueryWrapper<PhotoCaseDisplay>()
                        .in(PhotoCaseDisplay::getReviewId, reviewIds)).stream()
                .map(PhotoCaseDisplay::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<Long> mergeIdFilters(List<Long> first, List<Long> second) {
        if (first == null && second == null) {
            return null;
        }
        if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }
        return first.stream()
                .filter(second::contains)
                .distinct()
                .collect(Collectors.toList());
    }

    private String mapReviewStatusText(String status) {
        if (StringUtils.isBlank(status)) {
            return status;
        }
        for (ReviewStatusEnum statusEnum : ReviewStatusEnum.values()) {
            if (statusEnum.getCode().equals(status)) {
                return statusEnum.getDesc();
            }
        }
        return status;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReview(PhotoReviewAuditBo bo) {
        PhotoReview review = photoReviewService.getById(bo.getId());
        if (review == null) {
            throw new BizException("评价不存在");
        }
        review.setStatus(bo.getStatus());
        if (bo.getRecommendFlag() != null) {
            review.setRecommendFlag(bo.getRecommendFlag());
        }
        photoReviewService.updateById(review);
        boolean showOnHome = ReviewStatusEnum.APPROVED.getCode().equals(review.getStatus())
                && Objects.equals(review.getRecommendFlag(), 1);
        syncReviewToCasePool(review, showOnHome);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Long id) {
        PhotoReview review = photoReviewService.getById(id);
        if (review == null) {
            throw new BizException("评价不存在");
        }
        syncReviewToCasePool(review, false);
        photoReviewService.removeById(id);
    }

    private void syncReviewToCasePool(PhotoReview review, boolean showOnHome) {
        PhotoCaseDisplay existing = photoCaseDisplayService.getOne(new LambdaQueryWrapper<PhotoCaseDisplay>()
                .eq(PhotoCaseDisplay::getReviewId, review.getId())
                .last("limit 1"));
        if (!showOnHome) {
            if (existing != null) {
                existing.setStatus(0);
                photoCaseDisplayService.updateById(existing);
            }
            return;
        }
        PhotoCaseDisplay display = existing != null ? existing : new PhotoCaseDisplay();
        display.setSourceType("review");
        display.setReviewId(review.getId());
        display.setTitle(StringUtils.defaultIfBlank(review.getContent(), "用户修复评价"));
        display.setReviewLevel(review.getReviewLevel());
        display.setReviewLabel(review.getReviewLabel());
        display.setServiceId(review.getServiceId());
        display.setStory(review.getContent());
        display.setStatus(1);
        if (review.getRepairRecordId() != null) {
            PhotoRepairRecord record = photoRepairRecordService.getById(review.getRepairRecordId());
            if (record != null) {
                display.setBeforeUrl(record.getOriginUrl());
                display.setAfterUrl(StringUtils.defaultIfBlank(record.getResultUrl(), record.getOriginUrl()));
                display.setTitle(StringUtils.defaultIfBlank(review.getContent(), record.getTitle()));
            }
        }
        if (review.getServiceId() != null) {
            PhotoServiceProduct service = photoServiceProductService.getById(review.getServiceId());
            if (service != null) {
                display.setSubtitle(service.getServiceName());
            }
        }
        if (display.getSort() == null || display.getSort() == 0) {
            PhotoCaseDisplay maxSortCase = photoCaseDisplayService.getOne(new LambdaQueryWrapper<PhotoCaseDisplay>()
                    .orderByDesc(PhotoCaseDisplay::getSort)
                    .last("limit 1"));
            display.setSort(maxSortCase != null && maxSortCase.getSort() != null ? maxSortCase.getSort() + 1 : 1);
        }
        if (existing != null) {
            photoCaseDisplayService.updateById(display);
        } else {
            photoCaseDisplayService.save(display);
        }
    }

    @Override
    public IPage<PhotoFeedback> feedbackPage(PhotoFeedbackPageBo bo) {
        Page<PhotoFeedback> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoFeedback> wrapper = new LambdaQueryWrapper<PhotoFeedback>()
                .eq(StringUtils.isNotBlank(bo.getStatus()), PhotoFeedback::getStatus, bo.getStatus())
                .orderByDesc(PhotoFeedback::getCreateTime);
        return photoFeedbackService.page(page, wrapper);
    }

    @Override
    public void saveCase(PhotoCaseSaveBo bo) {
        PhotoCaseDisplay entity = new PhotoCaseDisplay();
        BeanUtils.copyProperties(bo, entity);
        if (bo.getId() == null) {
            photoCaseDisplayService.save(entity);
        } else {
            photoCaseDisplayService.updateById(entity);
        }
    }

    @Override
    public void deleteCase(Long id) {
        photoCaseDisplayService.removeById(id);
    }

    @Override
    public IPage<PhotoCaseVo> casePage(PhotoServiceProductPageBo bo) {
        List<Long> caseIdsByTask = resolveCaseIdsByTaskNo(bo.getTaskNo());
        List<Long> caseIdsByUser = resolveCaseIdsByUser(bo.getUserPhone(), bo.getUserNickname());
        List<Long> caseIds = mergeIdFilters(caseIdsByTask, caseIdsByUser);
        if (caseIds != null && caseIds.isEmpty()) {
            Page<PhotoCaseVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
            page.setRecords(Collections.emptyList());
            page.setTotal(0);
            return page;
        }
        Page<PhotoCaseDisplay> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoCaseDisplay> wrapper = new LambdaQueryWrapper<PhotoCaseDisplay>()
                .in(caseIds != null, PhotoCaseDisplay::getId, caseIds)
                .orderByAsc(PhotoCaseDisplay::getSort);
        IPage<PhotoCaseDisplay> dataPage = photoCaseDisplayService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(this::caseToVo).collect(Collectors.toList()));
    }

    private PhotoCaseVo caseToVo(PhotoCaseDisplay item) {
        PhotoCaseVo vo = new PhotoCaseVo();
        vo.setId(item.getId());
        vo.setCaseType(item.getSourceType());
        vo.setTitle(item.getTitle());
        vo.setSubtitle(item.getSubtitle());
        vo.setBeforeImage(item.getBeforeUrl());
        vo.setAfterImage(item.getAfterUrl());
        vo.setStory(item.getStory());
        vo.setReviewLevel(item.getReviewLevel());
        vo.setReviewLabel(item.getReviewLabel());
        vo.setSort(item.getSort());
        vo.setStatus(item.getStatus());
        fillCaseUserAndTask(vo, item);
        return vo;
    }

    private void fillCaseUserAndTask(PhotoCaseVo vo, PhotoCaseDisplay item) {
        if (item.getReviewId() == null) {
            return;
        }
        PhotoReview review = photoReviewService.getById(item.getReviewId());
        if (review == null) {
            return;
        }
        fillReviewUserAndTaskForCase(vo, review);
    }

    private void fillReviewUserAndTaskForCase(PhotoCaseVo vo, PhotoReview review) {
        if (review.getUserId() != null) {
            UserEntity user = userService.getById(review.getUserId());
            if (user != null) {
                vo.setUserId(user.getUserId());
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
            }
        }
        if (review.getRepairRecordId() == null) {
            return;
        }
        PhotoRepairRecord record = photoRepairRecordService.getById(review.getRepairRecordId());
        if (record == null || record.getTaskId() == null) {
            return;
        }
        PhotoRepairTask task = photoRepairTaskService.getById(record.getTaskId());
        if (task == null) {
            return;
        }
        vo.setTaskId(task.getId());
        vo.setTaskNo(task.getTaskNo());
    }

    @Override
    public void saveContent(PhotoContentSaveBo bo) {
        PhotoContentConfig entity = new PhotoContentConfig();
        BeanUtils.copyProperties(bo, entity);
        if (bo.getId() == null) {
            photoContentConfigService.save(entity);
        } else {
            photoContentConfigService.updateById(entity);
        }
    }

    @Override
    public void deleteContent(Long id) {
        photoContentConfigService.removeById(id);
    }

    @Override
    public IPage<PhotoContentConfig> contentPage(PhotoServiceProductPageBo bo) {
        Page<PhotoContentConfig> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        return photoContentConfigService.page(page, new LambdaQueryWrapper<PhotoContentConfig>()
                .orderByDesc(PhotoContentConfig::getUpdateTime));
    }

    @Override
    public PhotoContentConfig getContentByCode(String configCode) {
        if (StringUtils.isBlank(configCode)) {
            return null;
        }
        return photoContentConfigService.getOne(new LambdaQueryWrapper<PhotoContentConfig>()
                .eq(PhotoContentConfig::getConfigCode, configCode)
                .last("limit 1"));
    }

    @Override
    public PhotoBusinessReportVo businessReport() {
        PhotoBusinessReportVo vo = new PhotoBusinessReportVo();
        vo.setAppUserTotal((int) userService.count(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUserType, 1)));
        vo.setRepairRecordTotal((int) photoRepairRecordService.count());
        vo.setRepairOrderTotal((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())));
        vo.setPrintOrderTotal((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())));
        vo.setVipOrderTotal((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.VIP.getCode())));
        vo.setInviteSuccessTotal((int) photoInviteFriendService.count());
        vo.setPendingPayCount((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.PENDING_PAY.getCode())));
        vo.setPrintMakingCount((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.DOING.getCode())));

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        vo.setTodayRegisterCount((int) userService.count(new LambdaQueryWrapper<UserEntity>()
                .ge(UserEntity::getCreateTime, todayStart)));
        vo.setTodayRepairCount((int) photoRepairRecordService.count(new LambdaQueryWrapper<PhotoRepairRecord>()
                .ge(PhotoRepairRecord::getCreateTime, todayStart)));

        List<PhotoOrder> paidOrders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getPayStatus, "paid"));
        vo.setPaidAmountTotal(paidOrders.stream()
                .map(PhotoOrder::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setTodayPaidAmount(paidOrders.stream()
                .filter(item -> item.getPayTime() != null && !item.getPayTime().isBefore(todayStart))
                .map(PhotoOrder::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        vo.setMonthPaidAmount(paidOrders.stream()
                .filter(item -> item.getPayTime() != null && !item.getPayTime().isBefore(monthStart))
                .map(PhotoOrder::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setTodayOrderCount((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .ge(PhotoOrder::getCreateTime, todayStart)));
        vo.setTodayCompletedCount((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .ge(PhotoOrder::getUpdateTime, todayStart)
                .in(PhotoOrder::getOrderStatus,
                        PhotoOrderStatusEnum.COMPLETED.getCode(),
                        PhotoOrderStatusEnum.DONE.getCode())));
        return vo;
    }

    @Override
    public PhotoBusinessTrendVo businessTrend(PhotoReportTrendQueryBo bo) {
        LocalDate endDate = bo.getEndDate() != null ? bo.getEndDate() : LocalDate.now();
        LocalDate startDate = bo.getStartDate() != null ? bo.getStartDate() : endDate.minusDays(6);
        if (startDate.isAfter(endDate)) {
            throw new BizException("开始日期不能晚于结束日期");
        }
        if (startDate.isBefore(endDate.minusDays(90))) {
            startDate = endDate.minusDays(90);
        }

        LocalDateTime rangeStart = startDate.atStartOfDay();
        LocalDateTime rangeEnd = endDate.plusDays(1).atStartOfDay();

        Map<LocalDate, PhotoDailyTrendVo> dailyMap = new LinkedHashMap<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            PhotoDailyTrendVo item = new PhotoDailyTrendVo();
            item.setDate(date.toString());
            item.setOrderCount(0);
            item.setPaidAmount(BigDecimal.ZERO);
            item.setNewUserCount(0);
            item.setRepairCount(0);
            dailyMap.put(date, item);
        }

        List<PhotoOrder> createdOrders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .ge(PhotoOrder::getCreateTime, rangeStart)
                .lt(PhotoOrder::getCreateTime, rangeEnd));
        for (PhotoOrder order : createdOrders) {
            if (order.getCreateTime() == null) {
                continue;
            }
            PhotoDailyTrendVo item = dailyMap.get(order.getCreateTime().toLocalDate());
            if (item != null) {
                item.setOrderCount(item.getOrderCount() + 1);
            }
        }

        List<PhotoOrder> paidOrders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getPayStatus, "paid")
                .ge(PhotoOrder::getPayTime, rangeStart)
                .lt(PhotoOrder::getPayTime, rangeEnd));
        for (PhotoOrder order : paidOrders) {
            if (order.getPayTime() == null) {
                continue;
            }
            PhotoDailyTrendVo item = dailyMap.get(order.getPayTime().toLocalDate());
            if (item != null) {
                BigDecimal amount = order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount();
                item.setPaidAmount(item.getPaidAmount().add(amount));
            }
        }

        List<UserEntity> users = userService.list(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUserType, 1)
                .ge(UserEntity::getCreateTime, rangeStart)
                .lt(UserEntity::getCreateTime, rangeEnd));
        for (UserEntity user : users) {
            if (user.getCreateTime() == null) {
                continue;
            }
            PhotoDailyTrendVo item = dailyMap.get(user.getCreateTime().toLocalDate());
            if (item != null) {
                item.setNewUserCount(item.getNewUserCount() + 1);
            }
        }

        List<PhotoRepairRecord> repairRecords = photoRepairRecordService.list(new LambdaQueryWrapper<PhotoRepairRecord>()
                .ge(PhotoRepairRecord::getCreateTime, rangeStart)
                .lt(PhotoRepairRecord::getCreateTime, rangeEnd));
        for (PhotoRepairRecord record : repairRecords) {
            if (record.getCreateTime() == null) {
                continue;
            }
            PhotoDailyTrendVo item = dailyMap.get(record.getCreateTime().toLocalDate());
            if (item != null) {
                item.setRepairCount(item.getRepairCount() + 1);
            }
        }

        Map<String, Integer> statusCountMap = new HashMap<>();
        for (PhotoOrderStatusEnum statusEnum : PhotoOrderStatusEnum.values()) {
            statusCountMap.put(statusEnum.getCode(), 0);
        }
        List<PhotoOrder> allOrders = photoOrderService.list(new LambdaQueryWrapper<PhotoOrder>()
                .select(PhotoOrder::getOrderStatus));
        for (PhotoOrder order : allOrders) {
            if (StringUtils.isBlank(order.getOrderStatus())) {
                continue;
            }
            statusCountMap.merge(order.getOrderStatus(), 1, Integer::sum);
        }

        List<PhotoOrderStatusStatVo> statusStats = new ArrayList<>();
        appendStatusStat(statusStats, statusCountMap, "pending_pay", "待支付");
        appendStatusStat(statusStats, statusCountMap, "paid", "已支付");
        appendStatusStat(statusStats, statusCountMap, "processing", "处理中");
        appendStatusStat(statusStats, statusCountMap, "doing", "制作中");
        appendStatusStat(statusStats, statusCountMap, "shipped", "已发货");
        int completedCount = statusCountMap.getOrDefault("completed", 0) + statusCountMap.getOrDefault("done", 0);
        if (completedCount > 0) {
            PhotoOrderStatusStatVo completed = new PhotoOrderStatusStatVo();
            completed.setStatus("completed");
            completed.setLabel("已完成");
            completed.setCount(completedCount);
            statusStats.add(completed);
        }
        appendStatusStat(statusStats, statusCountMap, "canceled", "已取消");
        appendStatusStat(statusStats, statusCountMap, "refunded", "已退款");

        PhotoBusinessTrendVo vo = new PhotoBusinessTrendVo();
        vo.setDailyTrends(new ArrayList<>(dailyMap.values()));
        vo.setOrderStatusStats(statusStats.stream()
                .filter(item -> item.getCount() != null && item.getCount() > 0)
                .collect(Collectors.toList()));
        return vo;
    }

    private void appendStatusStat(List<PhotoOrderStatusStatVo> stats, Map<String, Integer> countMap, String status, String label) {
        int count = countMap.getOrDefault(status, 0);
        if (count <= 0) {
            return;
        }
        PhotoOrderStatusStatVo item = new PhotoOrderStatusStatVo();
        item.setStatus(status);
        item.setLabel(label);
        item.setCount(count);
        stats.add(item);
    }

    @Override
    public IPage<PhotoInviteManageVo> inviteFriendPage(PhotoInviteFriendPageBo bo) {
        List<Long> inviterUserIds = resolveUserIdsByPhone(bo.getInviterPhone());
        List<Long> inviteeUserIds = resolveUserIdsByPhone(bo.getInviteePhone());
        if (inviterUserIds != null && inviterUserIds.isEmpty()) {
            return emptyInvitePage(bo);
        }
        if (inviteeUserIds != null && inviteeUserIds.isEmpty()) {
            return emptyInvitePage(bo);
        }
        Page<PhotoInviteFriend> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoInviteFriend> wrapper = new LambdaQueryWrapper<PhotoInviteFriend>()
                .in(inviterUserIds != null, PhotoInviteFriend::getInviterUserId, inviterUserIds)
                .in(inviteeUserIds != null, PhotoInviteFriend::getInviteeUserId, inviteeUserIds)
                .eq(StringUtils.isNotBlank(bo.getChannel()), PhotoInviteFriend::getChannel, StringUtils.trimToEmpty(bo.getChannel()))
                .orderByDesc(PhotoInviteFriend::getCreateTime);
        IPage<PhotoInviteFriend> dataPage = photoInviteFriendService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(this::toInviteManageVo).collect(Collectors.toList()));
    }

    @Override
    public void updatePrintMakingStatus(PhotoOrderPrintStatusBo bo) {
        PhotoOrder order = photoOrderService.getById(bo.getId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            throw new BizException("仅冲印订单支持更新制作状态");
        }
        if (!PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())) {
            throw new BizException("仅制作中的冲印订单可更新制作状态");
        }
        PrintMakingStatusEnum status = PrintMakingStatusEnum.fromCode(bo.getLogisticsStatus());
        if (status == null) {
            throw new BizException("制作状态无效");
        }
        order.setLogisticsStatus(status.getCode());
        photoOrderService.updateById(order);
    }

    private IPage<PhotoInviteManageVo> emptyInvitePage(PhotoInviteFriendPageBo bo) {
        Page<PhotoInviteManageVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }

    private List<Long> resolveUserIdsByPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return null;
        }
        List<UserEntity> users = userService.list(new LambdaQueryWrapper<UserEntity>()
                .like(UserEntity::getPhone, StringUtils.trimToEmpty(phone)));
        if (users.isEmpty()) {
            return Collections.emptyList();
        }
        return users.stream().map(UserEntity::getUserId).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private PhotoInviteManageVo toInviteManageVo(PhotoInviteFriend item) {
        PhotoInviteManageVo vo = new PhotoInviteManageVo();
        vo.setId(item.getId());
        vo.setInviterUserId(item.getInviterUserId());
        vo.setInviteeUserId(item.getInviteeUserId());
        vo.setInviteeNickname(item.getNickname());
        vo.setChannel(item.getChannel());
        vo.setStatus(item.getStatus());
        vo.setRewardText(item.getRewardText());
        vo.setInvitedAt(item.getCreateTime());
        UserEntity inviter = item.getInviterUserId() != null ? userService.getById(item.getInviterUserId()) : null;
        if (inviter != null) {
            vo.setInviterNickname(inviter.getUserName());
            vo.setInviterPhone(inviter.getPhone());
            vo.setInviterInvitationCode(inviter.getInvitationCode());
        }
        UserEntity invitee = item.getInviteeUserId() != null ? userService.getById(item.getInviteeUserId()) : null;
        if (invitee != null) {
            vo.setInviteeNickname(StringUtils.defaultIfBlank(invitee.getUserName(), item.getNickname()));
            vo.setInviteePhone(invitee.getPhone());
        }
        return vo;
    }

    @Override
    public void refundOrder(PhotoOrderRefundBo bo) {
        long pendingCount = photoOrderRefundApplyService.count(new LambdaQueryWrapper<PhotoOrderRefundApply>()
                .eq(PhotoOrderRefundApply::getOrderId, bo.getId())
                .eq(PhotoOrderRefundApply::getStatus, "pending"));
        if (pendingCount > 0) {
            throw new BizException("该订单有待审核的退款申请，请先在售后管理中处理");
        }
        photoOrderRefundService.refundOrder(bo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processFeedback(PhotoFeedbackProcessBo bo) {
        PhotoFeedback feedback = photoFeedbackService.getById(bo.getId());
        if (feedback == null) {
            throw new BizException("反馈不存在");
        }
        feedback.setStatus(bo.getStatus());
        if (StringUtils.isNotBlank(bo.getReply())) {
            feedback.setReply(bo.getReply().trim());
            feedback.setReplyTime(LocalDateTime.now());
        }
        photoFeedbackService.updateById(feedback);
        if (feedback.getUserId() != null && StringUtils.isNotBlank(feedback.getReply())) {
            photoUserNotifyService.notifyFeedbackReply(feedback.getUserId(), feedback.getId(), feedback.getReply());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdatePrintStatusByRecords(PhotoRecordBatchPrintBo bo) {
        PrintMakingStatusEnum status = PrintMakingStatusEnum.fromCode(bo.getPrintMakingStatus());
        if (status == null) {
            throw new BizException("冲印状态无效");
        }
        int updated = 0;
        for (Long recordId : bo.getRecordIds()) {
            if (recordId == null) {
                continue;
            }
            PhotoOrder order = photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                    .eq(PhotoOrder::getRepairRecordId, recordId)
                    .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                    .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.DOING.getCode())
                    .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
            if (order == null) {
                continue;
            }
            order.setLogisticsStatus(status.getCode());
            photoOrderService.updateById(order);
            updated++;
        }
        if (updated == 0) {
            throw new BizException("所选记录均无制作中的冲印订单");
        }
    }
}
