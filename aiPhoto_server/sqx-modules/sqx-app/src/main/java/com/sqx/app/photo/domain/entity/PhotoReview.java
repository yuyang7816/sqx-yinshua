package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 修复评价
 */
@Data
@TableName("photo_review")
@Schema(description = "修复评价")
public class PhotoReview implements Serializable {

    @TableId(type = IdType.AUTO)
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

    @Schema(description = "满意度")
    private String reviewLevel;

    @Schema(description = "满意度标签")
    private String reviewLabel;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "审核状态")
    private String status;

    @Schema(description = "是否推荐首页")
    private Integer recommendFlag;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
