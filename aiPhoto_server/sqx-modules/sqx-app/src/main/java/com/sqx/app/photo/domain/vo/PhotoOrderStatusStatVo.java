package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单状态分布
 */
@Data
@Schema(description = "订单状态分布")
public class PhotoOrderStatusStatVo {

    @Schema(description = "状态编码")
    private String status;

    @Schema(description = "状态名称")
    private String label;

    @Schema(description = "数量")
    private Integer count;
}
