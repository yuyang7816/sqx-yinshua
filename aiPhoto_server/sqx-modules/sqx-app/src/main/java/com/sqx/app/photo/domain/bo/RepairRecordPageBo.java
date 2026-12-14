package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 修复记录分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修复记录分页入参")
public class RepairRecordPageBo extends PageParam {

    @Schema(description = "筛选状态 all/pending_pay/processing/completed/can_review")
    private String filterStatus;

    @Schema(description = "保存状态 all/saved/unsaved")
    private String savedStatus;

    @Schema(description = "任务状态")
    private String taskStatus;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户昵称")
    private String userNickname;
}
