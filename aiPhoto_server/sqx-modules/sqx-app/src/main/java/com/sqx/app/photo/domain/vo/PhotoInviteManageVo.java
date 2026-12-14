package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端邀请记录
 */
@Data
@Schema(description = "管理端邀请记录")
public class PhotoInviteManageVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "邀请人ID")
    private Long inviterUserId;

    @Schema(description = "邀请人昵称")
    private String inviterNickname;

    @Schema(description = "邀请人手机号")
    private String inviterPhone;

    @Schema(description = "邀请码")
    private String inviterInvitationCode;

    @Schema(description = "被邀请人ID")
    private Long inviteeUserId;

    @Schema(description = "被邀请人昵称")
    private String inviteeNickname;

    @Schema(description = "被邀请人手机号")
    private String inviteePhone;

    @Schema(description = "邀请渠道")
    private String channel;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "奖励说明")
    private String rewardText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "邀请时间")
    private LocalDateTime invitedAt;
}
