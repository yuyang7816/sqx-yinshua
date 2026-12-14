package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 邀请好友视图
 */
@Data
@Schema(description = "邀请好友视图")
public class PhotoInviteFriendVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "渠道")
    private String channel;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "奖励说明")
    private String rewardText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "邀请时间")
    private LocalDateTime invitedAt;
}
