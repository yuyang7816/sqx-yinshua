package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评价分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "评价分页入参")
public class PhotoReviewPageBo extends PageParam {

    @Schema(description = "审核状态")
    private String status;

    @Schema(description = "满意度")
    private String reviewLevel;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户昵称")
    private String userNickname;
}
