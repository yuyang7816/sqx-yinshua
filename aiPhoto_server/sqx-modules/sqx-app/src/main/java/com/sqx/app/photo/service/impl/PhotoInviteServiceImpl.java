package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoInviteFriendService;
import com.sqx.app.photo.db.service.IPhotoInviteRewardService;
import com.sqx.app.photo.domain.entity.PhotoInviteFriend;
import com.sqx.app.photo.domain.entity.PhotoInviteReward;
import com.sqx.app.photo.service.PhotoInviteService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 邀请好友业务实现
 */
@Service
public class PhotoInviteServiceImpl implements PhotoInviteService {

    @Resource
    private IUserService userService;
    @Resource
    private IPhotoInviteRewardService photoInviteRewardService;
    @Resource
    private IPhotoInviteFriendService photoInviteFriendService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleInviteRegister(UserEntity invitee, String superiorInvitationCode) {
        if (invitee == null || invitee.getUserId() == null || StringUtils.isBlank(superiorInvitationCode)) {
            return;
        }
        String inviteCode = StringUtils.trim(superiorInvitationCode);
        if (StringUtils.equalsIgnoreCase(inviteCode, invitee.getInvitationCode())) {
            return;
        }
        UserEntity inviter = userService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getInvitationCode, inviteCode)
                .last("limit 1"));
        if (inviter == null || Objects.equals(inviter.getUserId(), invitee.getUserId())) {
            return;
        }
        long exists = photoInviteFriendService.count(new LambdaQueryWrapper<PhotoInviteFriend>()
                .eq(PhotoInviteFriend::getInviterUserId, inviter.getUserId())
                .eq(PhotoInviteFriend::getInviteeUserId, invitee.getUserId()));
        if (exists > 0) {
            return;
        }

        PhotoInviteFriend friend = new PhotoInviteFriend();
        friend.setInviterUserId(inviter.getUserId());
        friend.setInviteeUserId(invitee.getUserId());
        friend.setNickname(StringUtils.defaultIfBlank(invitee.getUserName(), "新用户"));
        friend.setAvatar(invitee.getAvatar());
        friend.setChannel("邀请链接");
        friend.setStatus("已注册");
        friend.setRewardText("邀请成功");
        photoInviteFriendService.save(friend);

        PhotoInviteReward reward = ensureInviteReward(inviter.getUserId());
        reward.setInviteCount(defaultInt(reward.getInviteCount()) + 1);
        reward.setRewardTimes(defaultInt(reward.getRewardTimes()) + 1);
        reward.setTotalRewardTimes(defaultInt(reward.getTotalRewardTimes()) + 1);
        photoInviteRewardService.updateById(reward);
    }

    private PhotoInviteReward ensureInviteReward(Long userId) {
        PhotoInviteReward reward = photoInviteRewardService.getOne(new LambdaQueryWrapper<PhotoInviteReward>()
                .eq(PhotoInviteReward::getUserId, userId)
                .last("limit 1"));
        if (reward != null) {
            return reward;
        }
        reward = new PhotoInviteReward();
        reward.setUserId(userId);
        reward.setInviteCount(0);
        reward.setRewardTimes(0);
        reward.setTotalRewardTimes(0);
        photoInviteRewardService.save(reward);
        return reward;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantRegisterReward(Long userId) {
        if (userId == null) {
            return;
        }
        PhotoInviteReward reward = ensureInviteReward(userId);
        if (defaultInt(reward.getTotalRewardTimes()) > 0) {
            return;
        }
        reward.setRewardTimes(defaultInt(reward.getRewardTimes()) + 1);
        reward.setTotalRewardTimes(defaultInt(reward.getTotalRewardTimes()) + 1);
        photoInviteRewardService.updateById(reward);
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }
}
