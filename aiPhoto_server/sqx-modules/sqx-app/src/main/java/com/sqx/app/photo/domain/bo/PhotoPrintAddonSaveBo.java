package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
@Schema(description = "冲印增值项保存入参")
public class PhotoPrintAddonSaveBo {

    @NotBlank(message = "增值项编码不能为空")
    private String addonCode;

    @NotBlank(message = "增值项名称不能为空")
    private String addonName;

    private BigDecimal price;
    private BigDecimal vipPrice;
    private String chargeType;
    private String description;
    private Integer defaultSelected;
    private Integer status;
    private Integer sort;
}
