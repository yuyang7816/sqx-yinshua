package com.sqx.app.photo.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 评价审核入参
 */
@Data
@Schema(description = "评价审核入参")
public class PhotoReviewAuditBo {

    @NotNull(message = "评价ID不能为空")
    @Schema(description = "评价ID")
    private Long id;

    @Schema(description = "审核状态 approved/rejected/hidden")
    private String status;

    @Schema(description = "是否推荐首页 0否 1是")
    private Integer recommendFlag;
}
