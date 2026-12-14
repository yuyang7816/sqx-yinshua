package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 反馈分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "反馈分页入参")
public class PhotoFeedbackPageBo extends PageParam {

    @Schema(description = "处理状态")
    private String status;
}
