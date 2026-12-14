package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "冲印相纸类型更新入参")
public class PhotoPrintPaperUpdateBo extends PhotoPrintPaperSaveBo {

    @NotNull(message = "ID不能为空")
    private Long id;
}
