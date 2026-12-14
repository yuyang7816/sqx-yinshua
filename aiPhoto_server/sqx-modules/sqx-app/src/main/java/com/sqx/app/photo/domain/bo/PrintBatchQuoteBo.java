package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Schema(description = "合并冲印报价")
public class PrintBatchQuoteBo {

    @NotEmpty(message = "冲印明细不能为空")
    @Valid
    private List<PrintBatchItemBo> items;
}
