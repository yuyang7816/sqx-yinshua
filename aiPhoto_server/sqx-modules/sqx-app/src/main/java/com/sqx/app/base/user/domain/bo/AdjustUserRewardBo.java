package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "调整用户免费保存次数")
public class AdjustUserRewardBo {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @NotNull(message = "免费保存次数不能为空")
    @Min(value = 0, message = "免费保存次数不能小于0")
    @Schema(description = "免费保存次数")
    private Integer rewardTimes;
}
