package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@Schema(description = "冲印尺寸保存入参")
public class PhotoPrintSizeSaveBo {

    @NotBlank(message = "尺寸编码不能为空")
    private String sizeCode;

    @NotBlank(message = "尺寸名称不能为空")
    private String sizeName;

    private String description;
    private Integer status;
    private Integer sort;
}
