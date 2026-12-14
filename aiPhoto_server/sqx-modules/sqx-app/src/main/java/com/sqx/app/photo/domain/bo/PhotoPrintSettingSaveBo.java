package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "冲印全局配置保存入参")
public class PhotoPrintSettingSaveBo {

    private BigDecimal shippingFee;
    private BigDecimal freeShippingAmount;
    private Integer includeSave;
    private String promoText;
}
