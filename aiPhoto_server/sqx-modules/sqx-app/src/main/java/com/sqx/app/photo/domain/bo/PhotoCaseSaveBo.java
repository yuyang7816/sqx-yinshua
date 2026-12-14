package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 案例保存入参
 */
@Data
@Schema(description = "案例保存入参")
public class PhotoCaseSaveBo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "来源类型")
    private String sourceType;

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
}
