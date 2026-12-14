package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 邀请好友记录
 */
@Data
@TableName("photo_invite_friend")
@Schema(description = "邀请好友记录")
public class PhotoInviteFriend implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "邀请人ID")
    private Long inviterUserId;

    @Schema(description = "被邀请人ID")
    private Long inviteeUserId;

    @Schema(description = "好友昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "邀请渠道")
    private String channel;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "奖励说明")
    private String rewardText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
