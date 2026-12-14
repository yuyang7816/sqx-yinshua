package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 修复任务视图
 */
@Data
@Schema(description = "修复任务视图")
public class RepairTaskVo {

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务编号")
    private String taskNo;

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

    @Schema(description = "记录ID")
    private Long recordId;

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "原图地址")
    private String originUrl;

    @Schema(description = "结果图地址")
    private String resultUrl;

    @Schema(description = "是否需要客户端下载临时图并上传OSS")
    private Boolean needClientPersist;

    @Schema(description = "进度")
    private Integer progress;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "是否需要创建修复订单")
    private Boolean needRepairOrder;

    @Schema(description = "服务价格")
    private BigDecimal servicePrice;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "完成时间")
    private LocalDateTime finishTime;
}
