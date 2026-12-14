package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 冲印订单发货入参
 */
@Data
@Schema(description = "冲印订单发货入参")
public class PhotoOrderShipBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long id;

    @NotBlank(message = "物流公司不能为空")
    @Schema(description = "物流公司")
    private String logisticsCompany;

    @NotBlank(message = "物流单号不能为空")
    @Schema(description = "物流单号")
    private String logisticsNo;
}
