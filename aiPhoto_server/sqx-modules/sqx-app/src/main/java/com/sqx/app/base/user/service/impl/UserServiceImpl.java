package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.sqx.app.base.user.service.UserService;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.base.utils.InviteCodeUtil;
import com.sqx.app.photo.db.service.IPhotoInviteFriendService;
import com.sqx.app.photo.db.service.IPhotoInviteRewardService;
import com.sqx.app.photo.domain.entity.PhotoInviteFriend;
import com.sqx.app.photo.domain.entity.PhotoInviteReward;
import com.sqx.app.photo.domain.vo.PhotoInviteFriendVo;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chengming
 * @since 2025/4/24
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private IUserService iUserService;
    @Resource
    private VerifyCodeService verifyCodeService;
    @Resource
    private IUserWalletService userWalletService;
    @Resource
    private IPhotoInviteRewardService photoInviteRewardService;
    @Resource
    private IPhotoInviteFriendService photoInviteFriendService;
    @Resource
    private IReferralUserCommissionService referralUserCommissionService;

    @Override
    public Result<UserVo> info(Long userId) {
        UserEntity userEntity = iUserService.getById(userId);
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        refreshVipStatus(userEntity);
        UserVo vo = new UserVo();
        BeanUtils.copyProperties(userEntity, vo);
        enrichUserVo(vo);
        enrichWalletVo(vo);
        enrichRewardVo(vo);
        enrichCommissionVo(vo);
        enrichInviteFriendsVo(vo);
        return Result.success(vo);
    }

    @Override
    public Result<UserVo> infoByInvitationCode(String invitationCode) {
        String inviteCode = InviteCodeUtil.normalize(invitationCode);
        if (StringUtils.isBlank(inviteCode)) {
            throw new BizException("邀请码不能为空");
        }
        UserEntity userEntity = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getInvitationCode, inviteCode)
                .last("limit 1"));
        if (userEntity == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        return info(userEntity.getUserId());
    }

    @Override
    public Result<Void> forgetPassword(ForgetPasswordBO forgetPasswordBO) {
        UserEntity userEntity = iUserService.getById(forgetPasswordBO.getUserId());
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        if (!verifyCodeService.verify(userEntity.getPhone(), forgetPasswordBO.getCode())) {
            throw new BizException(AppError.VERIFY_CODE_ERROR);
        }

        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, forgetPasswordBO.getUserId())
                .set(UserEntity::getPassword, DigestUtils.md5Hex(forgetPasswordBO.getPassword()))
        );

        return Result.success();
    }

    @Override
    public IPage<UserVo> list(ListUserBO listUserBO) {
        Page<UserEntity> initPage = PageUtil.initPage(listUserBO.getPage(), listUserBO.getLimit());

        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(StringUtils.isNotBlank(listUserBO.getPhone()), UserEntity::getPhone, listUserBO.getPhone())
                .eq(StringUtils.isNotBlank(listUserBO.getUsername()), UserEntity::getUserName, listUserBO.getUsername())
                .eq(StringUtils.isNotBlank(listUserBO.getInvitationCode()), UserEntity::getInvitationCode, InviteCodeUtil.normalize(listUserBO.getInvitationCode()))
                .eq(StringUtils.isNotBlank(listUserBO.getSuperiorInvitationCode()), UserEntity::getSuperiorInvitationCode, InviteCodeUtil.normalize(listUserBO.getSuperiorInvitationCode()))
                .eq(Objects.nonNull(listUserBO.getStatus()), UserEntity::getStatus, listUserBO.getStatus())
                .eq(Objects.nonNull(listUserBO.getUserType()), UserEntity::getUserType, listUserBO.getUserType())
                .orderByDesc(UserEntity::getCreateTime);

        Page<UserEntity> entityPage = iUserService.page(initPage, queryWrapper);
        List<UserEntity> entities = entityPage.getRecords();
        if (entities == null || entities.isEmpty()) {
            return buildUserVoPage(entityPage, Collections.emptyList());
        }

        List<Long> userIds = entities.stream()
                .map(UserEntity::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        Map<Long, UserWallet> walletMap = loadWalletMap(userIds);
        Map<Long, PhotoInviteReward> rewardMap = loadRewardMap(userIds);
        List<UserVo> voList = entities.stream()
                .map(entity -> toUserVo(entity, walletMap.get(entity.getUserId()), rewardMap.get(entity.getUserId())))
                .collect(Collectors.toList());
        return buildUserVoPage(entityPage, voList);
    }

    @Override
    public void update(UpdateUserBO updateUserBO) {
        UserEntity userEntity = iUserService.getById(updateUserBO.getUserId());
        if (userEntity == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        if (updateUserBO.getUserName() != null) {
            userEntity.setUserName(StringUtils.trimToEmpty(updateUserBO.getUserName()));
        }
        if (updateUserBO.getPhone() != null) {
            userEntity.setPhone(StringUtils.trimToEmpty(updateUserBO.getPhone()));
        }
        if (updateUserBO.getAvatar() != null) {
            userEntity.setAvatar(StringUtils.trimToNull(updateUserBO.getAvatar()));
        }
        if (updateUserBO.getSex() != null) {
            userEntity.setSex(updateUserBO.getSex());
        }
        if (updateUserBO.getAge() != null) {
            userEntity.setAge(updateUserBO.getAge());
        }
        String maOpenId = StringUtils.defaultIfBlank(updateUserBO.getMaOpenId(), updateUserBO.getOpenId());
        if (maOpenId != null) {
            userEntity.setMaOpenId(StringUtils.trimToNull(maOpenId));
        }
        String mpOpenId = StringUtils.defaultIfBlank(updateUserBO.getMpOpenId(), updateUserBO.getWxOpenId());
        if (mpOpenId != null) {
            userEntity.setMpOpenId(StringUtils.trimToNull(mpOpenId));
        }
        if (StringUtils.isNotBlank(updateUserBO.getPassword())) {
            userEntity.setPassword(DigestUtils.md5Hex(updateUserBO.getPassword()));
        }
        if (updateUserBO.getAppleId() != null) {
            userEntity.setAppleId(StringUtils.trimToNull(updateUserBO.getAppleId()));
        }
        if (updateUserBO.getSysPhone() != null) {
            userEntity.setSysPhone(updateUserBO.getSysPhone());
        }
        if (updateUserBO.getStatus() != null) {
            userEntity.setStatus(updateUserBO.getStatus());
        }
        if (updateUserBO.getPlatform() != null) {
            userEntity.setPlatform(StringUtils.trimToNull(updateUserBO.getPlatform()));
        }
        String cid = StringUtils.defaultIfBlank(updateUserBO.getCid(), updateUserBO.getClientId());
        if (cid != null) {
            userEntity.setCid(StringUtils.trimToNull(cid));
        }
        if (updateUserBO.getUserType() != null) {
            userEntity.setUserType(updateUserBO.getUserType());
        }
        if (updateUserBO.getIsVip() != null) {
            userEntity.setIsVip(updateUserBO.getIsVip());
        }
        if (updateUserBO.getVipExpireTime() != null) {
            userEntity.setVipExpireTime(updateUserBO.getVipExpireTime());
        }
        if (updateUserBO.getInvitationCode() != null) {
            userEntity.setInvitationCode(StringUtils.trimToNull(updateUserBO.getInvitationCode()));
        }
        if (updateUserBO.getSuperiorInvitationCode() != null) {
            userEntity.setSuperiorInvitationCode(StringUtils.trimToNull(updateUserBO.getSuperiorInvitationCode()));
        }
        iUserService.updateById(userEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(DeleteUserBO deleteUserBO) {
        iUserService.removeById(deleteUserBO.getUserId());

        // 其他需要删除的信息
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adjustVip(AdjustUserVipBo adjustUserVipBo) {
        UserEntity user = iUserService.getById(adjustUserVipBo.getUserId());
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        int deltaDays = adjustUserVipBo.getDays();
        if ("reduce".equalsIgnoreCase(adjustUserVipBo.getAdjustType())) {
            deltaDays = -deltaDays;
        } else if (!"gift".equalsIgnoreCase(adjustUserVipBo.getAdjustType())) {
            throw new BizException("调整类型不正确");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentExpire = user.getVipExpireTime();
        LocalDateTime newExpire;
        if (deltaDays >= 0) {
            LocalDateTime base = currentExpire != null && currentExpire.isAfter(now) ? currentExpire : now;
            newExpire = base.plusDays(deltaDays);
        } else {
            if (currentExpire == null) {
                if (!Objects.equals(user.getIsVip(), 1)) {
                    throw new BizException("用户暂无会员时长可减少");
                }
                // 历史数据可能仅有 is_vip 标识、无到期时间，按当前时刻作为扣减基准
                currentExpire = now;
            }
            newExpire = currentExpire.plusDays(deltaDays);
        }
        user.setVipExpireTime(newExpire);
        if (newExpire.isAfter(now)) {
            user.setIsVip(1);
            user.setUserType(2);
        } else {
            user.setIsVip(0);
            user.setUserType(1);
        }
        iUserService.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustReward(AdjustUserRewardBo adjustUserRewardBo) {
        UserEntity user = iUserService.getById(adjustUserRewardBo.getUserId());
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        PhotoInviteReward reward = photoInviteRewardService.getOne(new LambdaQueryWrapper<PhotoInviteReward>()
                .eq(PhotoInviteReward::getUserId, adjustUserRewardBo.getUserId())
                .last("limit 1"));
        if (reward == null) {
            reward = new PhotoInviteReward();
            reward.setUserId(adjustUserRewardBo.getUserId());
            reward.setInviteCount(0);
            reward.setTotalRewardTimes(adjustUserRewardBo.getRewardTimes());
            reward.setRewardTimes(adjustUserRewardBo.getRewardTimes());
            photoInviteRewardService.save(reward);
            return;
        }
        reward.setRewardTimes(adjustUserRewardBo.getRewardTimes());
        if (reward.getTotalRewardTimes() == null || reward.getTotalRewardTimes() < adjustUserRewardBo.getRewardTimes()) {
            reward.setTotalRewardTimes(adjustUserRewardBo.getRewardTimes());
        }
        photoInviteRewardService.updateById(reward);
    }

    private IPage<UserVo> buildUserVoPage(Page<UserEntity> entityPage, List<UserVo> voList) {
        Page<UserVo> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setPages(entityPage.getPages());
        result.setRecords(voList);
        return result;
    }

    private UserVo toUserVo(UserEntity entity, UserWallet wallet, PhotoInviteReward reward) {
        UserVo vo = new UserVo();
        BeanUtils.copyProperties(entity, vo);
        enrichUserVo(vo);
        applyWalletVo(vo, wallet);
        applyRewardVo(vo, reward);
        return vo;
    }

    private Map<Long, UserWallet> loadWalletMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userWalletService.list(new LambdaQueryWrapper<UserWallet>()
                        .in(UserWallet::getUserId, userIds))
                .stream()
                .filter(item -> item.getUserId() != null)
                .collect(Collectors.toMap(UserWallet::getUserId, Function.identity(), (left, right) -> left));
    }

    private Map<Long, PhotoInviteReward> loadRewardMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return photoInviteRewardService.list(new LambdaQueryWrapper<PhotoInviteReward>()
                        .in(PhotoInviteReward::getUserId, userIds))
                .stream()
                .filter(item -> item.getUserId() != null)
                .collect(Collectors.toMap(PhotoInviteReward::getUserId, Function.identity(), (left, right) -> left));
    }

    private void applyWalletVo(UserVo vo, UserWallet wallet) {
        if (wallet != null) {
            vo.setWalletId(wallet.getId());
            vo.setWalletBalance(wallet.getAmount() != null ? wallet.getAmount() : BigDecimal.ZERO);
            return;
        }
        vo.setWalletBalance(BigDecimal.ZERO);
    }

    private void applyRewardVo(UserVo vo, PhotoInviteReward reward) {
        if (reward == null) {
            vo.setRewardTimes(0);
            vo.setInviteCount(0);
            vo.setTotalRewardTimes(0);
            return;
        }
        vo.setRewardTimes(reward.getRewardTimes() != null ? reward.getRewardTimes() : 0);
        vo.setInviteCount(reward.getInviteCount() != null ? reward.getInviteCount() : 0);
        vo.setTotalRewardTimes(reward.getTotalRewardTimes() != null ? reward.getTotalRewardTimes() : 0);
    }

    private void refreshVipStatus(UserEntity user) {
        if (user == null || user.getVipExpireTime() == null) {
            return;
        }
        if (user.getVipExpireTime().isAfter(LocalDateTime.now())) {
            return;
        }
        if (Objects.equals(user.getIsVip(), 1) || Objects.equals(user.getUserType(), 2)) {
            user.setIsVip(0);
            user.setUserType(1);
            iUserService.updateById(user);
        }
    }

    private void enrichUserVo(UserVo vo) {
        vo.setPassword(null);
        vo.setStatusText(mapUserStatusText(vo.getStatus()));
        vo.setUserTypeText(mapUserTypeText(vo.getUserType()));
        vo.setSexText(mapSexText(vo.getSex()));
        vo.setSysPhoneText(mapSysPhoneText(vo.getSysPhone()));
        vo.setVipActive(isVipActive(vo));
        vo.setVipStatusText(buildVipStatusText(vo));
    }

    private void enrichWalletVo(UserVo vo) {
        if (vo.getUserId() == null) {
            return;
        }
        UserWallet wallet = userWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, vo.getUserId())
                .last("limit 1"));
        applyWalletVo(vo, wallet);
    }

    private void enrichRewardVo(UserVo vo) {
        if (vo.getUserId() == null) {
            return;
        }
        PhotoInviteReward reward = photoInviteRewardService.getOne(new LambdaQueryWrapper<PhotoInviteReward>()
                .eq(PhotoInviteReward::getUserId, vo.getUserId())
                .last("limit 1"));
        applyRewardVo(vo, reward);
    }

    private void enrichCommissionVo(UserVo vo) {
        if (vo.getUserId() == null) {
            vo.setCommissionBalance(BigDecimal.ZERO);
            return;
        }
        ReferralUserCommission commission = referralUserCommissionService.getByUserId(vo.getUserId());
        vo.setCommissionBalance(commission != null && commission.getCommission() != null ? commission.getCommission() : BigDecimal.ZERO);
    }

    private void enrichInviteFriendsVo(UserVo vo) {
        if (vo.getUserId() == null) {
            vo.setInviteFriends(Collections.emptyList());
            return;
        }
        List<PhotoInviteFriend> friends = photoInviteFriendService.list(new LambdaQueryWrapper<PhotoInviteFriend>()
                .eq(PhotoInviteFriend::getInviterUserId, vo.getUserId())
                .orderByDesc(PhotoInviteFriend::getCreateTime));
        if (friends == null || friends.isEmpty()) {
            vo.setInviteFriends(Collections.emptyList());
            return;
        }
        List<PhotoInviteFriendVo> friendVos = new ArrayList<>();
        for (PhotoInviteFriend friend : friends) {
            PhotoInviteFriendVo friendVo = new PhotoInviteFriendVo();
            BeanUtils.copyProperties(friend, friendVo);
            friendVo.setInvitedAt(friend.getCreateTime());
            friendVos.add(friendVo);
        }
        vo.setInviteFriends(friendVos);
    }

    private boolean isVipActive(UserEntity user) {
        if (user == null || !Objects.equals(user.getIsVip(), 1)) {
            return false;
        }
        return user.getVipExpireTime() == null || user.getVipExpireTime().isAfter(LocalDateTime.now());
    }

    private String buildVipStatusText(UserEntity user) {
        if (!isVipActive(user)) {
            if (user != null && user.getVipExpireTime() != null && user.getVipExpireTime().isBefore(LocalDateTime.now())) {
                return "会员已过期";
            }
            return "非会员";
        }
        if (user.getVipExpireTime() == null) {
            return "会员有效";
        }
        return "会员有效，到期时间 " + user.getVipExpireTime();
    }

    private String mapUserStatusText(Integer status) {
        if (Objects.equals(status, UserStatus.ENABLE.getCode())) {
            return UserStatus.ENABLE.getDesc();
        }
        if (Objects.equals(status, UserStatus.DISABLE.getCode())) {
            return UserStatus.DISABLE.getDesc();
        }
        return status == null ? "-" : String.valueOf(status);
    }

    private String mapUserTypeText(Integer userType) {
        if (Objects.equals(userType, 2)) {
            return "VIP用户";
        }
        if (Objects.equals(userType, UserType.USER.getCode())) {
            return UserType.USER.getDesc();
        }
        return userType == null ? "-" : String.valueOf(userType);
    }

    private String mapSexText(Integer sex) {
        if (Objects.equals(sex, 1)) {
            return "男";
        }
        if (Objects.equals(sex, 2)) {
            return "女";
        }
        return "-";
    }

    private String mapSysPhoneText(Integer sysPhone) {
        if (Objects.equals(sysPhone, 1)) {
            return "安卓";
        }
        if (Objects.equals(sysPhone, 2)) {
            return "iOS";
        }
        return "-";
    }
}
