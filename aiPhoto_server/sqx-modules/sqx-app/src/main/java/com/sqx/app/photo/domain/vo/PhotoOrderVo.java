package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单视图
 */
@Data
@Schema(description = "订单视图")
public class PhotoOrderVo {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单类型")
    private String orderType;

    @Schema(description = "订单类型文案")
    private String orderTypeText;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "价格展示")
    private String price;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "状态类型")
    private String statusType;

    @Schema(description = "状态文案")
    private String statusText;

    @Schema(description = "支付状态")
    private String payStatus;

    @Schema(description = "支付渠道")
    private String payChannel;

    @Schema(description = "修复记录ID")
    private Long recordId;

    @Schema(description = "修复前图")
    private String beforeImage;

    @Schema(description = "修复后图")
    private String afterImage;

    @Schema(description = "修复记录标题")
    private String recordTitle;

    @Schema(description = "服务名称")
    private String serviceTitle;

    @Schema(description = "是否已评价")
    private Boolean reviewed;

    @Schema(description = "是否可评价")
    private Boolean canReview;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "时间线")
    private List<PhotoOrderTimelineVo> timeline;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货电话")
    private String receiverPhone;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "区")
    private String district;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "完整收货地址")
    private String fullAddress;

    @Schema(description = "冲印规格")
    private String printSpec;

    @Schema(description = "物流状态")
    private String logisticsStatus;

    @Schema(description = "物流状态文案")
    private String logisticsStatusText;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "是否可确认收货")
    private Boolean canConfirmReceive;

    @Schema(description = "会员套餐ID")
    private Long vipPlanId;

    @Schema(description = "会员套餐名称")
    private String vipPlanName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "是否需要客户端拉起第三方支付")
    private Boolean needLaunchPay;

    @Schema(description = "第三方支付参数")
    private String payPayload;

    @Schema(description = "冲印明细")
    private List<PhotoPrintOrderItemVo> printItems;

    @Schema(description = "冲印照片数量")
    private Integer printItemCount;

    @Schema(description = "是否可申请退款")
    private Boolean canApplyRefund;

    @Schema(description = "退款申请状态")
    private String refundApplyStatus;

    @Schema(description = "退款申请状态文案")
    private String refundApplyStatusText;

    @Schema(description = "退款申请审核回复")
    private String refundApplyAdminReply;

    @Schema(description = "是否可修改收货地址")
    private Boolean canUpdateAddress;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "退款时间")
    private LocalDateTime refundTime;
}
