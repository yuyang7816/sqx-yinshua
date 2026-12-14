package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 客服消息分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客服消息分页入参")
public class PhotoCsMessagePageBo extends PageParam {

    @NotNull(message = "会话ID不能为空")
    @Schema(description = "会话ID")
    private Long sessionId;
}
