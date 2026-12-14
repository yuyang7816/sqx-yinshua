package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@Schema(description = "冲印相纸类型保存入参")
public class PhotoPrintPaperSaveBo {

    @NotBlank(message = "相纸编码不能为空")
    private String paperCode;

    @NotBlank(message = "相纸名称不能为空")
    private String paperName;

    private String description;
    private Integer status;
    private Integer sort;
}
