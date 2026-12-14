package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "冲印全局配置视图")
public class PhotoPrintSettingVo {

    private Long id;
    private BigDecimal shippingFee;
    private BigDecimal freeShippingAmount;
    private Integer includeSave;
    private String promoText;
}
