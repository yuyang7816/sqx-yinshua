package com.sqx.app.base.user.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.constants.BaseConstant;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.user.domain.bo.UserAddressIdBo;
import com.sqx.app.base.user.domain.bo.UserAddressPageBo;
import com.sqx.app.base.user.domain.bo.UserAddressSaveBo;
import com.sqx.app.base.user.domain.vo.UserAddressVo;
import com.sqx.app.base.user.service.UserAddressService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-收货地址", description = "用户端-收货地址")
@RestController
@RequestMapping(BaseConstant.BASE_APP_PREFIX + "/user/address")
public class AppUserAddressController {

    @Resource
    private UserAddressService userAddressService;

    @Operation(summary = "地址分页列表")
    @Login
    @PostMapping("list")
    public Result<IPage<UserAddressVo>> list(@RequestAttribute("userId") Long userId,
                                             @RequestBody @Validated UserAddressPageBo bo) {
        return Result.success(userAddressService.page(userId, bo));
    }

    @Operation(summary = "保存地址")
    @Login
    @PostMapping("save")
    public Result<UserAddressVo> save(@RequestAttribute("userId") Long userId,
                                      @RequestBody @Validated UserAddressSaveBo bo) {
        return Result.success(userAddressService.save(userId, bo));
    }

    @Operation(summary = "删除地址")
    @Login
    @PostMapping("delete")
    public Result<Void> delete(@RequestAttribute("userId") Long userId,
                               @RequestBody @Validated UserAddressIdBo bo) {
        userAddressService.delete(userId, bo);
        return Result.success();
    }

    @Operation(summary = "设为默认地址")
    @Login
    @PostMapping("setDefault")
    public Result<Void> setDefault(@RequestAttribute("userId") Long userId,
                                 @RequestBody @Validated UserAddressIdBo bo) {
        userAddressService.setDefault(userId, bo);
        return Result.success();
    }
}
