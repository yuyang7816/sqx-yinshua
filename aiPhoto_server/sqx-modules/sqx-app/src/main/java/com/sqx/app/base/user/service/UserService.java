package com.sqx.app.base.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.user.domain.bo.AdjustUserRewardBo;
import com.sqx.app.base.user.domain.bo.AdjustUserVipBo;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.common.core.domain.Result;

/**
 * @author chengming
 * @since 2025/4/24
 */
public interface UserService {
    Result<UserVo> info(Long userId);

    Result<UserVo> infoByInvitationCode(String invitationCode);

    Result<Void> forgetPassword(ForgetPasswordBO forgetPasswordBO);

    IPage<UserVo> list(ListUserBO listUserBO);

    void update(UpdateUserBO updateUserBO);

    void delete(DeleteUserBO deleteUserBO);

    void adjustVip(AdjustUserVipBo adjustUserVipBo);

    void adjustReward(AdjustUserRewardBo adjustUserRewardBo);
}
