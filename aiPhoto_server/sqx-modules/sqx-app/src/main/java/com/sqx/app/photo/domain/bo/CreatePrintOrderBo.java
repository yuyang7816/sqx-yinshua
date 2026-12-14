package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 创建冲印订单入参
 */
@Data
@Schema(description = "创建冲印订单入参")
public class CreatePrintOrderBo {

    @NotNull(message = "修复记录ID不能为空")
    @Schema(description = "修复记录ID")
    private Long repairRecordId;

    @NotBlank(message = "收货人不能为空")
    @Schema(description = "收货人")
    private String receiverName;

    @NotBlank(message = "收货电话不能为空")
    @Schema(description = "收货电话")
    private String receiverPhone;

    @NotBlank(message = "省份不能为空")
    @Schema(description = "省")
    private String province;

    @NotBlank(message = "城市不能为空")
    @Schema(description = "市")
    private String city;

    @NotBlank(message = "区县不能为空")
    @Schema(description = "区")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "冲印规格SKU ID")
    private Long printSkuId;

    @Schema(description = "冲印规格，如6寸")
    private String printSize;

    @Min(value = 1, message = "冲印数量至少为1")
    @Schema(description = "冲印数量")
    private Integer printQuantity;

    @Schema(description = "增值项ID列表")
    private java.util.List<Long> addonIds;
}
