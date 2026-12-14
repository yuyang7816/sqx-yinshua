package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@Schema(description = "冲印规格保存入参")
public class PhotoPrintSkuSaveBo {

    private String skuCode;

    private String skuName;

    @NotNull(message = "尺寸不能为空")
    private Long printSizeId;

    @NotNull(message = "相纸类型不能为空")
    private Long paperTypeId;

    private String printSize;
    private String paperType;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private String description;
    private Integer status;
    private Integer sort;
}
