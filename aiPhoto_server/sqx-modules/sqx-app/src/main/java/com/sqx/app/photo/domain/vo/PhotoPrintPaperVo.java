package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "冲印相纸类型视图")
public class PhotoPrintPaperVo {

    private Long id;
    private String paperCode;
    private String paperName;
    private String description;
    private Integer status;
    private Integer sort;
}
