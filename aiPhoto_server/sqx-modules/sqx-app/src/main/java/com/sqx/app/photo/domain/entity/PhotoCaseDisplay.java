package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首页案例
 */
@Data
@TableName("photo_case_display")
@Schema(description = "首页案例")
public class PhotoCaseDisplay implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "评价ID")
    private Long reviewId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subtitle;

    @Schema(description = "修复前图")
    private String beforeUrl;

    @Schema(description = "修复后图")
    private String afterUrl;

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "亮点JSON")
    private String highlightsJson;

    @Schema(description = "案例故事")
    private String story;

    @Schema(description = "结果描述")
    private String resultDesc;

    @Schema(description = "满意度")
    private String reviewLevel;

    @Schema(description = "满意度标签")
    private String reviewLabel;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
