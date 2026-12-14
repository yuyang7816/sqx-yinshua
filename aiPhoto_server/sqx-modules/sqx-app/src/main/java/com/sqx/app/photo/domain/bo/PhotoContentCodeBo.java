package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 内容配置编码入参
 */
@Data
@Schema(description = "内容配置编码入参")
public class PhotoContentCodeBo {

    @NotBlank(message = "配置编码不能为空")
    @Schema(description = "配置编码")
    private String configCode;
}
