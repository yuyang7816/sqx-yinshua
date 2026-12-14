package com.sqx.app.wallet.transaction.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionInfoBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionPageBo;
import com.sqx.app.wallet.transaction.domain.vo.UserWalletTransactionVo;
import com.sqx.app.wallet.transaction.service.UserWalletTransactionService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.shiro.utils.UserContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 用户钱包交易记录表 前端控制器
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:12:03
 */
@Tag(name = "用户端-用户钱包交易记录表", description = "用户端-用户钱包交易记录表")
@RestController
@RequestMapping("/app/userWalletTransaction")
public class AppUserWalletTransactionController {

    @Resource
    private UserWalletTransactionService userWalletTransactionService;

    /**
     * 列表
     */
    @Operation(summary = "列表")
    @Login
    @ApiResponse(content = @Content(schema = @Schema(implementation = UserWalletTransactionVo.class)))
    @PostMapping("page")
    public Result<IPage<UserWalletTransactionVo>> page(@RequestBody @Validated UserWalletTransactionPageBo userWalletTransactionPageBo) {
        userWalletTransactionPageBo.setUserId(UserContextHolder.getAppUserId());
        IPage<UserWalletTransactionVo> voIPage = userWalletTransactionService.pageInfo(userWalletTransactionPageBo);
        return Result.success(voIPage);
    }

    /**
     * 信息
     */
    @Operation(summary = "信息")
    @Login
    @ApiResponse(content = @Content(schema = @Schema(implementation = UserWalletTransactionVo.class)))
    @PostMapping("info")
    public Result<UserWalletTransactionVo> info(@RequestBody @Validated UserWalletTransactionInfoBo userWalletTransactionInfoBo) {
        UserWalletTransactionVo vo = userWalletTransactionService.info(userWalletTransactionInfoBo);
        if (vo != null && !Objects.equals(vo.getUserId(), UserContextHolder.getAppUserId())) {
            return Result.success(null);
        }
        return Result.success(vo);
    }
}
