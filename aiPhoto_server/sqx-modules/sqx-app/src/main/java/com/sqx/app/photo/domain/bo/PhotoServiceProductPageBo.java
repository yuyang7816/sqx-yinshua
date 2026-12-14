package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 服务项目分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "服务项目分页入参")
public class PhotoServiceProductPageBo extends PageParam {

    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "任务编号")
    private String taskNo;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户昵称")
    private String userNickname;
}
