package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.bo.AdjustUserRewardBo;
import com.sqx.app.base.user.domain.bo.AdjustUserVipBo;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.enums.UserStatus;
import com.sqx.app.base.user.enums.UserType;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.photo.db.service.IPhotoInviteFriendService;
import com.sqx.app.photo.db.service.IPhotoInviteRewardService;
import com.sqx.app.photo.domain.entity.PhotoInviteFriend;
import com.sqx.app.photo.domain.entity.PhotoInviteReward;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private IUserService iUserService;
    @Mock
    private VerifyCodeService verifyCodeService;
    @Mock
    private IUserWalletService userWalletService;
    @Mock
    private IPhotoInviteRewardService photoInviteRewardService;
    @Mock
    private IPhotoInviteFriendService photoInviteFriendService;
    @Mock
    private IReferralUserCommissionService referralUserCommissionService;

    @InjectMocks
    private UserServiceImpl userService;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setUserId(1L);
        user.setUserName("测试用户");
        user.setPhone("13800000000");
        user.setInvitationCode("ABC123");
        user.setStatus(UserStatus.ENABLE.getCode());
        user.setUserType(UserType.USER.getCode());
        user.setSex(1);
        user.setSysPhone(1);
        user.setIsVip(1);
        user.setVipExpireTime(LocalDateTime.now().plusDays(10));
    }

    @Test
    void info_shouldThrowWhenUserNotFound() {
        when(iUserService.getById(1L)).thenReturn(null);
        BizException ex = assertThrows(BizException.class, () -> userService.info(1L));
        assertEquals(AppError.USER_NOT_FOUND.getCode(), ex.getErrorCode().getCode());
    }

    @Test
    void info_shouldReturnEnrichedUserVo() {
        when(iUserService.getById(1L)).thenReturn(user);
        UserWallet wallet = new UserWallet();
        wallet.setId(10L);
        wallet.setAmount(new BigDecimal("12.50"));
        when(userWalletService.getOne(any(LambdaQueryWrapper.class))).thenReturn(wallet);
        PhotoInviteReward reward = new PhotoInviteReward();
        reward.setRewardTimes(2);
        reward.setInviteCount(1);
        reward.setTotalRewardTimes(3);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(reward);
        ReferralUserCommission commission = new ReferralUserCommission();
        commission.setCommission(new BigDecimal("5.00"));
        when(referralUserCommissionService.getByUserId(1L)).thenReturn(commission);
        PhotoInviteFriend friend = new PhotoInviteFriend();
        friend.setInviteeUserId(2L);
        friend.setCreateTime(LocalDateTime.now());
        when(photoInviteFriendService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(friend));

        UserVo vo = userService.info(1L).getData();

        assertNotNull(vo);
        assertEquals("测试用户", vo.getUserName());
        assertEquals(new BigDecimal("12.50"), vo.getWalletBalance());
        assertEquals(2, vo.getRewardTimes());
        assertEquals(new BigDecimal("5.00"), vo.getCommissionBalance());
        assertEquals(1, vo.getInviteFriends().size());
        assertEquals("正常", vo.getStatusText());
        assertTrue(vo.getVipActive());
    }

    @Test
    void info_shouldRefreshExpiredVipStatus() {
        user.setVipExpireTime(LocalDateTime.now().minusDays(1));
        when(iUserService.getById(1L)).thenReturn(user);
        when(userWalletService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(referralUserCommissionService.getByUserId(1L)).thenReturn(null);
        when(photoInviteFriendService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        UserVo vo = userService.info(1L).getData();

        verify(iUserService).updateById(user);
        assertFalse(vo.getVipActive());
        assertEquals("会员已过期", vo.getVipStatusText());
    }

    @Test
    void infoByInvitationCode_shouldValidateAndLoadUser() {
        when(iUserService.getOne(any(LambdaQueryWrapper.class))).thenReturn(user);
        when(iUserService.getById(1L)).thenReturn(user);
        when(userWalletService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(referralUserCommissionService.getByUserId(1L)).thenReturn(null);
        when(photoInviteFriendService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        UserVo vo = userService.infoByInvitationCode("abc123").getData();
        assertNotNull(vo);
        assertEquals("测试用户", vo.getUserName());
    }

    @Test
    void infoByInvitationCode_shouldRejectBlankCode() {
        assertThrows(BizException.class, () -> userService.infoByInvitationCode("  "));
    }

    @Test
    void forgetPassword_shouldUpdatePasswordWhenVerifySuccess() {
        ForgetPasswordBO bo = new ForgetPasswordBO();
        bo.setUserId(1L);
        bo.setCode("123456");
        bo.setPassword("newPass");
        when(iUserService.getById(1L)).thenReturn(user);
        when(verifyCodeService.verify("13800000000", "123456")).thenReturn(true);

        userService.forgetPassword(bo);

        verify(iUserService).update(any(UserEntity.class), any(LambdaUpdateWrapper.class));
    }

    @Test
    void forgetPassword_shouldRejectInvalidVerifyCode() {
        ForgetPasswordBO bo = new ForgetPasswordBO();
        bo.setUserId(1L);
        bo.setCode("000000");
        bo.setPassword("newPass");
        when(iUserService.getById(1L)).thenReturn(user);
        when(verifyCodeService.verify("13800000000", "000000")).thenReturn(false);

        assertThrows(BizException.class, () -> userService.forgetPassword(bo));
    }

    @Test
    void list_shouldReturnEmptyPageWhenNoRecords() {
        ListUserBO bo = new ListUserBO();
        bo.setPage(1L);
        bo.setLimit(10L);
        Page<UserEntity> page = new Page<>(1, 10, 0);
        page.setRecords(Collections.emptyList());
        when(iUserService.page(any(Page.class), any())).thenReturn(page);

        assertEquals(0, userService.list(bo).getRecords().size());
    }

    @Test
    void list_shouldMapRecordsWithWalletAndReward() {
        ListUserBO bo = new ListUserBO();
        bo.setPage(1L);
        bo.setLimit(10L);
        Page<UserEntity> page = new Page<>(1, 10, 1);
        page.setRecords(Collections.singletonList(user));
        when(iUserService.page(any(Page.class), any())).thenReturn(page);
        when(userWalletService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(photoInviteRewardService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        assertEquals(1, userService.list(bo).getRecords().size());
    }

    @Test
    void update_shouldApplyAllFields() {
        UpdateUserBO bo = new UpdateUserBO();
        bo.setUserId(1L);
        bo.setUserName(" 新昵称 ");
        bo.setPhone("13900000000");
        bo.setAvatar(" avatar ");
        bo.setSex(2);
        bo.setAge(20);
        bo.setOpenId("ma-open");
        bo.setWxOpenId("mp-open");
        bo.setPassword("123456");
        bo.setAppleId("apple");
        bo.setSysPhone(2);
        bo.setStatus(UserStatus.DISABLE.getCode());
        bo.setPlatform(" ios ");
        bo.setClientId(" cid ");
        bo.setUserType(2);
        bo.setIsVip(0);
        bo.setVipExpireTime(LocalDateTime.now().plusDays(1));
        bo.setInvitationCode(" NEWCODE ");
        bo.setSuperiorInvitationCode(" SUP ");
        when(iUserService.getById(1L)).thenReturn(user);

        userService.update(bo);

        verify(iUserService).updateById(user);
        assertEquals("新昵称", user.getUserName());
        assertEquals("13900000000", user.getPhone());
        assertEquals("ma-open", user.getMaOpenId());
        assertEquals("mp-open", user.getMpOpenId());
    }

    @Test
    void delete_shouldRemoveUser() {
        DeleteUserBO bo = new DeleteUserBO();
        bo.setUserId(1L);
        userService.delete(bo);
        verify(iUserService).removeById(1L);
    }

    @Test
    void adjustVip_shouldGiftDaysFromCurrentExpire() {
        AdjustUserVipBo bo = new AdjustUserVipBo();
        bo.setUserId(1L);
        bo.setAdjustType("gift");
        bo.setDays(7);
        when(iUserService.getById(1L)).thenReturn(user);

        userService.adjustVip(bo);

        verify(iUserService).updateById(user);
        assertEquals(1, user.getIsVip());
        assertEquals(2, user.getUserType());
    }

    @Test
    void adjustVip_shouldReduceDaysAndExpireMembership() {
        AdjustUserVipBo bo = new AdjustUserVipBo();
        bo.setUserId(1L);
        bo.setAdjustType("reduce");
        bo.setDays(365);
        when(iUserService.getById(1L)).thenReturn(user);

        userService.adjustVip(bo);

        assertEquals(0, user.getIsVip());
        assertEquals(1, user.getUserType());
    }

    @Test
    void adjustVip_shouldRejectInvalidAdjustType() {
        AdjustUserVipBo bo = new AdjustUserVipBo();
        bo.setUserId(1L);
        bo.setAdjustType("invalid");
        bo.setDays(1);
        when(iUserService.getById(1L)).thenReturn(user);

        assertThrows(BizException.class, () -> userService.adjustVip(bo));
    }

    @Test
    void adjustVip_shouldRejectReduceWhenNoVipDuration() {
        user.setIsVip(0);
        user.setVipExpireTime(null);
        AdjustUserVipBo bo = new AdjustUserVipBo();
        bo.setUserId(1L);
        bo.setAdjustType("reduce");
        bo.setDays(1);
        when(iUserService.getById(1L)).thenReturn(user);

        assertThrows(BizException.class, () -> userService.adjustVip(bo));
    }

    @Test
    void adjustReward_shouldCreateRewardWhenMissing() {
        AdjustUserRewardBo bo = new AdjustUserRewardBo();
        bo.setUserId(1L);
        bo.setRewardTimes(5);
        when(iUserService.getById(1L)).thenReturn(user);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        userService.adjustReward(bo);

        ArgumentCaptor<PhotoInviteReward> captor = ArgumentCaptor.forClass(PhotoInviteReward.class);
        verify(photoInviteRewardService).save(captor.capture());
        assertEquals(5, captor.getValue().getRewardTimes());
        verify(photoInviteRewardService, never()).updateById(any(PhotoInviteReward.class));
    }

    @Test
    void adjustReward_shouldUpdateExistingReward() {
        AdjustUserRewardBo bo = new AdjustUserRewardBo();
        bo.setUserId(1L);
        bo.setRewardTimes(8);
        PhotoInviteReward reward = new PhotoInviteReward();
        reward.setUserId(1L);
        reward.setRewardTimes(2);
        reward.setTotalRewardTimes(2);
        when(iUserService.getById(1L)).thenReturn(user);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(reward);

        userService.adjustReward(bo);

        verify(photoInviteRewardService).updateById(reward);
        assertEquals(8, reward.getRewardTimes());
        assertEquals(8, reward.getTotalRewardTimes());
    }
}
