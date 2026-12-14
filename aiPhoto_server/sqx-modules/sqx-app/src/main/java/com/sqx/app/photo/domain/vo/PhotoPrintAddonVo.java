package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "冲印增值项视图")
public class PhotoPrintAddonVo {

    private Long id;
    private String addonCode;
    private String addonName;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private BigDecimal displayPrice;
    private String chargeType;
    private String chargeTypeText;
    private String description;
    private Integer defaultSelected;
    private Integer status;
    private Integer sort;
}
