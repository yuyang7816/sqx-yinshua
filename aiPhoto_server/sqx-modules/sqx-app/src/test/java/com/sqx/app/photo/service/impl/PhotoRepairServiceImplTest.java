package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoInviteRewardService;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.db.service.IPhotoRepairRecordService;
import com.sqx.app.photo.db.service.IPhotoRepairTaskService;
import com.sqx.app.photo.db.service.IPhotoReviewService;
import com.sqx.app.photo.db.service.IPhotoServiceProductService;
import com.sqx.app.photo.domain.bo.CreateRepairTaskBo;
import com.sqx.app.photo.domain.bo.RepairPersistResultBo;
import com.sqx.app.photo.domain.entity.PhotoInviteReward;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.entity.PhotoRepairRecord;
import com.sqx.app.photo.domain.entity.PhotoRepairTask;
import com.sqx.app.photo.domain.entity.PhotoServiceProduct;
import com.sqx.app.photo.domain.vo.RepairTaskVo;
import com.sqx.app.photo.domain.vo.SaveOriginVo;
import com.sqx.app.photo.domain.bo.RepairRecordPageBo;
import com.sqx.app.photo.domain.vo.RepairRecordVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.enums.RepairTaskStatusEnum;
import com.sqx.app.photo.service.PhotoRepairAsyncExecutor;
import com.sqx.app.utils.WeatherAiService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoRepairServiceImplTest {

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
    private IPhotoInviteRewardService photoInviteRewardService;
    @Mock
    private IUserService userService;
    @Mock
    private PhotoRepairAsyncExecutor photoRepairAsyncExecutor;
    @Mock
    private WeatherAiService weatherAiService;

    @InjectMocks
    private PhotoRepairServiceImpl service;

    @Test
    void createTask_shouldCreateTaskAndRecord() {
        PhotoServiceProduct product = buildService();
        when(photoServiceProductService.getById(1L)).thenReturn(product);

        CreateRepairTaskBo bo = new CreateRepairTaskBo();
        bo.setServiceId(1L);
        bo.setOriginUrl("https://oss.example.com/origin.jpg");

        RepairTaskVo vo = service.createTask(1L, bo);

        verify(photoRepairTaskService).save(any(PhotoRepairTask.class));
        verify(photoRepairRecordService).save(any(PhotoRepairRecord.class));
        verify(photoRepairAsyncExecutor).processRepairAsync(any(), eq("repair prompt"));
        assertTrue(vo.getNeedRepairOrder());
        assertEquals(1L, vo.getServiceId());
    }

    @Test
    void createTask_shouldRejectOfflineService() {
        PhotoServiceProduct product = buildService();
        product.setStatus(0);
        when(photoServiceProductService.getById(1L)).thenReturn(product);

        CreateRepairTaskBo bo = new CreateRepairTaskBo();
        bo.setServiceId(1L);
        bo.setOriginUrl("https://oss.example.com/origin.jpg");

        assertThrows(com.sqx.common.core.exception.BizException.class, () -> service.createTask(1L, bo));
    }

    @Test
    void getTaskStatus_shouldRejectMissingTask() {
        when(photoRepairTaskService.getById(99L)).thenReturn(null);
        assertThrows(com.sqx.common.core.exception.BizException.class, () -> service.getTaskStatus(1L, 99L));
    }

    @Test
    void persistClientResult_shouldRejectTempUrl() {
        PhotoRepairTask task = buildTask();
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        when(photoRepairRecordService.getOne(any(LambdaQueryWrapper.class))).thenReturn(buildRecord());
        when(weatherAiService.isTempAiImageUrl("https://temp.ai/img.jpg")).thenReturn(true);

        RepairPersistResultBo bo = new RepairPersistResultBo();
        bo.setTaskId(1L);
        bo.setResultUrl("https://temp.ai/img.jpg");

        assertThrows(com.sqx.common.core.exception.BizException.class, () -> service.persistClientResult(1L, bo));
    }

    @Test
    void saveOrigin_shouldUseVipBenefit() {
        PhotoRepairRecord record = buildRecord();
        when(photoRepairRecordService.getById(1L)).thenReturn(record);
        UserEntity user = new UserEntity();
        user.setUserId(1L);
        user.setIsVip(1);
        user.setVipExpireTime(LocalDateTime.now().plusDays(1));
        when(userService.getById(1L)).thenReturn(user);

        SaveOriginVo vo = service.saveOrigin(1L, 1L);

        assertTrue(vo.getSaved());
        assertTrue(vo.getVipBenefit());
        verify(photoRepairRecordService).updateById(record);
    }

    @Test
    void saveOrigin_shouldRequirePayWhenNoBenefit() {
        PhotoRepairRecord record = buildRecord();
        when(photoRepairRecordService.getById(1L)).thenReturn(record);
        when(userService.getById(1L)).thenReturn(new UserEntity());
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(photoOrderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        SaveOriginVo vo = service.saveOrigin(1L, 1L);

        assertFalse(vo.getSaved());
        assertTrue(vo.getNeedPay());
    }

    @Test
    void saveOrigin_shouldUseInviteReward() {
        PhotoRepairRecord record = buildRecord();
        when(photoRepairRecordService.getById(1L)).thenReturn(record);
        when(userService.getById(1L)).thenReturn(new UserEntity());
        PhotoInviteReward reward = new PhotoInviteReward();
        reward.setRewardTimes(1);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(reward);

        SaveOriginVo vo = service.saveOrigin(1L, 1L);

        assertTrue(vo.getSaved());
        assertTrue(vo.getUseReward());
        verify(photoInviteRewardService).updateById(reward);
    }

    @Test
    void retryTask_shouldResetAndDispatch() {
        PhotoRepairTask task = buildTask();
        PhotoServiceProduct product = buildService();
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        when(photoServiceProductService.getById(1L)).thenReturn(product);

        service.retryTask(1L);

        assertEquals(RepairTaskStatusEnum.PROCESSING.getCode(), task.getStatus());
        verify(photoRepairAsyncExecutor).processRepairAsync(1L, "repair prompt");
    }

    @Test
    void getTaskStatus_shouldReturnTaskVo() {
        PhotoRepairTask task = buildTask();
        PhotoRepairRecord record = buildRecord();
        PhotoServiceProduct product = buildService();
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        when(photoRepairRecordService.getOne(any(LambdaQueryWrapper.class))).thenReturn(record);
        when(photoServiceProductService.getById(1L)).thenReturn(product);

        RepairTaskVo vo = service.getTaskStatus(1L, 1L);

        assertEquals(1L, vo.getTaskId());
        assertEquals("老照片修复", vo.getServiceName());
    }

    @Test
    void recordInfo_shouldRejectMissingRecord() {
        when(photoRepairRecordService.getById(99L)).thenReturn(null);
        assertThrows(com.sqx.common.core.exception.BizException.class, () -> service.recordInfo(1L, 99L));
    }

    @Test
    void saveOrigin_shouldReturnAlreadySaved() {
        PhotoRepairRecord record = buildRecord();
        record.setSavedFlag(1);
        when(photoRepairRecordService.getById(1L)).thenReturn(record);

        SaveOriginVo vo = service.saveOrigin(1L, 1L);

        assertTrue(vo.getSaved());
        assertEquals("该结果已保存", vo.getMessage());
    }

    @Test
    void saveOrigin_shouldUsePaidRepairOrder() {
        PhotoRepairRecord record = buildRecord();
        when(photoRepairRecordService.getById(1L)).thenReturn(record);
        when(userService.getById(1L)).thenReturn(new UserEntity());
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        PhotoOrder paidOrder = new PhotoOrder();
        paidOrder.setOrderStatus(PhotoOrderStatusEnum.DONE.getCode());
        when(photoOrderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(paidOrder);

        SaveOriginVo vo = service.saveOrigin(1L, 1L);

        assertTrue(vo.getSaved());
        assertEquals("修复服务已支付，保存成功", vo.getMessage());
    }

    @Test
    void persistClientResult_shouldPersistValidUrl() {
        PhotoRepairTask task = buildTask();
        PhotoRepairRecord record = buildRecord();
        when(photoRepairTaskService.getById(1L)).thenReturn(task);
        when(photoRepairRecordService.getOne(any(LambdaQueryWrapper.class))).thenReturn(record);
        when(weatherAiService.isTempAiImageUrl("https://oss.example.com/result.jpg")).thenReturn(false);

        RepairPersistResultBo bo = new RepairPersistResultBo();
        bo.setTaskId(1L);
        bo.setResultUrl("https://oss.example.com/result.jpg");
        service.persistClientResult(1L, bo);

        assertEquals("https://oss.example.com/result.jpg", record.getResultUrl());
        verify(photoRepairRecordService).updateById(record);
    }

    @Test
    void recordPage_shouldReturnEmptyPage() {
        RepairRecordPageBo bo = new RepairRecordPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        Page<PhotoRepairRecord> emptyPage = new Page<>(1, 10, 0);
        emptyPage.setRecords(java.util.Collections.emptyList());
        when(photoOrderService.list(any(LambdaQueryWrapper.class))).thenReturn(java.util.Collections.emptyList());
        when(photoRepairRecordService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(emptyPage);

        com.baomidou.mybatisplus.core.metadata.IPage<RepairRecordVo> page = service.recordPage(1L, bo);

        assertTrue(page.getRecords().isEmpty());
    }

    private PhotoServiceProduct buildService() {
        PhotoServiceProduct product = new PhotoServiceProduct();
        product.setId(1L);
        product.setStatus(1);
        product.setServiceName("老照片修复");
        product.setPrice(new BigDecimal("9.90"));
        product.setAiPrompt("repair prompt");
        return product;
    }

    private PhotoRepairTask buildTask() {
        PhotoRepairTask task = new PhotoRepairTask();
        task.setId(1L);
        task.setUserId(1L);
        task.setServiceId(1L);
        task.setStatus(RepairTaskStatusEnum.SUCCESS.getCode());
        task.setOriginUrl("https://oss.example.com/origin.jpg");
        return task;
    }

    private PhotoRepairRecord buildRecord() {
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(1L);
        record.setUserId(1L);
        record.setTaskId(1L);
        record.setSavedFlag(0);
        record.setRecordStatus("normal");
        return record;
    }
}
