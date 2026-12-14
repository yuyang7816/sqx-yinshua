package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.db.service.IPhotoFeedbackService;
import com.sqx.app.photo.db.service.IPhotoOrderRefundApplyService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.photo.domain.vo.PhotoAdminNotifyVo;
import com.sqx.app.photo.service.PhotoCsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoManageServiceImplNotifyTest {

    @Mock
    private PhotoCsService photoCsService;
    @Mock
    private IPhotoOrderService photoOrderService;
    @Mock
    private IPhotoFeedbackService photoFeedbackService;
    @Mock
    private IPhotoOrderRefundApplyService photoOrderRefundApplyService;
    @Mock
    private IWithdrawRecordService iWithdrawRecordService;

    @InjectMocks
    private PhotoManageServiceImpl photoManageService;

    @Test
    void notifyCounts_shouldAggregateAllPendingItems() {
        when(photoCsService.getAdminUnreadCount()).thenReturn(3);
        when(photoOrderService.count(any(LambdaQueryWrapper.class))).thenReturn(2L);
        when(photoFeedbackService.count(any(LambdaQueryWrapper.class))).thenReturn(4L);
        when(photoOrderRefundApplyService.count(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(iWithdrawRecordService.count(any(LambdaQueryWrapper.class))).thenReturn(5L);

        PhotoAdminNotifyVo vo = photoManageService.notifyCounts();

        assertEquals(3, vo.getCsUnreadCount());
        assertEquals(2, vo.getPendingOrderCount());
        assertEquals(4, vo.getPendingFeedbackCount());
        assertEquals(1, vo.getPendingRefundApplyCount());
        assertEquals(5, vo.getPendingWithdrawCount());
    }

    @Test
    void notifyCounts_shouldAggregateCsUnreadAndPendingOrders() {
        when(photoCsService.getAdminUnreadCount()).thenReturn(3);
        when(photoOrderService.count(any(LambdaQueryWrapper.class))).thenReturn(2L);
        when(photoFeedbackService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(photoOrderRefundApplyService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(iWithdrawRecordService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoAdminNotifyVo vo = photoManageService.notifyCounts();

        assertEquals(3, vo.getCsUnreadCount());
        assertEquals(2, vo.getPendingOrderCount());
    }
}
