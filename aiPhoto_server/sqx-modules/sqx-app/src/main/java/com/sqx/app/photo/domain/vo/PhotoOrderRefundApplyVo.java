package com.sqx.app.photo.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "退款申请视图")
public class PhotoOrderRefundApplyVo {

    private Long id;

    private Long userId;

    private String userName;

    private String userPhone;

    private Long orderId;

    private String orderNo;

    private String orderType;

    private String orderTypeText;

    private String orderTitle;

    private String orderStatus;

    private String orderStatusText;

    private BigDecimal payAmount;

    private String payChannel;

    private String payChannelText;

    private String reason;

    private String status;

    private String statusText;

    private String adminReply;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
