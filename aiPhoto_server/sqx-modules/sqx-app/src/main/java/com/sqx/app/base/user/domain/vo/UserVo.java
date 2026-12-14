package com.sqx.app.base.user.domain.vo;

import com.sqx.app.base.user.domain.entity.UserEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

import com.sqx.app.photo.domain.vo.PhotoInviteFriendVo;

/**
 * @author chengming
 * @since 2025/10/20
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserVo extends UserEntity {

    @Schema(description = "账号状态文案")
    private String statusText;

    @Schema(description = "用户类型文案")
    private String userTypeText;

    @Schema(description = "性别文案")
    private String sexText;

    @Schema(description = "手机类型文案")
    private String sysPhoneText;

    @Schema(description = "是否有效会员")
    private Boolean vipActive;

    @Schema(description = "会员状态文案")
    private String vipStatusText;

    @Schema(description = "钱包ID")
    private Long walletId;

    @Schema(description = "钱包余额")
    private BigDecimal walletBalance;

    @Schema(description = "剩余免费保存次数")
    private Integer rewardTimes;

    @Schema(description = "累计邀请人数")
    private Integer inviteCount;

    @Schema(description = "累计奖励次数")
    private Integer totalRewardTimes;

    @Schema(description = "佣金余额")
    private BigDecimal commissionBalance;

    @Schema(description = "邀请好友列表")
    private List<PhotoInviteFriendVo> inviteFriends;
}
