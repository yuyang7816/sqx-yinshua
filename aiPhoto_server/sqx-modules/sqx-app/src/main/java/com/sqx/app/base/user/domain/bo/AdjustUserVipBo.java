package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 调整用户会员时长入参
 */
@Data
@Schema(description = "调整用户会员时长入参")
public class AdjustUserVipBo {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @NotNull(message = "调整天数不能为空")
    @Min(value = 1, message = "调整天数至少为1天")
    @Schema(description = "调整天数")
    private Integer days;

    @NotBlank(message = "调整类型不能为空")
    @Schema(description = "调整类型 gift/reduce")
    private String adjustType;
}
