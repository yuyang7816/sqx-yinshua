package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 修复记录详情入参
 */
@Data
@Schema(description = "修复记录详情入参")
public class RepairRecordInfoBo {

    @NotNull(message = "记录ID不能为空")
    @Schema(description = "记录ID")
    private Long id;
}
