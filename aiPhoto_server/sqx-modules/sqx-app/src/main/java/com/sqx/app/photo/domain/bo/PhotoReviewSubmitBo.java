package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 修复评价提交入参
 */
@Data
@Schema(description = "修复评价提交入参")
public class PhotoReviewSubmitBo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "修复记录ID")
    private Long repairRecordId;

    @NotBlank(message = "满意度不能为空")
    @Schema(description = "满意度 satisfied/okay/unsatisfied")
    private String reviewLevel;

    @Schema(description = "评价内容")
    private String content;
}
