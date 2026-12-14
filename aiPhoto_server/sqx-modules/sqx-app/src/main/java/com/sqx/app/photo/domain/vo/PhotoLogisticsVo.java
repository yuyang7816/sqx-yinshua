package com.sqx.app.photo.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 物流查询结果
 */
@Data
@Schema(description = "物流查询结果")
public class PhotoLogisticsVo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单状态")
    private String orderStatus;

    @Schema(description = "状态文案")
    private String statusText;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "物流状态")
    private String logisticsStatus;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货电话")
    private String receiverPhone;

    @Schema(description = "完整收货地址")
    private String fullAddress;

    @Schema(description = "当前物流状态描述")
    private String currentStatus;

    @Schema(description = "是否已发货")
    private Boolean shipped;

    @Schema(description = "是否可查询第三方物流")
    private Boolean thirdPartyQuery;

    @Schema(description = "物流查询提示（第三方查询失败或未配置时展示）")
    private String queryTip;

    @Schema(description = "物流轨迹")
    private List<PhotoLogisticsTrackVo> tracks;
}
