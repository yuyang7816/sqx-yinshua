package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "冲印可选项")
public class PhotoPrintOptionsVo {

    private List<PhotoPrintSizeVo> sizes;
    private List<PhotoPrintPaperVo> papers;
    private List<PhotoPrintSkuVo> skus;
    private List<PhotoPrintAddonVo> addons;
    private PhotoPrintSettingVo setting;
    private BigDecimal startPrice;
    private String startPriceText;
    private Boolean vipActive;
}
