package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 服务项目保存入参
 */
@Data
@Schema(description = "服务项目保存入参")
public class PhotoServiceProductSaveBo {

    @NotBlank(message = "服务编码不能为空")
    @Schema(description = "服务编码")
    private String serviceCode;

    @NotBlank(message = "服务名称不能为空")
    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "服务描述")
    private String serviceDesc;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "背景色")
    private String bgColor;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "价格文案")
    private String priceText;

    @Schema(description = "AI提示词")
    private String aiPrompt;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}
