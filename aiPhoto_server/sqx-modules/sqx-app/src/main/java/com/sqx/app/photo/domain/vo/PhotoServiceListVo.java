package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 修复服务列表视图
 */
@Data
@Schema(description = "修复服务列表视图")
public class PhotoServiceListVo {

    @Schema(description = "服务列表")
    private List<PhotoServiceProductVo> list;

    @Schema(description = "剩余免费保存次数")
    private Integer rewardTimes;

    @Schema(description = "是否有效会员")
    private Boolean vipActive;

    @Schema(description = "当前是否可免费保存")
    private Boolean freeSaveAvailable;

    @Schema(description = "保存收费说明")
    private String savePriceTip;
}
