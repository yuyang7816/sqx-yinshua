package com.sqx.app.wallet.wallet.domain.vo;

import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:09:58
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserWalletVo extends UserWallet {

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;
}
