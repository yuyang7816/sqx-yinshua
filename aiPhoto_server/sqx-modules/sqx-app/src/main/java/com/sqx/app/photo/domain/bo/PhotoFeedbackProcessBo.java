package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 意见反馈处理入参
 */
@Data
@Schema(description = "意见反馈处理入参")
public class PhotoFeedbackProcessBo {

    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈ID")
    private Long id;

    @NotBlank(message = "处理状态不能为空")
    @Schema(description = "处理状态 processing/resolved")
    private String status;

    @Schema(description = "处理回复")
    private String reply;
}
