package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "退款申请审核")
public class PhotoOrderRefundApplyAuditBo {

    @NotNull(message = "申请ID不能为空")
    private Long id;

    @NotBlank(message = "审核结果不能为空")
    private String status;

    private String adminReply;

    private Boolean refundToBalance;
}
