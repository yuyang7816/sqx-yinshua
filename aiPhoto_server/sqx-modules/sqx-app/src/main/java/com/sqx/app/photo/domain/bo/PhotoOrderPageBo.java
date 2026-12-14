package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "订单分页入参")
public class PhotoOrderPageBo extends PageParam {

    @Schema(description = "订单类型 repair/print/vip/all")
    private String orderType;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "物流状态（冲印制作细分）")
    private String logisticsStatus;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户昵称")
    private String userNickname;
}
