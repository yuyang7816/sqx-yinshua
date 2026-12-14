package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 创建修复任务入参
 */
@Data
@Schema(description = "创建修复任务入参")
public class CreateRepairTaskBo {

    @Schema(description = "服务ID")
    private Long serviceId;

    @Schema(description = "服务编码")
    private String serviceCode;

    @NotBlank(message = "原图地址不能为空")
    @Schema(description = "原图地址")
    private String originUrl;

    @Schema(description = "来源 album/camera")
    private String sourceType;
}
