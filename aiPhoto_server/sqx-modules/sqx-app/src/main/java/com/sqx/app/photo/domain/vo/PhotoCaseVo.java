package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 首页案例视图
 */
@Data
@Schema(description = "首页案例视图")
public class PhotoCaseVo {

    @Schema(description = "案例ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "来源类型")
    private String caseType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subtitle;

    @Schema(description = "修复前图")
    private String beforeImage;

    @Schema(description = "修复后图")
    private String afterImage;

    @Schema(description = "原图路径")
    private String filePath;

    @Schema(description = "结果图路径")
    private String resultFilePath;

    @Schema(description = "服务名称")
    private String serviceTitle;

    @Schema(description = "满意度")
    private String reviewLevel;

    @Schema(description = "满意度标签")
    private String reviewLabel;

    @Schema(description = "记录ID")
    private Long recordId;

    @Schema(description = "评价ID")
    private Long feedbackId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "亮点JSON")
    private String highlightsJson;

    @Schema(description = "案例故事")
    private String story;

    @Schema(description = "结果描述")
    private String resultDesc;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态 1展示 0隐藏")
    private Integer status;
}
