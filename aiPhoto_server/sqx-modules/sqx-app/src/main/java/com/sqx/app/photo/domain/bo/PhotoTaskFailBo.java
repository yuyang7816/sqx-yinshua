package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 任务失败原因
 */
@Data
@Schema(description = "任务失败原因")
public class PhotoTaskFailBo {

    @NotNull(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private Long id;

    @NotBlank(message = "失败原因不能为空")
    @Schema(description = "失败原因")
    private String failReason;
}
