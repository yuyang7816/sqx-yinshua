package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 客户端转存修复结果入参
 */
@Data
@Schema(description = "客户端转存修复结果入参")
public class RepairPersistResultBo {

    @NotNull(message = "任务ID不能为空")
    @Schema(description = "任务ID")
    private Long taskId;

    @NotBlank(message = "结果图地址不能为空")
    @Schema(description = "file/upload 返回的 OSS 地址")
    private String resultUrl;
}
