package com.sqx.app.photo.service;

import com.sqx.app.base.user.domain.entity.UserEntity;

/**
 * 邀请好友业务
 */
public interface PhotoInviteService {

    /**
     * 被邀请人注册成功后处理邀请关系
     *
     * @param invitee                被邀请人
     * @param superiorInvitationCode 上级邀请码
     */
    void handleInviteRegister(UserEntity invitee, String superiorInvitationCode);

    /**
     * 新用户注册赠送 1 次免费保存
     *
     * @param userId 用户ID
     */
    void grantRegisterReward(Long userId);
}
