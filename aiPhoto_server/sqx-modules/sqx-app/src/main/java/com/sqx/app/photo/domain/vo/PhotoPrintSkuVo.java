package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "冲印规格视图")
public class PhotoPrintSkuVo {

    private Long id;
    private String skuCode;
    private String skuName;
    private Long printSizeId;
    private Long paperTypeId;
    private String printSize;
    private String paperType;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private BigDecimal displayPrice;
    private String description;
    private Integer status;
    private Integer sort;
}
