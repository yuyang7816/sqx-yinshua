package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 意见反馈提交入参
 */
@Data
@Schema(description = "意见反馈提交入参")
public class PhotoFeedbackSubmitBo {

    @Schema(description = "反馈类型")
    private String feedbackType;

    @NotBlank(message = "反馈内容不能为空")
    @Schema(description = "反馈内容")
    private String content;

    @Schema(description = "联系方式")
    private String contact;
}
