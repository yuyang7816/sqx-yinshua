package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 修复记录批量冲印状态更新
 */
@Data
@Schema(description = "修复记录批量冲印状态更新")
public class PhotoRecordBatchPrintBo {

    @NotEmpty(message = "请选择修复记录")
    @Schema(description = "修复记录ID列表")
    private List<Long> recordIds;

    @NotBlank(message = "冲印状态不能为空")
    @Schema(description = "冲印制作状态 pending_make/printing/packaging")
    private String printMakingStatus;
}
