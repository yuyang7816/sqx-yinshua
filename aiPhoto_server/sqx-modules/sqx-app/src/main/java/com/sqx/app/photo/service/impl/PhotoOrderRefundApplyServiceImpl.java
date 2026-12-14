package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoOrderRefundApplyService;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyAuditBo;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyBo;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyPageBo;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundBo;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.entity.PhotoOrderRefundApply;
import com.sqx.app.photo.domain.vo.PhotoOrderRefundApplyVo;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.service.PhotoOrderRefundApplyService;
import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.photo.service.PhotoOrderRefundService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PhotoOrderRefundApplyServiceImpl implements PhotoOrderRefundApplyService {

    private static final Set<String> REFUNDABLE_STATUS = new HashSet<>(Arrays.asList(
            PhotoOrderStatusEnum.PAID.getCode(),
            PhotoOrderStatusEnum.DOING.getCode(),
            PhotoOrderStatusEnum.SHIPPED.getCode(),
            PhotoOrderStatusEnum.COMPLETED.getCode(),
            PhotoOrderStatusEnum.DONE.getCode()
    ));

    @Resource
    private IPhotoOrderRefundApplyService photoOrderRefundApplyService;
    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private PhotoOrderRefundService photoOrderRefundService;
    @Resource
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;
    @Resource
    private IUserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(Long userId, PhotoOrderRefundApplyBo bo) {
        PhotoOrder order = photoOrderService.getById(bo.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权申请该订单退款");
        }
        validateRefundable(order);
        long pendingCount = photoOrderRefundApplyService.count(new LambdaQueryWrapper<PhotoOrderRefundApply>()
                .eq(PhotoOrderRefundApply::getOrderId, order.getId())
                .eq(PhotoOrderRefundApply::getStatus, "pending"));
        if (pendingCount > 0) {
            throw new BizException("该订单已有待审核的退款申请");
        }
        PhotoOrderRefundApply apply = new PhotoOrderRefundApply();
        apply.setUserId(userId);
        apply.setOrderId(order.getId());
        apply.setOrderNo(order.getOrderNo());
        apply.setOrderType(order.getOrderType());
        apply.setReason(StringUtils.trimToEmpty(bo.getReason()));
        apply.setStatus("pending");
        photoOrderRefundApplyService.save(apply);
    }

    @Override
    public IPage<PhotoOrderRefundApplyVo> page(Long userId, PhotoOrderRefundApplyPageBo bo) {
        List<Long> userIds = resolveUserIds(userId, bo.getUserPhone(), bo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyPage(bo);
        }
        Page<PhotoOrderRefundApply> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoOrderRefundApply> wrapper = new LambdaQueryWrapper<PhotoOrderRefundApply>()
                .eq(userId != null, PhotoOrderRefundApply::getUserId, userId)
                .in(userIds != null, PhotoOrderRefundApply::getUserId, userIds)
                .eq(StringUtils.isNotBlank(bo.getStatus()), PhotoOrderRefundApply::getStatus, bo.getStatus())
                .like(StringUtils.isNotBlank(bo.getOrderNo()), PhotoOrderRefundApply::getOrderNo, StringUtils.trimToEmpty(bo.getOrderNo()))
                .orderByDesc(PhotoOrderRefundApply::getCreateTime);
        IPage<PhotoOrderRefundApply> dataPage = photoOrderRefundApplyService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(PhotoOrderRefundApplyAuditBo bo) {
        PhotoOrderRefundApply apply = photoOrderRefundApplyService.getById(bo.getId());
        if (apply == null) {
            throw new BizException("退款申请不存在");
        }
        if (!"pending".equals(apply.getStatus())) {
            throw new BizException("该申请已处理");
        }
        if ("approved".equals(bo.getStatus())) {
            PhotoOrderRefundBo refundBo = new PhotoOrderRefundBo();
            refundBo.setId(apply.getOrderId());
            refundBo.setReason(StringUtils.defaultIfBlank(bo.getAdminReply(), apply.getReason()));
            refundBo.setRefundToBalance(bo.getRefundToBalance());
            photoOrderRefundService.refundOrder(refundBo);
            apply.setStatus("approved");
        } else if ("rejected".equals(bo.getStatus())) {
            apply.setStatus("rejected");
        } else {
            throw new BizException("无效的审核结果");
        }
        apply.setAdminReply(StringUtils.trimToEmpty(bo.getAdminReply()));
        apply.setAuditTime(LocalDateTime.now());
        photoOrderRefundApplyService.updateById(apply);
    }

    private void validateRefundable(PhotoOrder order) {
        if (PhotoOrderStatusEnum.REFUNDED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("订单已退款");
        }
        if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(order.getOrderStatus())) {
            throw new BizException("待支付订单请直接取消");
        }
        if (PhotoOrderStatusEnum.CANCELED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("订单已取消");
        }
        if (!"paid".equals(order.getPayStatus())) {
            throw new BizException("仅已支付订单可申请退款");
        }
        if (!REFUNDABLE_STATUS.contains(order.getOrderStatus())) {
            throw new BizException("当前订单状态不可申请退款");
        }
        if (PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())
                && PhotoOrderStatusEnum.SHIPPED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("已发货订单请先联系客服拒收后再申请退款");
        }
    }

    private PhotoOrderRefundApplyVo toVo(PhotoOrderRefundApply apply) {
        PhotoOrderRefundApplyVo vo = new PhotoOrderRefundApplyVo();
        vo.setId(apply.getId());
        vo.setUserId(apply.getUserId());
        vo.setOrderId(apply.getOrderId());
        vo.setOrderNo(apply.getOrderNo());
        vo.setOrderType(apply.getOrderType());
        vo.setOrderTypeText(PhotoOrderTypeEnum.fromCode(apply.getOrderType()).getDesc());
        vo.setReason(apply.getReason());
        vo.setStatus(apply.getStatus());
        vo.setStatusText(mapApplyStatusText(apply.getStatus()));
        vo.setAdminReply(apply.getAdminReply());
        vo.setAuditTime(apply.getAuditTime());
        vo.setCreateTime(apply.getCreateTime());
        if (apply.getUserId() != null) {
            UserEntity user = userService.getById(apply.getUserId());
            if (user != null) {
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
            }
        }
        PhotoOrder order = photoOrderService.getById(apply.getOrderId());
        if (order != null) {
            vo.setOrderTitle(order.getTitle());
            vo.setOrderStatus(order.getOrderStatus());
            vo.setOrderStatusText(mapOrderStatusText(order.getOrderStatus()));
            vo.setPayAmount(order.getPayAmount());
            vo.setPayChannel(order.getPayChannel());
            vo.setPayChannelText(photoOrderChannelRefundService.mapPayChannelText(order.getPayChannel()));
        }
        return vo;
    }

    private String mapOrderStatusText(String status) {
        if (PhotoOrderStatusEnum.PENDING_PAY.getCode().equals(status)) {
            return "待支付";
        }
        if (PhotoOrderStatusEnum.DOING.getCode().equals(status)) {
            return "制作中";
        }
        if (PhotoOrderStatusEnum.SHIPPED.getCode().equals(status)) {
            return "已发货";
        }
        if (PhotoOrderStatusEnum.COMPLETED.getCode().equals(status)) {
            return "已收货";
        }
        if (PhotoOrderStatusEnum.DONE.getCode().equals(status)) {
            return "已完成";
        }
        if (PhotoOrderStatusEnum.CANCELED.getCode().equals(status)) {
            return "已取消";
        }
        if (PhotoOrderStatusEnum.REFUNDED.getCode().equals(status)) {
            return "已退款";
        }
        return status;
    }

    private String mapApplyStatusText(String status) {
        if ("pending".equals(status)) {
            return "待审核";
        }
        if ("approved".equals(status)) {
            return "已通过";
        }
        if ("rejected".equals(status)) {
            return "已拒绝";
        }
        return status;
    }

    private List<Long> resolveUserIds(Long userId, String userPhone, String userNickname) {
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

    private IPage<PhotoOrderRefundApplyVo> emptyPage(PhotoOrderRefundApplyPageBo bo) {
        Page<PhotoOrderRefundApplyVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }
}
