package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoInviteFriendService;
import com.sqx.app.photo.db.service.IPhotoInviteRewardService;
import com.sqx.app.photo.domain.entity.PhotoInviteFriend;
import com.sqx.app.photo.domain.entity.PhotoInviteReward;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoInviteServiceImplTest {

    @Mock
    private IUserService userService;
    @Mock
    private IPhotoInviteRewardService photoInviteRewardService;
    @Mock
    private IPhotoInviteFriendService photoInviteFriendService;

    @InjectMocks
    private PhotoInviteServiceImpl photoInviteService;

    private UserEntity inviter;
    private UserEntity invitee;

    @BeforeEach
    void setUp() {
        inviter = new UserEntity();
        inviter.setUserId(1L);
        inviter.setInvitationCode("INVITER1");
        inviter.setUserName("邀请人");

        invitee = new UserEntity();
        invitee.setUserId(2L);
        invitee.setInvitationCode("INVITEE2");
        invitee.setUserName("被邀请人");
    }

    @Test
    void handleInviteRegister_shouldRewardInviterWhenInviteCodeValid() {
        when(userService.getOne(any(LambdaQueryWrapper.class))).thenReturn(inviter);
        when(photoInviteFriendService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoInviteReward reward = new PhotoInviteReward();
        reward.setUserId(1L);
        reward.setInviteCount(1);
        reward.setRewardTimes(1);
        reward.setTotalRewardTimes(1);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(reward);

        photoInviteService.handleInviteRegister(invitee, "INVITER1");

        ArgumentCaptor<PhotoInviteFriend> friendCaptor = ArgumentCaptor.forClass(PhotoInviteFriend.class);
        verify(photoInviteFriendService).save(friendCaptor.capture());
        PhotoInviteFriend savedFriend = friendCaptor.getValue();
        assertEquals(1L, savedFriend.getInviterUserId());
        assertEquals(2L, savedFriend.getInviteeUserId());
        assertEquals("邀请链接", savedFriend.getChannel());
        assertEquals("已注册", savedFriend.getStatus());

        ArgumentCaptor<PhotoInviteReward> rewardCaptor = ArgumentCaptor.forClass(PhotoInviteReward.class);
        verify(photoInviteRewardService).updateById(rewardCaptor.capture());
        assertEquals(2, rewardCaptor.getValue().getInviteCount());
        assertEquals(2, rewardCaptor.getValue().getRewardTimes());
        assertEquals(2, rewardCaptor.getValue().getTotalRewardTimes());
    }

    @Test
    void grantRegisterReward_shouldGiveOneSaveOnFirstGrant() {
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        photoInviteService.grantRegisterReward(9L);

        ArgumentCaptor<PhotoInviteReward> captor = ArgumentCaptor.forClass(PhotoInviteReward.class);
        verify(photoInviteRewardService).save(captor.capture());
        assertEquals(9L, captor.getValue().getUserId());
        assertEquals(1, captor.getValue().getRewardTimes());
        assertEquals(1, captor.getValue().getTotalRewardTimes());
    }

    @Test
    void grantRegisterReward_shouldIgnoreWhenAlreadyGranted() {
        PhotoInviteReward reward = new PhotoInviteReward();
        reward.setUserId(9L);
        reward.setRewardTimes(1);
        reward.setTotalRewardTimes(1);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(reward);

        photoInviteService.grantRegisterReward(9L);

        verify(photoInviteRewardService, never()).updateById(any(PhotoInviteReward.class));
        verify(photoInviteRewardService, never()).save(any(PhotoInviteReward.class));
    }

    @Test
    void handleInviteRegister_shouldIgnoreSelfInvite() {
        photoInviteService.handleInviteRegister(invitee, "INVITEE2");

        verify(userService, never()).getOne(any(LambdaQueryWrapper.class));
        verify(photoInviteFriendService, never()).save(any(PhotoInviteFriend.class));
    }

    @Test
    void handleInviteRegister_shouldIgnoreWhenInviterNotFound() {
        when(userService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        photoInviteService.handleInviteRegister(invitee, "UNKNOWN");

        verify(photoInviteFriendService, never()).save(any(PhotoInviteFriend.class));
        verify(photoInviteRewardService, never()).updateById(any(PhotoInviteReward.class));
    }

    @Test
    void handleInviteRegister_shouldIgnoreBlankInviteCode() {
        photoInviteService.handleInviteRegister(invitee, "  ");

        verify(userService, never()).getOne(any(LambdaQueryWrapper.class));
    }

    @Test
    void handleInviteRegister_shouldIgnoreDuplicateInvite() {
        when(userService.getOne(any(LambdaQueryWrapper.class))).thenReturn(inviter);
        when(photoInviteFriendService.count(any(LambdaQueryWrapper.class))).thenReturn(1L);

        photoInviteService.handleInviteRegister(invitee, "INVITER1");

        verify(photoInviteFriendService, never()).save(any(PhotoInviteFriend.class));
    }

    @Test
    void handleInviteRegister_shouldCreateRewardWhenMissing() {
        when(userService.getOne(any(LambdaQueryWrapper.class))).thenReturn(inviter);
        when(photoInviteFriendService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        photoInviteService.handleInviteRegister(invitee, "INVITER1");

        verify(photoInviteRewardService).save(any(PhotoInviteReward.class));
        verify(photoInviteRewardService).updateById(any(PhotoInviteReward.class));
    }

    @Test
    void grantRegisterReward_shouldIgnoreNullUserId() {
        photoInviteService.grantRegisterReward(null);

        verify(photoInviteRewardService, never()).getOne(any(LambdaQueryWrapper.class));
    }

    @Test
    void handleInviteRegister_shouldIgnoreNullInvitee() {
        photoInviteService.handleInviteRegister(null, "INVITER1");

        verify(userService, never()).getOne(any(LambdaQueryWrapper.class));
    }
}
