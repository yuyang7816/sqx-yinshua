package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "冲印订单明细视图")
public class PhotoPrintOrderItemVo {

    private Long id;

    private Long repairRecordId;

    private String recordTitle;

    private String beforeImage;

    private String afterImage;

    private Long printSkuId;

    private String printSize;

    private Integer printQuantity;

    private String itemSpec;
}
