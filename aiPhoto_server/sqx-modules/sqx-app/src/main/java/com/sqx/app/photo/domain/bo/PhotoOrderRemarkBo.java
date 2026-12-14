package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 订单备注
 */
@Data
@Schema(description = "订单备注")
public class PhotoOrderRemarkBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long id;

    @NotBlank(message = "备注不能为空")
    @Schema(description = "备注")
    private String remark;
}
