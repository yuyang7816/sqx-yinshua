package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 内容配置保存入参
 */
@Data
@Schema(description = "内容配置保存入参")
public class PhotoContentSaveBo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "配置编码")
    private String configCode;

    @Schema(description = "配置名称")
    private String configName;

    @Schema(description = "配置类型")
    private String configType;

    @Schema(description = "内容JSON")
    private String contentJson;

    @Schema(description = "状态")
    private Integer status;
}
