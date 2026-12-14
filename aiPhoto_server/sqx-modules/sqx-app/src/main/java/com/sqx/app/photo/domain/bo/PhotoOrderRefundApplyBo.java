package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Schema(description = "提交退款申请")
public class PhotoOrderRefundApplyBo {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotBlank(message = "请填写退款原因")
    private String reason;
}
