package com.sqx.app.base.user.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 收货地址分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "收货地址分页入参")
public class UserAddressPageBo extends PageParam {
}
