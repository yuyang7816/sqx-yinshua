package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 修复任务
 */
@Data
@TableName("photo_repair_task")
@Schema(description = "修复任务")
public class PhotoRepairTask implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "来源")
    private String sourceType;

    @Schema(description = "原图地址")
    private String originUrl;

    @Schema(description = "结果图地址")
    private String resultUrl;

    @Schema(description = "进度")
    private Integer progress;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "引擎")
    private String engineProvider;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "提交时间")
    private LocalDateTime submitTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
