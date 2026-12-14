package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Schema(description = "合并冲印明细项")
public class PrintBatchItemBo {

    @NotNull(message = "修复记录ID不能为空")
    @Schema(description = "修复记录ID")
    private Long repairRecordId;

    private Long printSkuId;

    private String printSize;

    @Min(value = 1, message = "冲印数量至少为1")
    private Integer printQuantity;

    private List<Long> addonIds;
}
