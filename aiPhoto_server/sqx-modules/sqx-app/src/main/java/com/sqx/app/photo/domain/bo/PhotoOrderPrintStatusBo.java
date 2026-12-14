package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 冲印制作状态更新入参
 */
@Data
@Schema(description = "冲印制作状态更新入参")
public class PhotoOrderPrintStatusBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long id;

    @NotBlank(message = "制作状态不能为空")
    @Schema(description = "制作状态 pending_make/printing/packaging")
    private String logisticsStatus;
}
