package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端修复评价视图
 */
@Data
@Schema(description = "管理端修复评价视图")
public class PhotoReviewVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "修复记录ID")
    private Long repairRecordId;

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "服务名称")
    private String serviceTitle;

    @Schema(description = "满意度")
    private String reviewLevel;

    @Schema(description = "满意度标签")
    private String reviewLabel;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "审核状态")
    private String status;

    @Schema(description = "审核状态文案")
    private String statusText;

    @Schema(description = "是否推荐首页")
    private Integer recommendFlag;

    @Schema(description = "修复前图")
    private String beforeImage;

    @Schema(description = "修复后图")
    private String afterImage;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
