package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.PhotoOrderShipBo;
import com.sqx.app.photo.domain.bo.PhotoReviewAuditBo;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.enums.ReviewStatusEnum;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoManageServiceImplReviewTest {

    @Mock
    private IPhotoReviewService photoReviewService;
    @Mock
    private IPhotoCaseDisplayService photoCaseDisplayService;
    @Mock
    private IPhotoRepairRecordService photoRepairRecordService;
    @Mock
    private IPhotoServiceProductService photoServiceProductService;
    @Mock
    private IPhotoOrderService photoOrderService;

    @InjectMocks
    private PhotoManageServiceImpl photoManageService;

    @Test
    void auditReview_shouldSyncApprovedRecommendToCasePool() {
        PhotoReview review = new PhotoReview();
        review.setId(1L);
        review.setContent("修复效果满意");
        review.setReviewLevel("satisfied");
        review.setReviewLabel("非常满意");
        review.setRepairRecordId(10L);
        review.setServiceId(2L);
        when(photoReviewService.getById(1L)).thenReturn(review);
        when(photoCaseDisplayService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null, null);
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setOriginUrl("before.jpg");
        record.setResultUrl("after.jpg");
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        PhotoServiceProduct service = new PhotoServiceProduct();
        service.setServiceName("老照片修复");
        when(photoServiceProductService.getById(2L)).thenReturn(service);

        PhotoReviewAuditBo bo = new PhotoReviewAuditBo();
        bo.setId(1L);
        bo.setStatus(ReviewStatusEnum.APPROVED.getCode());
        bo.setRecommendFlag(1);
        photoManageService.auditReview(bo);

        verify(photoReviewService).updateById(review);
        verify(photoCaseDisplayService).save(any(PhotoCaseDisplay.class));
    }

    @Test
    void auditReview_shouldHideCaseWhenNotRecommended() {
        PhotoReview review = new PhotoReview();
        review.setId(1L);
        review.setStatus(ReviewStatusEnum.APPROVED.getCode());
        review.setRecommendFlag(1);
        PhotoCaseDisplay existing = new PhotoCaseDisplay();
        existing.setId(100L);
        existing.setStatus(1);
        when(photoReviewService.getById(1L)).thenReturn(review);
        when(photoCaseDisplayService.getOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

        PhotoReviewAuditBo bo = new PhotoReviewAuditBo();
        bo.setId(1L);
        bo.setStatus(ReviewStatusEnum.REJECTED.getCode());
        photoManageService.auditReview(bo);

        ArgumentCaptor<PhotoCaseDisplay> captor = ArgumentCaptor.forClass(PhotoCaseDisplay.class);
        verify(photoCaseDisplayService).updateById(captor.capture());
        assertEquals(0, captor.getValue().getStatus());
    }

    @Test
    void deleteReview_shouldRemoveCaseDisplay() {
        PhotoReview review = new PhotoReview();
        review.setId(1L);
        PhotoCaseDisplay existing = new PhotoCaseDisplay();
        existing.setId(100L);
        existing.setStatus(1);
        when(photoReviewService.getById(1L)).thenReturn(review);
        when(photoCaseDisplayService.getOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

        photoManageService.deleteReview(1L);

        verify(photoReviewService).removeById(1L);
        verify(photoCaseDisplayService).updateById(existing);
        assertEquals(0, existing.getStatus());
    }

    @Test
    void shipPrintOrder_shouldUpdateLogistics() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        PhotoOrderShipBo bo = new PhotoOrderShipBo();
        bo.setId(1L);
        bo.setLogisticsCompany("顺丰速运");
        bo.setLogisticsNo("SF1234567890");
        photoManageService.shipPrintOrder(bo);

        assertEquals(PhotoOrderStatusEnum.SHIPPED.getCode(), order.getOrderStatus());
        assertEquals("shipped", order.getLogisticsStatus());
        verify(photoOrderService).updateById(order);
    }

    @Test
    void shipPrintOrder_shouldRejectNonPrintOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        when(photoOrderService.getById(1L)).thenReturn(order);

        PhotoOrderShipBo bo = new PhotoOrderShipBo();
        bo.setId(1L);
        bo.setLogisticsCompany("顺丰");
        bo.setLogisticsNo("SF001");

        assertThrows(BizException.class, () -> photoManageService.shipPrintOrder(bo));
    }
}
