package com.sqx.app.base.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.user.domain.bo.AdjustUserRewardBo;
import com.sqx.app.base.user.domain.bo.AdjustUserVipBo;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.service.UserService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

/**
 * @author chengming
 * @since 2025/4/24
 */
@Tag(name = "管理端-用户", description = "管理端-用户")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/user")
public class AdminUserController {

    @Resource
    private UserService userService;

    @Operation(summary = "用户列表")
    @PostMapping("list")
    public Result<IPage<UserVo>> list(@RequestBody @Validated ListUserBO listUserBO) {
        IPage<UserVo> userVoPage = userService.list(listUserBO);
        return Result.success(userVoPage);
    }

    @Operation(summary = "用户信息")
    @GetMapping("info")
    public Result<UserVo> info(@NotNull(message = "用户id不能为空") Long userId) {
        return userService.info(userId);
    }

    @Operation(summary = "根据邀请码查询用户")
    @GetMapping("infoByInviteCode")
    public Result<UserVo> infoByInviteCode(@NotNull(message = "邀请码不能为空") String inviteCode) {
        return userService.infoByInvitationCode(inviteCode);
    }

    @Operation(summary = "修改用户信息")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated UpdateUserBO updateUserBO) {
        userService.update(updateUserBO);
        return Result.success();
    }

    @Operation(summary = "删除用户信息")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated DeleteUserBO deleteUserBO) {
        userService.delete(deleteUserBO);
        return Result.success();
    }

    @Operation(summary = "调整用户会员时长")
    @PostMapping("adjustVip")
    public Result<Void> adjustVip(@RequestBody @Validated AdjustUserVipBo adjustUserVipBo) {
        userService.adjustVip(adjustUserVipBo);
        return Result.success();
    }

    @Operation(summary = "调整用户免费保存次数")
    @PostMapping("adjustReward")
    public Result<Void> adjustReward(@RequestBody @Validated AdjustUserRewardBo adjustUserRewardBo) {
        userService.adjustReward(adjustUserRewardBo);
        return Result.success();
    }
}
