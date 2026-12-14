package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客服会话分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客服会话分页入参")
public class PhotoCsSessionPageBo extends PageParam {
}
