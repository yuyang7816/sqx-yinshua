package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.pay.service.PayReconcileService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.CreatePrintOrderBo;
import com.sqx.app.photo.domain.bo.CreateVipOrderBo;
import com.sqx.app.photo.domain.bo.PhotoOrderPayBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.entity.PhotoRepairRecord;
import com.sqx.app.photo.domain.bo.PhotoOrderUpdateAddressBo;
import com.sqx.app.photo.domain.entity.PhotoServiceProduct;
import com.sqx.app.photo.domain.vo.PhotoOrderVo;
import com.sqx.app.photo.domain.vo.PhotoPrintQuoteVo;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.service.PhotoOrderLaunchPayService;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.photo.service.PhotoPrintService;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoOrderServiceImplTest {

    @Mock
    private IPhotoOrderService iPhotoOrderService;
    @Mock
    private IPhotoRepairRecordService photoRepairRecordService;
    @Mock
    private IPhotoServiceProductService photoServiceProductService;
    @Mock
    private IPhotoReviewService photoReviewService;
    @Mock
    private IVipPlanService vipPlanService;
    @Mock
    private PhotoOrderPayService photoOrderPayService;
    @Mock
    private PhotoOrderLaunchPayService photoOrderLaunchPayService;
    @Mock
    private IUserService userService;
    @Mock
    private PhotoPrintService photoPrintService;
    @Mock
    private IUserWalletService iUserWalletService;
    @Mock
    private AiphotoAppProperties aiphotoAppProperties;
    @Mock
    private PayReconcileService payReconcileService;
    @Mock
    private com.sqx.app.photo.service.PhotoUserNotifyService photoUserNotifyService;
    @Mock
    private com.sqx.app.photo.service.PhotoWalletLedgerService photoWalletLedgerService;

    @InjectMocks
    private PhotoOrderServiceImpl photoOrderService;

    private PhotoRepairRecord record;

    @BeforeEach
    void setUp() {
        record = new PhotoRepairRecord();
        record.setId(10L);
        record.setUserId(1L);
        record.setServiceId(2L);
        record.setResultUrl("https://cdn.example.com/result.jpg");
        record.setOriginUrl("https://cdn.example.com/origin.jpg");
    }

    @Test
    void createPrintOrder_shouldAllowWhenRepairPending() {
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        when(iPhotoOrderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        PhotoPrintQuoteVo quote = new PhotoPrintQuoteVo();
        quote.setTotalAmount(new BigDecimal("19.90"));
        quote.setPrintSpecRemark("冲印规格:6寸×1|skuId:1|含数字保存");
        when(photoPrintService.quote(eq(1L), any())).thenReturn(quote);
        PhotoServiceProduct service = new PhotoServiceProduct();
        service.setServiceName("老照片修复");
        when(photoServiceProductService.getById(2L)).thenReturn(service);

        CreatePrintOrderBo bo = buildPrintBo();
        PhotoOrderVo vo = photoOrderService.createPrintOrder(1L, bo);

        verify(iPhotoOrderService).save(any(PhotoOrder.class));
        assertEquals("老照片修复冲印订单", vo.getTitle());
    }

    @Test
    void createPrintOrder_shouldCreateOrderWithQuote() {
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        when(iPhotoOrderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        PhotoPrintQuoteVo quote = new PhotoPrintQuoteVo();
        quote.setTotalAmount(new BigDecimal("39.80"));
        quote.setPrintSpecRemark("冲印规格:6寸×2|skuId:1");
        when(photoPrintService.quote(eq(1L), any())).thenReturn(quote);
        PhotoServiceProduct service = new PhotoServiceProduct();
        service.setServiceName("老照片修复");
        when(photoServiceProductService.getById(2L)).thenReturn(service);

        CreatePrintOrderBo bo = buildPrintBo();
        PhotoOrderVo vo = photoOrderService.createPrintOrder(1L, bo);

        verify(iPhotoOrderService).save(any(PhotoOrder.class));
        assertEquals("老照片修复冲印订单", vo.getTitle());
    }

    @Test
    void createPrintOrder_shouldReturnExistingActiveOrder() {
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        PhotoOrder activePrint = new PhotoOrder();
        activePrint.setId(200L);
        activePrint.setOrderNo("P20260101001");
        activePrint.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        activePrint.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
        activePrint.setPayAmount(new BigDecimal("19.90"));
        when(iPhotoOrderService.getOne(any(LambdaQueryWrapper.class)))
                .thenReturn(activePrint);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoOrderVo vo = photoOrderService.createPrintOrder(1L, buildPrintBo());

        assertEquals(200L, vo.getId());
        verify(iPhotoOrderService, never()).save(any(PhotoOrder.class));
    }

    @Test
    void createVipOrder_shouldCreatePendingOrder() {
        VipPlan plan = new VipPlan();
        plan.setId(5L);
        plan.setName("月度会员");
        plan.setAmount(new BigDecimal("39.00"));
        when(vipPlanService.getById(5L)).thenReturn(plan);

        CreateVipOrderBo bo = new CreateVipOrderBo();
        bo.setVipPlanId(5L);
        PhotoOrderVo vo = photoOrderService.createVipOrder(1L, bo);

        verify(iPhotoOrderService).save(any(PhotoOrder.class));
        assertEquals("月度会员会员", vo.getTitle());
    }

    @Test
    void pay_shouldApplyBalancePaySuccess() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        order.setPayAmount(new BigDecimal("9.90"));
        when(iPhotoOrderService.getById(1L)).thenReturn(order, order);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(aiphotoAppProperties.canUseBalancePay()).thenReturn(true);
        when(iUserWalletService.decr(1L, order.getPayAmount())).thenReturn(1);

        PhotoOrderPayBo bo = new PhotoOrderPayBo();
        bo.setOrderId(1L);
        bo.setPayChannel("balance");
        photoOrderService.pay(1L, bo);

        verify(iUserWalletService).decr(1L, order.getPayAmount());
        verify(photoOrderPayService).applyPaySuccess(order, "balance", null);
    }

    @Test
    void confirmReceive_shouldCompleteShippedPrintOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.SHIPPED.getCode());
        order.setPayAmount(new BigDecimal("19.90"));
        when(iPhotoOrderService.getById(1L)).thenReturn(order);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoOrderVo vo = photoOrderService.confirmReceive(1L, 1L);

        verify(iPhotoOrderService).updateById(order);
        assertEquals(PhotoOrderStatusEnum.COMPLETED.getCode(), order.getOrderStatus());
        assertEquals("received", order.getLogisticsStatus());
    }

    @Test
    void cancelOrder_shouldCancelPendingOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayAmount(new BigDecimal("9.90"));
        when(iPhotoOrderService.getById(1L)).thenReturn(order);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoOrderVo vo = photoOrderService.cancelOrder(1L, 1L);

        assertEquals(PhotoOrderStatusEnum.CANCELED.getCode(), order.getOrderStatus());
        verify(photoUserNotifyService).notifyOrderCanceled(order);
        assertNotNull(vo);
    }

    @Test
    void createRepairOrder_shouldAutoPayFirstOrderFree() {
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        when(iPhotoOrderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(iPhotoOrderService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        PhotoServiceProduct service = new PhotoServiceProduct();
        service.setServiceName("老照片修复");
        service.setPrice(new BigDecimal("9.90"));
        when(photoServiceProductService.getById(2L)).thenReturn(service);
        when(iPhotoOrderService.getById(any())).thenReturn(new PhotoOrder());
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoOrderVo vo = photoOrderService.createRepairOrder(1L, 10L);

        verify(photoOrderPayService).applyPaySuccess(any(PhotoOrder.class), eq("free"), eq(null));
        assertNotNull(vo);
    }

    @Test
    void createRepairOrder_shouldReturnExistingOrder() {
        PhotoOrder exists = new PhotoOrder();
        exists.setId(100L);
        exists.setOrderNo("R001");
        exists.setPayAmount(new BigDecimal("9.90"));
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        when(iPhotoOrderService.getOne(any(LambdaQueryWrapper.class))).thenReturn(exists);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoOrderVo vo = photoOrderService.createRepairOrder(1L, 10L);

        assertEquals(100L, vo.getId());
        verify(iPhotoOrderService, never()).save(any(PhotoOrder.class));
    }

    @Test
    void pay_shouldAutoCompleteFreeOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayAmount(BigDecimal.ZERO);
        when(iPhotoOrderService.getById(1L)).thenReturn(order, order);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoOrderPayBo bo = new PhotoOrderPayBo();
        bo.setOrderId(1L);
        photoOrderService.pay(1L, bo);

        verify(photoOrderPayService).applyPaySuccess(order, "free", null);
    }

    @Test
    void info_shouldRejectUnauthorizedUser() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setUserId(2L);
        when(iPhotoOrderService.getById(1L)).thenReturn(order);

        assertThrows(BizException.class, () -> photoOrderService.info(1L, 1L));
    }

    @Test
    void updatePrintAddress_shouldUpdateDoingPrintOrder() {
        PhotoOrder order = new PhotoOrder();
        order.setId(1L);
        order.setUserId(1L);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setOrderStatus(PhotoOrderStatusEnum.DOING.getCode());
        order.setLogisticsStatus("pending_make");
        when(iPhotoOrderService.getById(1L)).thenReturn(order);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoOrderUpdateAddressBo bo = new PhotoOrderUpdateAddressBo();
        bo.setOrderId(1L);
        bo.setReceiverName("李四");
        bo.setReceiverPhone("13900000000");
        bo.setProvince("广东省");
        bo.setCity("深圳市");
        bo.setDistrict("南山区");
        bo.setDetailAddress("软件园");

        PhotoOrderVo vo = photoOrderService.updatePrintAddress(1L, bo);

        assertEquals("李四", order.getReceiverName());
        verify(iPhotoOrderService).updateById(order);
        assertNotNull(vo);
    }

    @Test
    void createPrintOrder_shouldRejectWhenResultMissing() {
        PhotoRepairRecord pendingRecord = new PhotoRepairRecord();
        pendingRecord.setId(10L);
        pendingRecord.setResultUrl("");
        when(photoRepairRecordService.getById(10L)).thenReturn(pendingRecord);

        assertThrows(BizException.class, () -> photoOrderService.createPrintOrder(1L, buildPrintBo()));
    }

    private CreatePrintOrderBo buildPrintBo() {
        CreatePrintOrderBo bo = new CreatePrintOrderBo();
        bo.setRepairRecordId(10L);
        bo.setReceiverName("张三");
        bo.setReceiverPhone("13800000000");
        bo.setProvince("广东省");
        bo.setCity("深圳市");
        bo.setDistrict("南山区");
        bo.setDetailAddress("科技园");
        bo.setPrintSkuId(1L);
        bo.setPrintQuantity(2);
        return bo;
    }
}
