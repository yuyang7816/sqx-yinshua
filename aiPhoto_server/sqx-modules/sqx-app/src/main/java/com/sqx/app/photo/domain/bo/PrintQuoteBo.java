package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import java.util.List;

@Data
@Schema(description = "冲印报价入参")
public class PrintQuoteBo {

    private Long printSkuId;

    @Schema(description = "冲印规格，兼容旧版")
    private String printSize;

    @Min(value = 1, message = "冲印数量至少为1")
    private Integer printQuantity;

    @Schema(description = "增值项ID列表")
    private List<Long> addonIds;
}
