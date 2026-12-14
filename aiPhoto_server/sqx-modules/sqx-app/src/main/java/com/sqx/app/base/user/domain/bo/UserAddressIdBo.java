package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@Schema(description = "地址ID入参")
public class UserAddressIdBo {

    @NotNull(message = "地址ID不能为空")
    private Long id;
}
