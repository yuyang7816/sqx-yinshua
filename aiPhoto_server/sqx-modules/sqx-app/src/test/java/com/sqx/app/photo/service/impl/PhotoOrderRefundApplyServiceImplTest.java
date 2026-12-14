package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoOrderRefundApplyService;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyAuditBo;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyBo;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyPageBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.entity.PhotoOrderRefundApply;
import com.sqx.app.photo.domain.vo.PhotoOrderRefundApplyVo;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.photo.service.PhotoOrderRefundService;
import com.sqx.common.core.exception.BizException;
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
class PhotoOrderRefundApplyServiceImplTest {

    @Mock
    private IPhotoOrderRefundApplyService photoOrderRefundApplyService;
    @Mock
    private IPhotoOrderService photoOrderService;
    @Mock
    private PhotoOrderRefundService photoOrderRefundService;
    @Mock
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;
    @Mock
    private IUserService userService;

    @InjectMocks
    private PhotoOrderRefundApplyServiceImpl service;

    @Test
    void apply_shouldRejectWhenOrderMissing() {
        PhotoOrderRefundApplyBo bo = new PhotoOrderRefundApplyBo();
        bo.setOrderId(1L);
        when(photoOrderService.getById(1L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.apply(1L, bo));
    }

    @Test
    void apply_shouldCreatePendingApply() {
        PhotoOrder order = paidRepairOrder(1L, 1L);
        when(photoOrderService.getById(1L)).thenReturn(order);
        when(photoOrderRefundApplyService.count(any())).thenReturn(0L);

        PhotoOrderRefundApplyBo bo = new PhotoOrderRefundApplyBo();
        bo.setOrderId(1L);
        bo.setReason(" 不想要了 ");
        service.apply(1L, bo);

        verify(photoOrderRefundApplyService).save(any(PhotoOrderRefundApply.class));
    }

    @Test
    void apply_shouldRejectWhenPendingExists() {
        PhotoOrder order = paidRepairOrder(1L, 1L);
        when(photoOrderService.getById(1L)).thenReturn(order);
        when(photoOrderRefundApplyService.count(any())).thenReturn(1L);

        PhotoOrderRefundApplyBo bo = new PhotoOrderRefundApplyBo();
        bo.setOrderId(1L);
        assertThrows(BizException.class, () -> service.apply(1L, bo));
    }

    @Test
    void page_shouldReturnEmptyWhenUserFilterMiss() {
        PhotoOrderRefundApplyPageBo bo = new PhotoOrderRefundApplyPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserPhone("000");
        when(userService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

        IPage<PhotoOrderRefundApplyVo> page = service.page(null, bo);
        assertEquals(0, page.getTotal());
    }

    @Test
    void page_shouldMapVoFields() {
        PhotoOrderRefundApply apply = new PhotoOrderRefundApply();
        apply.setId(1L);
        apply.setUserId(2L);
        apply.setOrderId(3L);
        apply.setOrderNo("NO001");
        apply.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        apply.setStatus("pending");

        Page<PhotoOrderRefundApply> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(apply));
        when(photoOrderRefundApplyService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);

        UserEntity user = new UserEntity();
        user.setUserId(2L);
        user.setUserName("测试");
        user.setPhone("13800000000");
        when(userService.getById(2L)).thenReturn(user);

        PhotoOrder order = paidRepairOrder(3L, 2L);
        order.setTitle("修复订单");
        order.setPayChannel("wx");
        when(photoOrderService.getById(3L)).thenReturn(order);
        when(photoOrderChannelRefundService.mapPayChannelText("wx")).thenReturn("微信支付");

        PhotoOrderRefundApplyPageBo bo = new PhotoOrderRefundApplyPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        PhotoOrderRefundApplyVo vo = service.page(null, bo).getRecords().get(0);

        assertEquals("待审核", vo.getStatusText());
        assertEquals("修复订单", vo.getOrderTypeText());
        assertEquals("修复订单", vo.getOrderTitle());
        assertEquals("微信支付", vo.getPayChannelText());
    }

    @Test
    void audit_shouldApproveAndRefund() {
        PhotoOrderRefundApply apply = new PhotoOrderRefundApply();
        apply.setId(1L);
        apply.setOrderId(2L);
        apply.setReason("用户申请");
        apply.setStatus("pending");
        when(photoOrderRefundApplyService.getById(1L)).thenReturn(apply);

        PhotoOrderRefundApplyAuditBo bo = new PhotoOrderRefundApplyAuditBo();
        bo.setId(1L);
        bo.setStatus("approved");
        bo.setAdminReply("同意");
        bo.setRefundToBalance(false);

        service.audit(bo);

        verify(photoOrderRefundService).refundOrder(any());
        verify(photoOrderRefundApplyService).updateById(apply);
        assertEquals("approved", apply.getStatus());
    }

    @Test
    void audit_shouldRejectInvalidStatus() {
        PhotoOrderRefundApply apply = new PhotoOrderRefundApply();
        apply.setId(1L);
        apply.setStatus("pending");
        when(photoOrderRefundApplyService.getById(1L)).thenReturn(apply);

        PhotoOrderRefundApplyAuditBo bo = new PhotoOrderRefundApplyAuditBo();
        bo.setId(1L);
        bo.setStatus("invalid");

        assertThrows(BizException.class, () -> service.audit(bo));
        verify(photoOrderRefundService, never()).refundOrder(any());
    }

    @Test
    void audit_shouldRejectWhenAlreadyProcessed() {
        PhotoOrderRefundApply apply = new PhotoOrderRefundApply();
        apply.setId(1L);
        apply.setStatus("approved");
        when(photoOrderRefundApplyService.getById(1L)).thenReturn(apply);

        PhotoOrderRefundApplyAuditBo bo = new PhotoOrderRefundApplyAuditBo();
        bo.setId(1L);
        bo.setStatus("rejected");

        assertThrows(BizException.class, () -> service.audit(bo));
    }

    private PhotoOrder paidRepairOrder(Long orderId, Long userId) {
        PhotoOrder order = new PhotoOrder();
        order.setId(orderId);
        order.setUserId(userId);
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.PAID.getCode());
        order.setPayStatus("paid");
        order.setPayAmount(new BigDecimal("9.90"));
        return order;
    }
}
