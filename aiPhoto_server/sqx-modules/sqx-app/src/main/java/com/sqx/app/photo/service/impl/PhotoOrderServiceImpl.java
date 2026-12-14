package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.CreateBatchPrintOrderBo;
import com.sqx.app.photo.domain.bo.CreatePrintOrderBo;
import com.sqx.app.photo.domain.bo.PhotoOrderPageBo;
import com.sqx.app.photo.domain.bo.PhotoOrderPayBo;
import com.sqx.app.photo.domain.bo.PhotoOrderUpdateAddressBo;
import com.sqx.app.photo.domain.bo.PrintBatchItemBo;
import com.sqx.app.photo.domain.bo.PrintBatchQuoteBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.entity.PhotoOrderRefundApply;
import com.sqx.app.photo.domain.entity.PhotoPrintOrderItem;
import com.sqx.app.photo.domain.entity.PhotoRepairRecord;
import com.sqx.app.photo.domain.entity.PhotoServiceProduct;
import com.sqx.app.photo.domain.vo.PhotoOrderTimelineVo;
import com.sqx.app.photo.domain.vo.PhotoOrderVo;
import com.sqx.app.photo.domain.vo.PhotoPrintOrderItemVo;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.domain.vo.PhotoPrintQuoteVo;
import com.sqx.app.photo.service.PhotoOrderLaunchPayService;
import com.sqx.app.photo.service.PhotoOrderPayService;
import com.sqx.app.photo.service.PhotoOrderService;
import com.sqx.app.photo.service.PhotoWalletLedgerService;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.app.photo.enums.PrintMakingStatusEnum;
import com.sqx.app.photo.service.PhotoPrintService;
import com.sqx.app.photo.domain.bo.PrintQuoteBo;
import com.sqx.app.base.pay.service.PayReconcileService;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.sqx.app.photo.domain.bo.CreateVipOrderBo;

/**
 * 订单业务服务实现
 */
@Service
public class PhotoOrderServiceImpl implements PhotoOrderService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Set<String> REFUNDABLE_STATUS = new HashSet<>(Arrays.asList(
            PhotoOrderStatusEnum.PAID.getCode(),
            PhotoOrderStatusEnum.DOING.getCode(),
            PhotoOrderStatusEnum.SHIPPED.getCode(),
            PhotoOrderStatusEnum.COMPLETED.getCode(),
            PhotoOrderStatusEnum.DONE.getCode()
    ));

    private static final Set<String> EDITABLE_PRINT_LOGISTICS = new HashSet<>(Arrays.asList(
            PrintMakingStatusEnum.PENDING_MAKE.getCode(),
            PrintMakingStatusEnum.PRINTING.getCode(),
            PrintMakingStatusEnum.PACKAGING.getCode(),
            "pending"
    ));

    private static final List<String> ACTIVE_PRINT_ORDER_STATUS = Arrays.asList(
            PhotoOrderStatusEnum.PENDING_PAY.getCode(),
            PhotoOrderStatusEnum.DOING.getCode(),
            PhotoOrderStatusEnum.SHIPPED.getCode()
    );

    private static final int BATCH_PRINT_MIN_ITEMS = 2;
    private static final int BATCH_PRINT_MAX_ITEMS = 10;

    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private IPhotoRepairRecordService photoRepairRecordService;
    @Resource
    private IPhotoServiceProductService photoServiceProductService;
    @Resource
    private IPhotoReviewService photoReviewService;
    @Resource
    private IVipPlanService vipPlanService;
    @Resource
    private PhotoOrderPayService photoOrderPayService;
    @Resource
    private PhotoOrderLaunchPayService photoOrderLaunchPayService;
    @Resource
    private IUserService userService;
    @Resource
    private PhotoPrintService photoPrintService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private AiphotoAppProperties aiphotoAppProperties;
    @Resource
    private PayReconcileService payReconcileService;
    @Resource
    private PhotoWalletLedgerService photoWalletLedgerService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;
    @Resource
    private IPhotoOrderRefundApplyService photoOrderRefundApplyService;
    @Resource
    private IPhotoPrintOrderItemService photoPrintOrderItemService;

    @Override
    public IPage<PhotoOrderVo> page(Long userId, PhotoOrderPageBo bo) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(userId, bo.getUserPhone(), bo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyOrderPage(bo);
        }
        Page<PhotoOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoOrder> wrapper = new LambdaQueryWrapper<PhotoOrder>()
                .eq(userId != null, PhotoOrder::getUserId, userId)
                .in(userIds != null, PhotoOrder::getUserId, userIds)
                .like(StringUtils.isNotBlank(bo.getOrderNo()), PhotoOrder::getOrderNo, StringUtils.trimToEmpty(bo.getOrderNo()))
                .eq(StringUtils.isNotBlank(bo.getOrderStatus()), PhotoOrder::getOrderStatus, bo.getOrderStatus())
                .eq(StringUtils.isNotBlank(bo.getLogisticsStatus()), PhotoOrder::getLogisticsStatus, bo.getLogisticsStatus())
                .orderByDesc(PhotoOrder::getCreateTime);
        applyBusinessOrderTypeFilter(wrapper, bo.getOrderType());
        IPage<PhotoOrder> dataPage = photoOrderService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
    }

    @Override
    public IPage<PhotoOrderVo> vipPage(Long userId, PhotoOrderPageBo bo) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(userId, bo.getUserPhone(), bo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyOrderPage(bo);
        }
        Page<PhotoOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoOrder> wrapper = new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.VIP.getCode())
                .eq(userId != null, PhotoOrder::getUserId, userId)
                .in(userIds != null, PhotoOrder::getUserId, userIds)
                .like(StringUtils.isNotBlank(bo.getOrderNo()), PhotoOrder::getOrderNo, StringUtils.trimToEmpty(bo.getOrderNo()))
                .eq(StringUtils.isNotBlank(bo.getOrderStatus()), PhotoOrder::getOrderStatus, bo.getOrderStatus())
                .orderByDesc(PhotoOrder::getCreateTime);
        IPage<PhotoOrder> dataPage = photoOrderService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
    }

    private void applyBusinessOrderTypeFilter(LambdaQueryWrapper<PhotoOrder> wrapper, String orderType) {
        if (PhotoOrderTypeEnum.REPAIR.getCode().equals(orderType)) {
            wrapper.eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode());
            return;
        }
        if (PhotoOrderTypeEnum.PRINT.getCode().equals(orderType)) {
            wrapper.eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode());
            return;
        }
        wrapper.in(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode(), PhotoOrderTypeEnum.PRINT.getCode());
    }

    @Override
    public PhotoOrderVo info(Long userId, Long orderId) {
        PhotoOrder order = photoOrderService.getById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (userId != null && !Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权查看该订单");
        }
        if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            payReconcileService.reconcileOrder(order);
            order = photoOrderService.getById(orderId);
        }
        PhotoOrderVo vo = toVo(order);
        vo.setTimeline(buildTimeline(order));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo createRepairOrder(Long userId, Long recordId) {
        PhotoRepairRecord record = photoRepairRecordService.getById(recordId);
        if (record == null) {
            throw new BizException("修复记录不存在");
        }
        PhotoOrder exists = photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getRepairRecordId, recordId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())
                .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
        if (exists != null) {
            return toVo(exists);
        }
        PhotoServiceProduct service = photoServiceProductService.getById(record.getServiceId());
        boolean firstRepairOrder = photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getUserId, userId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())) == 0;
        PhotoOrder order = new PhotoOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(userId);
        order.setOrderType(PhotoOrderTypeEnum.REPAIR.getCode());
        order.setBizId(recordId);
        order.setRepairRecordId(recordId);
        order.setServiceId(record.getServiceId());
        order.setTitle((service != null ? service.getServiceName() : "修复") + "服务订单");
        BigDecimal amount = service != null ? service.getPrice() : new BigDecimal("9.90");
        if (firstRepairOrder) {
            amount = BigDecimal.ZERO;
            order.setRemark("新人首单免费");
        }
        order.setAmount(amount);
        order.setPayAmount(amount);
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayStatus("unpaid");
        photoOrderService.save(order);
        if (firstRepairOrder) {
            photoOrderPayService.applyPaySuccess(order, "free", null);
            order = photoOrderService.getById(order.getId());
        }
        return toVo(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo createPrintOrder(Long userId, CreatePrintOrderBo bo) {
        PhotoRepairRecord record = photoRepairRecordService.getById(bo.getRepairRecordId());
        if (record == null) {
            throw new BizException("修复记录不存在");
        }
        if (StringUtils.isBlank(record.getResultUrl())) {
            throw new BizException("修复结果尚未生成，请稍后再下单冲印");
        }
        if (hasActivePrintOrderForRecord(bo.getRepairRecordId())) {
            PhotoOrder activePrint = findActivePrintOrderForRecord(bo.getRepairRecordId());
            return toVo(activePrint);
        }
        PrintQuoteBo quoteBo = new PrintQuoteBo();
        quoteBo.setPrintSkuId(bo.getPrintSkuId());
        quoteBo.setPrintSize(bo.getPrintSize());
        quoteBo.setPrintQuantity(bo.getPrintQuantity());
        quoteBo.setAddonIds(bo.getAddonIds());
        PhotoPrintQuoteVo quote = photoPrintService.quote(userId, quoteBo);
        PhotoServiceProduct service = photoServiceProductService.getById(record.getServiceId());
        PhotoOrder order = new PhotoOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(userId);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setBizId(record.getId());
        order.setRepairRecordId(record.getId());
        order.setServiceId(record.getServiceId());
        order.setTitle((service != null ? service.getServiceName() : "照片") + "冲印订单");
        order.setAmount(quote.getTotalAmount());
        order.setPayAmount(quote.getTotalAmount());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayStatus("unpaid");
        order.setReceiverName(bo.getReceiverName().trim());
        order.setReceiverPhone(bo.getReceiverPhone().trim());
        order.setProvince(bo.getProvince().trim());
        order.setCity(bo.getCity().trim());
        order.setDistrict(bo.getDistrict().trim());
        order.setDetailAddress(bo.getDetailAddress().trim());
        order.setLogisticsStatus("pending");
        order.setRemark(quote.getPrintSpecRemark());
        photoOrderService.save(order);
        return toVo(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo createBatchPrintOrder(Long userId, CreateBatchPrintOrderBo bo) {
        if (bo.getItems() == null || bo.getItems().size() < BATCH_PRINT_MIN_ITEMS) {
            throw new BizException("合并冲印至少选择2张照片");
        }
        if (bo.getItems().size() > BATCH_PRINT_MAX_ITEMS) {
            throw new BizException("合并冲印最多选择" + BATCH_PRINT_MAX_ITEMS + "张照片");
        }
        Set<Long> recordIds = new HashSet<>();
        List<PhotoRepairRecord> records = new ArrayList<>();
        for (PrintBatchItemBo item : bo.getItems()) {
            if (item.getRepairRecordId() == null || !recordIds.add(item.getRepairRecordId())) {
                throw new BizException("冲印明细存在重复或无效记录");
            }
            PhotoRepairRecord record = validatePrintableRecord(userId, item.getRepairRecordId());
            records.add(record);
        }
        PrintBatchQuoteBo quoteBo = new PrintBatchQuoteBo();
        quoteBo.setItems(normalizeBatchItems(bo.getItems()));
        PhotoPrintQuoteVo quote = photoPrintService.quoteBatch(userId, quoteBo);
        PhotoRepairRecord firstRecord = records.get(0);
        PhotoServiceProduct service = photoServiceProductService.getById(firstRecord.getServiceId());
        PhotoOrder order = new PhotoOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(userId);
        order.setOrderType(PhotoOrderTypeEnum.PRINT.getCode());
        order.setBizId(firstRecord.getId());
        order.setRepairRecordId(firstRecord.getId());
        order.setServiceId(firstRecord.getServiceId());
        order.setTitle("合并冲印订单(" + records.size() + "张)");
        order.setAmount(quote.getTotalAmount());
        order.setPayAmount(quote.getTotalAmount());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayStatus("unpaid");
        order.setReceiverName(bo.getReceiverName().trim());
        order.setReceiverPhone(bo.getReceiverPhone().trim());
        order.setProvince(bo.getProvince().trim());
        order.setCity(bo.getCity().trim());
        order.setDistrict(bo.getDistrict().trim());
        order.setDetailAddress(bo.getDetailAddress().trim());
        order.setLogisticsStatus("pending");
        order.setRemark(quote.getPrintSpecRemark());
        photoOrderService.save(order);
        saveBatchPrintItems(order.getId(), quoteBo.getItems(), quote.getPrintSpecRemark());
        return toVo(order);
    }

    private List<PrintBatchItemBo> normalizeBatchItems(List<PrintBatchItemBo> items) {
        PrintBatchItemBo template = items.get(0);
        return items.stream().map(item -> {
            PrintBatchItemBo normalized = new PrintBatchItemBo();
            normalized.setRepairRecordId(item.getRepairRecordId());
            normalized.setPrintSkuId(template.getPrintSkuId());
            normalized.setPrintSize(template.getPrintSize());
            normalized.setPrintQuantity(template.getPrintQuantity());
            normalized.setAddonIds(template.getAddonIds());
            return normalized;
        }).collect(Collectors.toList());
    }

    private PhotoRepairRecord validatePrintableRecord(Long userId, Long recordId) {
        PhotoRepairRecord record = photoRepairRecordService.getById(recordId);
        if (record == null) {
            throw new BizException("修复记录不存在");
        }
        if (userId != null && !Objects.equals(record.getUserId(), userId)) {
            throw new BizException("无权操作该修复记录");
        }
        if (StringUtils.isBlank(record.getResultUrl())) {
            throw new BizException("存在尚未完成修复的照片，暂不可冲印");
        }
        PhotoOrder pendingRepair = photoOrderService.getOne(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getRepairRecordId, recordId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.REPAIR.getCode())
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.PENDING_PAY.getCode())
                .orderByDesc(PhotoOrder::getCreateTime).last("limit 1"));
        if (pendingRepair != null) {
            throw new BizException("存在待支付修复订单，请先完成修复支付");
        }
        if (hasActivePrintOrderForRecord(recordId)) {
            throw new BizException("存在照片已有进行中的冲印订单");
        }
        return record;
    }

    private void saveBatchPrintItems(Long orderId, List<PrintBatchItemBo> items, String itemRemark) {
        for (PrintBatchItemBo item : items) {
            PhotoPrintOrderItem entity = new PhotoPrintOrderItem();
            entity.setOrderId(orderId);
            entity.setRepairRecordId(item.getRepairRecordId());
            entity.setPrintSkuId(item.getPrintSkuId());
            entity.setPrintSize(item.getPrintSize());
            entity.setPrintQuantity(item.getPrintQuantity() != null && item.getPrintQuantity() > 0
                    ? item.getPrintQuantity() : 1);
            if (item.getAddonIds() != null && !item.getAddonIds().isEmpty()) {
                entity.setAddonIds(item.getAddonIds().stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(",")));
            }
            entity.setItemRemark(itemRemark);
            photoPrintOrderItemService.save(entity);
        }
    }

    private boolean hasActivePrintOrderForRecord(Long recordId) {
        return findActivePrintOrderForRecord(recordId) != null;
    }

    private PhotoOrder findActivePrintOrderForRecord(Long recordId) {
        if (recordId == null) {
            return null;
        }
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo createVipOrder(Long userId, CreateVipOrderBo bo) {
        VipPlan plan = vipPlanService.getById(bo.getVipPlanId());
        if (plan == null) {
            throw new BizException("会员套餐不存在");
        }
        PhotoOrder order = new PhotoOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(userId);
        order.setOrderType(PhotoOrderTypeEnum.VIP.getCode());
        order.setBizId(plan.getId());
        order.setVipPlanId(plan.getId());
        order.setTitle(plan.getName() + "会员");
        order.setAmount(plan.getAmount());
        order.setPayAmount(plan.getAmount());
        order.setOrderStatus(PhotoOrderStatusEnum.PENDING_PAY.getCode());
        order.setPayStatus("unpaid");
        photoOrderService.save(order);
        return toVo(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo pay(Long userId, PhotoOrderPayBo bo) {
        PhotoOrder order = photoOrderService.getById(bo.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (userId != null && !Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权支付该订单");
        }
        if (!PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            throw new BizException("订单状态不可支付");
        }
        if (order.getPayAmount() == null || order.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            photoOrderPayService.applyPaySuccess(order, "free", null);
            order = photoOrderService.getById(bo.getOrderId());
            return toVo(order);
        }
        if (Objects.equals("balance", bo.getPayChannel())) {
            if (!aiphotoAppProperties.canUseBalancePay()) {
                throw new BizException("余额支付未开启");
            }
            if (userId == null) {
                throw new BizException("请先登录后再使用余额支付");
            }
            int rows = iUserWalletService.decr(userId, order.getPayAmount());
            if (rows <= 0) {
                throw new BizException("钱包余额不足");
            }
            photoOrderPayService.applyPaySuccess(order, bo.getPayChannel(), null);
            order = photoOrderService.getById(bo.getOrderId());
            photoWalletLedgerService.recordBalancePay(userId, order);
            return toVo(order);
        }
        String payPayload = photoOrderLaunchPayService.launchPay(userId, order, bo);
        PhotoOrderVo vo = toVo(order);
        vo.setNeedLaunchPay(true);
        vo.setPayPayload(payPayload);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo confirmReceive(Long userId, Long orderId) {
        PhotoOrder order = photoOrderService.getById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (userId != null && !Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权操作该订单");
        }
        if (!PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            throw new BizException("仅冲印订单支持确认收货");
        }
        if (!PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("订单尚未发货，暂不可确认收货");
        }
        order.setOrderStatus(PhotoOrderStatusEnum.COMPLETED.getCode());
        order.setLogisticsStatus("received");
        order.setReceiveTime(LocalDateTime.now());
        photoOrderService.updateById(order);
        return toVo(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo cancelOrder(Long userId, Long orderId) {
        PhotoOrder order = photoOrderService.getById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (userId != null && !Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权操作该订单");
        }
        if (!PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            throw new BizException("仅待支付订单可取消");
        }
        order.setOrderStatus(PhotoOrderStatusEnum.CANCELED.getCode());
        order.setCancelTime(LocalDateTime.now());
        photoOrderService.updateById(order);
        photoUserNotifyService.notifyOrderCanceled(order);
        return toVo(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoOrderVo updatePrintAddress(Long userId, PhotoOrderUpdateAddressBo bo) {
        PhotoOrder order = photoOrderService.getById(bo.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (userId != null && !Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权修改该订单");
        }
        if (!PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            throw new BizException("仅冲印订单支持修改收货地址");
        }
        if (!PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())) {
            throw new BizException("仅制作中的冲印订单可修改收货地址");
        }
        if (!EDITABLE_PRINT_LOGISTICS.contains(StringUtils.defaultString(order.getLogisticsStatus()))) {
            throw new BizException("订单已进入发货流程，暂不可修改地址");
        }
        order.setReceiverName(bo.getReceiverName().trim());
        order.setReceiverPhone(bo.getReceiverPhone().trim());
        order.setProvince(bo.getProvince().trim());
        order.setCity(bo.getCity().trim());
        order.setDistrict(bo.getDistrict().trim());
        order.setDetailAddress(bo.getDetailAddress().trim());
        photoOrderService.updateById(order);
        return toVo(order);
    }

    private PhotoOrderVo toVo(PhotoOrder order) {
        PhotoOrderVo vo = new PhotoOrderVo();
        BeanUtils.copyProperties(order, vo);
        vo.setRecordId(order.getRepairRecordId());
        vo.setPrice("¥" + order.getPayAmount());
        vo.setStatusType(mapStatusType(order.getOrderStatus(), order.getOrderType()));
        vo.setStatusText(mapStatusText(order.getOrderStatus(), order.getOrderType(), order.getLogisticsStatus()));
        vo.setLogisticsStatusText(resolveLogisticsStatusText(order));
        vo.setOrderTypeText(mapOrderTypeText(order.getOrderType()));
        vo.setFullAddress(buildFullAddress(order));
        vo.setPrintSpec(extractPrintSpec(order.getRemark()));
        vo.setCanConfirmReceive(PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())
                && PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus()));
        if (order.getServiceId() != null) {
            PhotoServiceProduct service = photoServiceProductService.getById(order.getServiceId());
            if (service != null) {
                vo.setServiceTitle(service.getServiceName());
            }
        }
        PhotoRepairRecord record = null;
        if (order.getRepairRecordId() != null) {
            record = photoRepairRecordService.getById(order.getRepairRecordId());
            if (record != null) {
                vo.setBeforeImage(record.getOriginUrl());
                vo.setAfterImage(StringUtils.defaultIfBlank(record.getResultUrl(), record.getOriginUrl()));
                vo.setRecordTitle(record.getTitle());
            }
        }
        long reviewCount = photoReviewService.count(new LambdaQueryWrapper<com.sqx.app.photo.domain.entity.PhotoReview>()
                .eq(com.sqx.app.photo.domain.entity.PhotoReview::getOrderId, order.getId()));
        if (reviewCount == 0 && order.getRepairRecordId() != null) {
            reviewCount = photoReviewService.count(new LambdaQueryWrapper<com.sqx.app.photo.domain.entity.PhotoReview>()
                    .eq(com.sqx.app.photo.domain.entity.PhotoReview::getRepairRecordId, order.getRepairRecordId()));
        }
        vo.setReviewed(reviewCount > 0);
        if (PhotoOrderTypeEnum.REPAIR.getCode().equals(order.getOrderType())) {
            vo.setCanReview(record != null && StringUtils.isNotBlank(record.getResultUrl()) && reviewCount == 0);
        } else {
            vo.setCanReview(false);
        }
        if (order.getVipPlanId() != null) {
            vo.setVipPlanId(order.getVipPlanId());
            VipPlan plan = vipPlanService.getById(order.getVipPlanId());
            if (plan != null) {
                vo.setVipPlanName(plan.getName());
            }
        }
        fillRefundAndAddressFlags(vo, order);
        fillPrintItems(vo, order);
        fillOrderUser(vo, order);
        return vo;
    }

    private void fillPrintItems(PhotoOrderVo vo, PhotoOrder order) {
        if (!PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            return;
        }
        List<PhotoPrintOrderItem> items = photoPrintOrderItemService.list(new LambdaQueryWrapper<PhotoPrintOrderItem>()
                .eq(PhotoPrintOrderItem::getOrderId, order.getId())
                .orderByAsc(PhotoPrintOrderItem::getId));
        List<PhotoPrintOrderItemVo> itemVos;
        if (items.isEmpty() && order.getRepairRecordId() != null) {
            itemVos = Collections.singletonList(buildLegacyPrintItemVo(order));
        } else {
            itemVos = items.stream().map(this::toPrintItemVo).collect(Collectors.toList());
        }
        vo.setPrintItems(itemVos);
        vo.setPrintItemCount(itemVos.size());
        if (itemVos.size() > 1) {
            vo.setTitle(StringUtils.defaultIfBlank(order.getTitle(), "合并冲印订单(" + itemVos.size() + "张)"));
        }
    }

    private PhotoPrintOrderItemVo buildLegacyPrintItemVo(PhotoOrder order) {
        PhotoPrintOrderItemVo itemVo = new PhotoPrintOrderItemVo();
        itemVo.setRepairRecordId(order.getRepairRecordId());
        itemVo.setPrintSize(extractPrintSpec(order.getRemark()));
        itemVo.setPrintQuantity(1);
        itemVo.setItemSpec(voItemSpec(itemVo.getPrintSize(), itemVo.getPrintQuantity()));
        PhotoRepairRecord record = photoRepairRecordService.getById(order.getRepairRecordId());
        if (record != null) {
            itemVo.setRecordTitle(record.getTitle());
            itemVo.setBeforeImage(record.getOriginUrl());
            itemVo.setAfterImage(StringUtils.defaultIfBlank(record.getResultUrl(), record.getOriginUrl()));
        }
        return itemVo;
    }

    private PhotoPrintOrderItemVo toPrintItemVo(PhotoPrintOrderItem item) {
        PhotoPrintOrderItemVo itemVo = new PhotoPrintOrderItemVo();
        itemVo.setId(item.getId());
        itemVo.setRepairRecordId(item.getRepairRecordId());
        itemVo.setPrintSkuId(item.getPrintSkuId());
        itemVo.setPrintSize(item.getPrintSize());
        itemVo.setPrintQuantity(item.getPrintQuantity());
        itemVo.setItemSpec(voItemSpec(item.getPrintSize(), item.getPrintQuantity()));
        PhotoRepairRecord record = photoRepairRecordService.getById(item.getRepairRecordId());
        if (record != null) {
            itemVo.setRecordTitle(record.getTitle());
            itemVo.setBeforeImage(record.getOriginUrl());
            itemVo.setAfterImage(StringUtils.defaultIfBlank(record.getResultUrl(), record.getOriginUrl()));
        }
        return itemVo;
    }

    private String voItemSpec(String printSize, Integer quantity) {
        int qty = quantity != null && quantity > 0 ? quantity : 1;
        if (StringUtils.isBlank(printSize)) {
            return qty + "张";
        }
        return printSize + " × " + qty;
    }

    private void fillRefundAndAddressFlags(PhotoOrderVo vo, PhotoOrder order) {
        vo.setRefundTime(order.getRefundTime());
        PhotoOrderRefundApply latestApply = photoOrderRefundApplyService.getOne(new LambdaQueryWrapper<PhotoOrderRefundApply>()
                .eq(PhotoOrderRefundApply::getOrderId, order.getId())
                .orderByDesc(PhotoOrderRefundApply::getCreateTime)
                .last("limit 1"));
        if (latestApply != null) {
            vo.setRefundApplyStatus(latestApply.getStatus());
            vo.setRefundApplyStatusText(mapRefundApplyStatusText(latestApply.getStatus()));
            if (StringUtils.isNotBlank(latestApply.getAdminReply())) {
                vo.setRefundApplyAdminReply(latestApply.getAdminReply().trim());
            }
        } else {
            vo.setRefundApplyStatus("none");
            vo.setRefundApplyStatusText("");
        }
        vo.setCanApplyRefund(canApplyRefund(order, latestApply));
        vo.setCanUpdateAddress(PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())
                && PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())
                && EDITABLE_PRINT_LOGISTICS.contains(StringUtils.defaultString(order.getLogisticsStatus())));
    }

    private boolean canApplyRefund(PhotoOrder order, PhotoOrderRefundApply latestApply) {
        if (PhotoOrderStatusEnum.REFUNDED.getCode().equals(order.getOrderStatus())) {
            return false;
        }
        if (!"paid".equals(order.getPayStatus())) {
            return false;
        }
        if (!REFUNDABLE_STATUS.contains(order.getOrderStatus())) {
            return false;
        }
        if (PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())
                && PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus())) {
            return false;
        }
        if (latestApply != null && "pending".equals(latestApply.getStatus())) {
            return false;
        }
        if (latestApply != null && "approved".equals(latestApply.getStatus())) {
            return false;
        }
        return true;
    }

    private String mapRefundApplyStatusText(String status) {
        if ("pending".equals(status)) {
            return "退款审核中";
        }
        if ("approved".equals(status)) {
            return "退款已通过";
        }
        if ("rejected".equals(status)) {
            return "退款已拒绝";
        }
        return "";
    }

    private void fillOrderUser(PhotoOrderVo vo, PhotoOrder order) {
        if (order.getUserId() == null) {
            return;
        }
        vo.setUserId(order.getUserId());
        UserEntity user = userService.getById(order.getUserId());
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
    }

    private List<Long> resolveUserIdsByPhoneAndNickname(Long userId, String userPhone, String userNickname) {
        if (userId != null || StringUtils.isAllBlank(userPhone, userNickname)) {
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

    private IPage<PhotoOrderVo> emptyOrderPage(PhotoOrderPageBo bo) {
        Page<PhotoOrderVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }

    private String buildFullAddress(PhotoOrder order) {
        if (StringUtils.isAnyBlank(order.getProvince(), order.getCity(), order.getDistrict(), order.getDetailAddress())) {
            return null;
        }
        return order.getProvince() + order.getCity() + order.getDistrict() + order.getDetailAddress();
    }

    private String extractPrintSpec(String remark) {
        if (StringUtils.isBlank(remark)) {
            return null;
        }
        String normalized = remark;
        if (normalized.startsWith("batch:")) {
            int pipeIndex = normalized.indexOf('|');
            normalized = pipeIndex >= 0 ? normalized.substring(pipeIndex + 1) : normalized;
        }
        if (!normalized.startsWith("冲印规格:")) {
            return null;
        }
        String spec = normalized.substring("冲印规格:".length());
        int splitIndex = spec.indexOf('|');
        return splitIndex >= 0 ? spec.substring(0, splitIndex) : spec;
    }

    private List<PhotoOrderTimelineVo> buildTimeline(PhotoOrder order) {
        List<PhotoOrderTimelineVo> list = new ArrayList<>();
        list.add(buildTimelineItem("提交订单", order.getCreateTime(), true));
        boolean paid = !PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())
                && !PhotoOrderStatusEnum.CANCELED.getCode().equals(order.getOrderStatus());
        list.add(buildTimelineItem("支付完成", order.getPayTime(), paid));
        if (PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            boolean printing = paid && (PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())
                    || PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus())
                    || PhotoOrderStatusEnum.COMPLETED.getCode().equals(order.getOrderStatus())
                    || PhotoOrderStatusEnum.DONE.getCode().equals(order.getOrderStatus()));
            list.add(buildTimelineItem("冲印制作", printing ? order.getPayTime() : null, printing));
            boolean shipped = PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus())
                    || PhotoOrderStatusEnum.COMPLETED.getCode().equals(order.getOrderStatus())
                    || PhotoOrderStatusEnum.DONE.getCode().equals(order.getOrderStatus());
            list.add(buildTimelineItem("商家发货", shipped ? order.getUpdateTime() : null, shipped));
            boolean received = PhotoOrderStatusEnum.COMPLETED.getCode().equals(order.getOrderStatus())
                    || PhotoOrderStatusEnum.DONE.getCode().equals(order.getOrderStatus());
            list.add(buildTimelineItem("确认收货", received ? order.getUpdateTime() : null, received));
            return list;
        }
        boolean done = PhotoOrderStatusEnum.DONE.getCode().equals(order.getOrderStatus())
                || PhotoOrderStatusEnum.COMPLETED.getCode().equals(order.getOrderStatus());
        list.add(buildTimelineItem("服务完成", done ? order.getPayTime() : null, done));
        return list;
    }

    private PhotoOrderTimelineVo buildTimelineItem(String title, LocalDateTime time, boolean done) {
        PhotoOrderTimelineVo item = new PhotoOrderTimelineVo();
        item.setTitle(title);
        item.setDone(done);
        item.setTime(time != null ? time.format(FORMATTER) : "");
        return item;
    }

    private String mapStatusType(String status, String orderType) {
        if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(status)) {
            return "pending";
        }
        if (PhotoOrderStatusEnum.SHIPPED.getCode().equals(status)) {
            return "shipped";
        }
        if (PhotoOrderStatusEnum.DOING.getCode().equals(status) || PhotoOrderStatusEnum.PROCESSING.getCode().equals(status)) {
            return "doing";
        }
        if (PhotoOrderStatusEnum.CANCELED.getCode().equals(status)) {
            return "canceled";
        }
        if (PhotoOrderStatusEnum.REFUNDED.getCode().equals(status)) {
            return "refunded";
        }
        return "done";
    }

    private String mapStatusText(String status, String orderType, String logisticsStatus) {
        if (PhotoOrderTypeEnum.VIP.getCode().equals(orderType)) {
            if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(status)) {
                return "待支付";
            }
            if (PhotoOrderStatusEnum.CANCELED.getCode().equals(status)) {
                return "已取消";
            }
            if (PhotoOrderStatusEnum.COMPLETED.getCode().equals(status) || PhotoOrderStatusEnum.DONE.getCode().equals(status)) {
                return "已开通";
            }
            return "处理中";
        }
        if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(status)) {
            return "待支付";
        }
        if (PhotoOrderStatusEnum.DOING.getCode().equals(status)) {
            if (PhotoOrderTypeEnum.PRINT.getCode().equals(orderType)) {
                return PrintMakingStatusEnum.resolveText(logisticsStatus);
            }
            return "处理中";
        }
        if (PhotoOrderStatusEnum.SHIPPED.getCode().equals(status)) {
            return "待收货";
        }
        if (PhotoOrderStatusEnum.COMPLETED.getCode().equals(status) || PhotoOrderStatusEnum.DONE.getCode().equals(status)) {
            return PhotoOrderTypeEnum.PRINT.getCode().equals(orderType) ? "已收货" : "已完成";
        }
        if (PhotoOrderStatusEnum.CANCELED.getCode().equals(status)) {
            return "已取消";
        }
        if (PhotoOrderStatusEnum.REFUNDED.getCode().equals(status)) {
            return "已退款";
        }
        return "已支付";
    }

    private String resolveLogisticsStatusText(PhotoOrder order) {
        if (!PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            return "";
        }
        if (PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus())) {
            return "已发货";
        }
        if (PhotoOrderStatusEnum.COMPLETED.getCode().equals(order.getOrderStatus())
                || PhotoOrderStatusEnum.DONE.getCode().equals(order.getOrderStatus())) {
            return "已收货";
        }
        if ("shipped".equals(order.getLogisticsStatus())) {
            return "已发货";
        }
        if ("received".equals(order.getLogisticsStatus())) {
            return "已收货";
        }
        return PrintMakingStatusEnum.resolveText(order.getLogisticsStatus());
    }

    private String mapOrderTypeText(String orderType) {
        return PhotoOrderTypeEnum.fromCode(orderType).getDesc();
    }
}
