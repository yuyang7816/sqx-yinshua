package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "冲印报价结果")
public class PhotoPrintQuoteVo {

    private Long printSkuId;
    private String printSize;
    private String skuName;
    private Integer printQuantity;
    private List<Long> addonIds;
    private List<PhotoPrintQuoteLineVo> lines;
    private BigDecimal goodsAmount;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private Boolean vipActive;
    private Boolean includeSave;
    private String promoText;
    private String printSpecRemark;
}
