package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 创建会员订单入参
 */
@Data
@Schema(description = "创建会员订单入参")
public class CreateVipOrderBo {

    @NotNull(message = "会员套餐ID不能为空")
    @Schema(description = "会员套餐ID")
    private Long vipPlanId;
}
