package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 通用ID入参
 */
@Data
@Schema(description = "通用ID入参")
public class IdBo {

    @NotNull(message = "ID不能为空")
    @Schema(description = "主键")
    private Long id;
}
