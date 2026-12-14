package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 邀请信息视图
 */
@Data
@Schema(description = "邀请信息视图")
public class PhotoInviteVo {

    @Schema(description = "累计邀请人数")
    private Integer count;

    @Schema(description = "剩余奖励次数")
    private Integer rewardTimes;

    @Schema(description = "邀请码")
    private String inviteCode;

    @Schema(description = "分享文案")
    private String shareText;

    @Schema(description = "邀请海报图片")
    private String posterUrl;

    @Schema(description = "邀请说明")
    private List<String> inviteRules;

    @Schema(description = "好友列表")
    private List<PhotoInviteFriendVo> friends;
}
