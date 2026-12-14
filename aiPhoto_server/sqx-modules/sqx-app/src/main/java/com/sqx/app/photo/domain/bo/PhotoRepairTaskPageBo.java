package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 修复任务分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修复任务分页入参")
public class PhotoRepairTaskPageBo extends PageParam {

    @Schema(description = "任务状态")
    private String status;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户昵称")
    private String userNickname;
}
