package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 服务项目更新入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "服务项目更新入参")
public class PhotoServiceProductUpdateBo extends PhotoServiceProductSaveBo {

    @NotNull(message = "ID不能为空")
    @Schema(description = "主键")
    private Long id;
}
