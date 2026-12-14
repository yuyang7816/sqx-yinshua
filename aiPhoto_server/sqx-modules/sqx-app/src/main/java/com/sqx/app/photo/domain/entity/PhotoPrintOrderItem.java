package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 冲印订单明细
 */
@Data
@TableName("photo_print_order_item")
@Schema(description = "冲印订单明细")
public class PhotoPrintOrderItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long repairRecordId;

    private Long printSkuId;

    private String printSize;

    private Integer printQuantity;

    private String addonIds;

    private String itemRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
