package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "冲印尺寸视图")
public class PhotoPrintSizeVo {

    private Long id;
    private String sizeCode;
    private String sizeName;
    private String description;
    private Integer status;
    private Integer sort;
}
