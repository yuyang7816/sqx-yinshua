package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.db.service.IPhotoRepairRecordService;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.entity.PhotoRepairRecord;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoOrderPayServiceTest {

    @Mock
    private IPhotoOrderService photoOrderService;
    @Mock
    private IVipPlanService vipPlanService;
    @Mock
    private IUserService userService;
    @Mock
    private IPhotoRepairRecordService photoRepairRecordService;
    @Mock
    private com.sqx.app.photo.service.PhotoWalletLedgerService photoWalletLedgerService;
    @Mock
    private com.sqx.app.photo.service.PhotoUserNotifyService photoUserNotifyService;

    @InjectMocks
    private PhotoOrderPayService photoOrderPayService;

    @Test
    void validateBeforePay_shouldRejectMismatchedAmount() {
        PhotoOrder order = new PhotoOrder();
        order.setOrderNo("O001");
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        order.setPayAmount(new BigDecimal("9.90"));
        when(photoOrderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(order);

        BusinessParam param = new BusinessParam();
        param.setOrderNo("O001");
        param.setBusinessType(BusinessType.REPAIR.getCode());
        param.setAmount(new BigDecimal("8.00"));

        assertThrows(BizException.class, () -> photoOrderPayService.validateBeforePay(param));
    }

    @Test
    void applyPaySuccess_shouldActivateVip() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setOrderType(PhotoOrderTypeEnum.VIP.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setUserId(1L);
        order.setVipPlanId(5L);
        VipPlan plan = new VipPlan();
        plan.setId(5L);
        plan.setMonth(1);
        UserEntity user = new UserEntity();
        user.setUserId(1L);
        user.setIsVip(0);
        when(vipPlanService.getById(5L)).thenReturn(plan);
        when(userService.getById(1L)).thenReturn(user);

        photoOrderPayService.applyPaySuccess(order, "wechat", "T001");

        verify(photoOrderService).updateById(order);
        verify(userService).updateById(user);
        assertEquals(1, user.getIsVip());
        assertEquals(2, user.getUserType());
        assertNotNull(user.getVipExpireTime());
    }

    @Test
    void applyPaySuccess_shouldGrantPrintSaveBenefit() {
        PhotoOrder order = new PhotoOrder();
        order.setId(2L);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setRepairRecordId(10L);
        order.setRemark("冲印规格:6寸×1|含数字保存");
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(10L);
        record.setSavedFlag(0);
        when(photoRepairRecordService.getById(10L)).thenReturn(record);

        photoOrderPayService.applyPaySuccess(order, "wechat", null);

        assertEquals(PhotoOrderStatusEnum.DOING.getCode(), order.getOrderStatus());
        assertEquals("pending_make", order.getLogisticsStatus());
        assertEquals(1, record.getSavedFlag());
        verify(photoRepairRecordService).updateById(record);
    }

    @Test
    void validateBeforePay_shouldRejectMissingOrderNo() {
        BusinessParam param = new BusinessParam();
        assertThrows(BizException.class, () -> photoOrderPayService.validateBeforePay(param));
    }

    @Test
    void applyPaySuccess_shouldCompleteRepairOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(3L);
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());

        photoOrderPayService.applyPaySuccess(order, "ali", "T002");

        assertEquals(PhotoOrderStatusEnum.DONE.getCode(), order.getOrderStatus());
        assertEquals("paid", order.getPayStatus());
        verify(photoOrderService).updateById(order);
    }

    @Test
    void applyPaySuccess_shouldSetGenericPaidStatus() {
        PhotoOrder order = new PhotoOrder();
        order.setId(4L);
        order.setOrderType("other");
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());

        photoOrderPayService.applyPaySuccess(order, "ali", null);

        assertEquals(PhotoOrderStatusEnum.PAID.getCode(), order.getOrderStatus());
    }

    @Test
    void getByOrderNo_shouldReturnNullForBlank() {
        assertNull(photoOrderPayService.getByOrderNo(""));
    }

    @Test
    void updatePayMeta_shouldIgnoreNullOrder() {
        photoOrderPayService.updatePayMeta(null);
        verify(photoOrderService, never()).updateById(any(PhotoOrder.class));
    }

    @Test
    void applyPaySuccess_shouldIgnoreWhenAlreadyPaid() {
        PhotoOrder order = new PhotoOrder();
        order.setOrderStatus(PhotoOrderStatusEnum.DONE.getCode());
        photoOrderPayService.applyPaySuccess(order, "wechat", null);
        verify(photoOrderService, never()).updateById(any(PhotoOrder.class));
    }
}
