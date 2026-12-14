package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "冲印规格批量生成结果")
public class PhotoPrintSkuGenerateVo {

    @Schema(description = "本次新增规格数")
    private Integer createdCount;

    @Schema(description = "已存在而跳过的组合数")
    private Integer skippedCount;

    @Schema(description = "尺寸×相纸理论组合总数")
    private Integer totalCount;
}
