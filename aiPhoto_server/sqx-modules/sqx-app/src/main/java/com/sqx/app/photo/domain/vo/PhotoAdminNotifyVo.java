package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端提醒数量
 */
@Data
@Schema(description = "管理端提醒数量")
public class PhotoAdminNotifyVo {

    @Schema(description = "客服未读消息数")
    private Integer csUnreadCount;

    @Schema(description = "待处理业务订单数（制作中）")
    private Integer pendingOrderCount;

    @Schema(description = "待处理反馈数")
    private Integer pendingFeedbackCount;

    @Schema(description = "待审核退款申请数")
    private Integer pendingRefundApplyCount;

    @Schema(description = "待审核提现数")
    private Integer pendingWithdrawCount;
}
