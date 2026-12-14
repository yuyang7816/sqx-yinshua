package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 修复记录
 */
@Data
@TableName("photo_repair_record")
@Schema(description = "修复记录")
public class PhotoRepairRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "来源")
    private String sourceType;

    @Schema(description = "原图地址")
    private String originUrl;

    @Schema(description = "结果图地址")
    private String resultUrl;

    @Schema(description = "缩略图")
    private String thumbUrl;

    @Schema(description = "是否已保存")
    private Integer savedFlag;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "保存时间")
    private LocalDateTime savedAt;

    @Schema(description = "记录状态")
    private String recordStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
