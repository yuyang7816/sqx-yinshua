package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 修复记录视图
 */
@Data
@Schema(description = "修复记录视图")
public class RepairRecordVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "任务状态")
    private String taskStatus;

    @Schema(description = "任务状态文案")
    private String taskStatusText;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "服务名称")
    private String serviceTitle;

    @Schema(description = "原图地址")
    private String filePath;

    @Schema(description = "结果图地址")
    private String resultFilePath;

    @Schema(description = "缩略图")
    private String thumbUrl;

    @Schema(description = "是否已保存")
    private Boolean saved;

    @Schema(description = "保存文案")
    private String savedText;

    @Schema(description = "记录状态")
    private String recordStatus;

    @Schema(description = "记录状态文案")
    private String recordStatusText;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "订单状态文案")
    private String orderStatusText;

    @Schema(description = "待支付修复订单ID")
    private Long pendingRepairOrderId;

    @Schema(description = "待支付修复订单价格")
    private String pendingRepairOrderPrice;

    @Schema(description = "是否已评价")
    private Boolean reviewed;

    @Schema(description = "关联修复订单ID")
    private Long repairOrderId;

    @Schema(description = "是否可评价")
    private Boolean canReview;

    @Schema(description = "关联冲印订单ID")
    private Long printOrderId;

    @Schema(description = "冲印订单状态")
    private String printOrderStatus;

    @Schema(description = "冲印订单状态文案")
    private String printOrderStatusText;

    @Schema(description = "冲印制作状态")
    private String printMakingStatus;

    @Schema(description = "冲印制作状态文案")
    private String printMakingStatusText;

    @Schema(description = "是否存在进行中冲印订单")
    private Boolean hasActivePrintOrder;

    @Schema(description = "是否可合并冲印")
    private Boolean canMergePrint;

    @Schema(description = "不可合并冲印原因")
    private String cannotMergePrintReason;

    @Schema(description = "修复服务价格")
    private java.math.BigDecimal servicePrice;

    @Schema(description = "修复服务价格文案")
    private String servicePriceText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
