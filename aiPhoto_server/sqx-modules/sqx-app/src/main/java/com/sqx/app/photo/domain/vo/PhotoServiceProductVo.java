package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 服务项目视图
 */
@Data
@Schema(description = "服务项目视图")
public class PhotoServiceProductVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "服务编码")
    private String serviceCode;

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "服务名称别名")
    private String title;

    @Schema(description = "服务描述")
    private String serviceDesc;

    @Schema(description = "描述别名")
    private String desc;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "背景色")
    private String bg;

    @Schema(description = "背景色(管理端)")
    private String bgColor;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "修复服务价格")
    private BigDecimal servicePrice;

    @Schema(description = "保存原图需支付的价格")
    private BigDecimal savePrice;

    @Schema(description = "价格文案")
    private String priceText;

    @Schema(description = "保存价格文案")
    private String savePriceText;

    @Schema(description = "价格说明")
    private String priceTip;

    @Schema(description = "AI提示词")
    private String aiPrompt;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}
