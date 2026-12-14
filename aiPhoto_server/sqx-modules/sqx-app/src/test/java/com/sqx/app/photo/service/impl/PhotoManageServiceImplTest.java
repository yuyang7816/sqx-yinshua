package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.domain.vo.*;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.enums.RepairTaskStatusEnum;
import com.sqx.app.photo.service.*;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoManageServiceImplTest {

    @Mock
    private IPhotoServiceProductService photoServiceProductService;
    @Mock
    private IPhotoRepairTaskService photoRepairTaskService;
    @Mock
    private IPhotoRepairRecordService photoRepairRecordService;
    @Mock
    private IPhotoOrderService photoOrderService;
    @Mock
    private IPhotoReviewService photoReviewService;
    @Mock
    private IPhotoFeedbackService photoFeedbackService;
    @Mock
    private IPhotoCaseDisplayService photoCaseDisplayService;
    @Mock
    private IPhotoContentConfigService photoContentConfigService;
    @Mock
    private PhotoRepairService photoRepairService;
    @Mock
    private PhotoOrderService photoOrderBizService;
    @Mock
    private PhotoRepairAsyncExecutor photoRepairAsyncExecutor;
    @Mock
    private IUserService userService;
    @Mock
    private PhotoCsService photoCsService;
    @Mock
    private IPhotoInviteFriendService photoInviteFriendService;
    @Mock
    private PhotoOrderRefundService photoOrderRefundService;
    @Mock
    private PhotoUserNotifyService photoUserNotifyService;
    @Mock
    private IPhotoOrderRefundApplyService photoOrderRefundApplyService;
    @Mock
    private com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService iWithdrawRecordService;

    @InjectMocks
    private PhotoManageServiceImpl service;

    private PhotoRepairTask task;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        task = new PhotoRepairTask();
        task.setId(1L);
        task.setUserId(10L);
        task.setServiceId(2L);
        task.setTaskNo("T001");
        task.setStatus(RepairTaskStatusEnum.FAILED.getCode());
        task.setOriginUrl("origin.jpg");

        user = new UserEntity();
        user.setUserId(10L);
        user.setUserName("张三");
        user.setPhone("13800000000");
    }

    @Test
    void taskPage_shouldReturnEmptyWhenUserFilterMiss() {
        PhotoRepairTaskPageBo bo = new PhotoRepairTaskPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserPhone("999");
        when(userService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

        IPage<RepairTaskVo> page = service.taskPage(bo);

        assertEquals(0, page.getTotal());
    }

    @Test
    void taskInfo_shouldThrowWhenMissing() {
        when(photoRepairTaskService.getById(99L)).thenReturn(null);
        assertThrows(BizException.class, () -> service.taskInfo(99L));
    }

    @Test
    void taskInfo_shouldFillUserInfo() {
        RepairTaskVo taskVo = new RepairTaskVo();
        taskVo.setTaskId(1L);
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        when(photoRepairService.getTaskStatus(null, 1L)).thenReturn(taskVo);
        when(userService.getById(10L)).thenReturn(user);
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(100L);
        when(photoRepairRecordService.getOne(any(Wrapper.class))).thenReturn(record);

        RepairTaskVo vo = service.taskInfo(1L);

        assertEquals("张三", vo.getUserName());
        assertEquals(100L, vo.getRecordId());
    }

    @Test
    void saveService_shouldPersistProduct() {
        PhotoServiceProductSaveBo bo = new PhotoServiceProductSaveBo();
        bo.setServiceName("老照片修复");
        service.saveService(bo);
        verify(photoServiceProductService).save(any(PhotoServiceProduct.class));
    }

    @Test
    void updateService_shouldRejectMissingService() {
        PhotoServiceProductUpdateBo bo = new PhotoServiceProductUpdateBo();
        bo.setId(1L);
        when(photoServiceProductService.getById(1L)).thenReturn(null);
        assertThrows(BizException.class, () -> service.updateService(bo));
    }

    @Test
    void serviceInfo_shouldThrowWhenMissing() {
        when(photoServiceProductService.getById(1L)).thenReturn(null);
        assertThrows(BizException.class, () -> service.serviceInfo(1L));
    }

    @Test
    void servicePage_shouldMapVoFields() {
        PhotoServiceProductPageBo bo = new PhotoServiceProductPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        PhotoServiceProduct product = new PhotoServiceProduct();
        product.setServiceName("上色");
        product.setServiceDesc("智能上色");
        product.setBgColor("#fff");
        Page<PhotoServiceProduct> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(product));
        when(photoServiceProductService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);

        PhotoServiceProductVo vo = service.servicePage(bo).getRecords().get(0);

        assertEquals("上色", vo.getTitle());
        assertEquals("#fff", vo.getBg());
    }

    @Test
    void completeOrder_shouldRejectPrintOrderInDoing() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        assertThrows(BizException.class, () -> service.completeOrder(1L));
    }

    @Test
    void completeOrder_shouldCompleteRepairOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        service.completeOrder(1L);

        assertEquals(PhotoOrderStatusEnum.DONE.getCode(), order.getOrderStatus());
        verify(photoOrderService).updateById(order);
    }

    @Test
    void closeOrder_shouldRejectNonPendingOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        assertThrows(BizException.class, () -> service.closeOrder(1L));
    }

    @Test
    void closeOrder_shouldCancelPendingOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        service.closeOrder(1L);

        assertEquals(PhotoOrderStatusEnum.CANCELED.getCode(), order.getOrderStatus());
        verify(photoUserNotifyService).notifyOrderCanceled(order);
    }

    @Test
    void retryTask_shouldRestartAsyncRepair() {
        PhotoServiceProduct serviceProduct = new PhotoServiceProduct();
        serviceProduct.setAiPrompt("repair prompt");
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        when(photoServiceProductService.getById(2L)).thenReturn(serviceProduct);

        service.retryTask(1L);

        assertEquals(RepairTaskStatusEnum.PROCESSING.getCode(), task.getStatus());
        verify(photoRepairAsyncExecutor).processRepairAsync(1L, "repair prompt");
    }

    @Test
    void markTaskSuccess_shouldUpdateRecordAndNotify() {
        task.setResultUrl("result.jpg");
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(100L);
        record.setTitle("家庭合影");
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        when(photoRepairRecordService.getOne(any(Wrapper.class))).thenReturn(record);

        service.markTaskSuccess(1L);

        assertEquals(RepairTaskStatusEnum.SUCCESS.getCode(), task.getStatus());
        assertEquals("result.jpg", record.getResultUrl());
        verify(photoUserNotifyService).notifyRepairDone(10L, 100L, "家庭合影");
    }

    @Test
    void markTaskFailed_shouldNotifyUser() {
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(100L);
        when(photoRepairRecordService.getOne(any(Wrapper.class))).thenReturn(record);

        PhotoTaskFailBo bo = new PhotoTaskFailBo();
        bo.setId(1L);
        bo.setFailReason("AI处理失败");
        service.markTaskFailed(bo);

        assertEquals(RepairTaskStatusEnum.FAILED.getCode(), task.getStatus());
        verify(photoUserNotifyService).notifyRepairFailed(10L, 100L, "AI处理失败");
    }

    @Test
    void recordInfo_shouldThrowWhenMissing() {
        when(photoRepairRecordService.getById(1L)).thenReturn(null);
        assertThrows(BizException.class, () -> service.recordInfo(1L));
    }

    @Test
    void getContentByCode_shouldReturnNullForBlankCode() {
        assertEquals(null, service.getContentByCode("  "));
    }

    @Test
    void businessReport_shouldAggregateCounts() {
        PhotoOrder paidOrder = new PhotoOrder();
        paidOrder.setPayAmount(new BigDecimal("10"));
        paidOrder.setPayTime(java.time.LocalDateTime.now());
        when(userService.count(any())).thenReturn(5L);
        when(photoRepairRecordService.count()).thenReturn(8L);
        when(photoOrderService.count(any())).thenReturn(3L);
        when(photoInviteFriendService.count()).thenReturn(2L);
        when(photoOrderService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(paidOrder));

        PhotoBusinessReportVo vo = service.businessReport();

        assertEquals(5, vo.getAppUserTotal());
        assertEquals(8, vo.getRepairRecordTotal());
        assertEquals(new BigDecimal("10"), vo.getPaidAmountTotal());
    }

    @Test
    void processFeedback_shouldNotifyWhenReplyProvided() {
        PhotoFeedback feedback = new PhotoFeedback();
        feedback.setId(1L);
        feedback.setUserId(10L);
        when(photoFeedbackService.getById(1L)).thenReturn(feedback);

        PhotoFeedbackProcessBo bo = new PhotoFeedbackProcessBo();
        bo.setId(1L);
        bo.setStatus("done");
        bo.setReply(" 已处理 ");
        service.processFeedback(bo);

        assertEquals("已处理", feedback.getReply());
        verify(photoUserNotifyService).notifyFeedbackReply(10L, 1L, "已处理");
    }

    @Test
    void updatePrintMakingStatus_shouldValidateOrderType() {
        PhotoOrder order = new PhotoOrder();
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        PhotoOrderPrintStatusBo bo = new PhotoOrderPrintStatusBo();
        bo.setId(1L);
        bo.setLogisticsStatus("printing");

        assertThrows(BizException.class, () -> service.updatePrintMakingStatus(bo));
    }

    @Test
    void batchUpdatePrintStatusByRecords_shouldRejectInvalidStatus() {
        PhotoRecordBatchPrintBo bo = new PhotoRecordBatchPrintBo();
        bo.setPrintMakingStatus("invalid");
        bo.setRecordIds(Collections.singletonList(1L));

        assertThrows(BizException.class, () -> service.batchUpdatePrintStatusByRecords(bo));
    }

    @Test
    void batchUpdatePrintStatusByRecords_shouldUpdateMatchingOrders() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
        when(photoOrderService.getOne(any(Wrapper.class))).thenReturn(order);

        PhotoRecordBatchPrintBo bo = new PhotoRecordBatchPrintBo();
        bo.setPrintMakingStatus("printing");
        bo.setRecordIds(Collections.singletonList(100L));

        service.batchUpdatePrintStatusByRecords(bo);

        assertEquals("printing", order.getLogisticsStatus());
        verify(photoOrderService).updateById(order);
    }

    @Test
    void refundOrder_shouldDelegateToRefundService() {
        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        when(photoOrderRefundApplyService.count(any())).thenReturn(0L);
        service.refundOrder(bo);
        verify(photoOrderRefundService).refundOrder(bo);
    }

    @Test
    void refundOrder_shouldRejectWhenPendingRefundApplyExists() {
        PhotoOrderRefundBo bo = new PhotoOrderRefundBo();
        bo.setId(1L);
        when(photoOrderRefundApplyService.count(any())).thenReturn(1L);
        assertThrows(BizException.class, () -> service.refundOrder(bo));
        verify(photoOrderRefundService, never()).refundOrder(any());
    }

    @Test
    void orderPage_shouldDelegateToBizService() {
        PhotoOrderPageBo bo = new PhotoOrderPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        Page<PhotoOrderVo> page = new Page<>(1, 10, 0);
        when(photoOrderBizService.page(null, bo)).thenReturn(page);

        assertEquals(0, service.orderPage(bo).getTotal());
    }

    @Test
    void saveCase_shouldCreateWhenIdMissing() {
        PhotoCaseSaveBo bo = new PhotoCaseSaveBo();
        bo.setTitle("案例标题");
        service.saveCase(bo);
        verify(photoCaseDisplayService).save(any(PhotoCaseDisplay.class));
        verify(photoCaseDisplayService, never()).updateById(any(PhotoCaseDisplay.class));
    }

    @Test
    void saveCase_shouldUpdateWhenIdPresent() {
        PhotoCaseSaveBo bo = new PhotoCaseSaveBo();
        bo.setId(1L);
        bo.setTitle("更新案例");
        service.saveCase(bo);
        verify(photoCaseDisplayService).updateById(any(PhotoCaseDisplay.class));
    }
}
