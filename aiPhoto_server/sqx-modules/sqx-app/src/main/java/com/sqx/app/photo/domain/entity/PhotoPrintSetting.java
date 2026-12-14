package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("photo_print_setting")
@Schema(description = "冲印全局配置")
public class PhotoPrintSetting implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private BigDecimal shippingFee;
    private BigDecimal freeShippingAmount;
    private Integer includeSave;
    private String promoText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
