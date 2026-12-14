package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 邀请记录分页入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "邀请记录分页入参")
public class PhotoInviteFriendPageBo extends PageParam {

    @Schema(description = "邀请人手机号")
    private String inviterPhone;

    @Schema(description = "被邀请人手机号")
    private String inviteePhone;

    @Schema(description = "邀请渠道")
    private String channel;
}
