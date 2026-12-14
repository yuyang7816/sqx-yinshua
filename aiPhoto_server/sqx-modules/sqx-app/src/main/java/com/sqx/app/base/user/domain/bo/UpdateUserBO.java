package com.sqx.app.base.user.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @author chengming
 * @since 2025/4/24
 */
@Data
public class UpdateUserBO {

    @Schema(description = "用户id")
    @NotNull(message = "用户id不能为空")
    private Long userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "微信小程序openid")
    private String openId;

    @Schema(description = "微信公众号openid")
    private String wxOpenId;

    @Schema(description = "微信小程序openid")
    private String maOpenId;

    @Schema(description = "微信公众号openid")
    private String mpOpenId;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "苹果id")
    private String appleId;

    @Schema(description = "手机类型 1安卓 2ios")
    private Integer sysPhone;

    @Schema(description = "状态 1正常 2禁用")
    private Integer status;

    @Schema(description = "来源 app 小程序 公众号")
    private String platform;

    @Schema(description = "app推送id")
    private String clientId;

    @Schema(description = "app推送id")
    private String cid;

    @Schema(description = "用户类型 1普通用户 2vip用户")
    private Integer userType;

    @Schema(description = "是否是会员(0不是 1是)")
    private Integer isVip;

    @Schema(description = "会员到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vipExpireTime;

    @Schema(description = "邀请码")
    private String invitationCode;

    @Schema(description = "上级邀请码")
    private String superiorInvitationCode;
}
