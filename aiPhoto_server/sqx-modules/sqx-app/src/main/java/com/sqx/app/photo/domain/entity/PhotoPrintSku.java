package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("photo_print_sku")
@Schema(description = "冲印规格SKU")
public class PhotoPrintSku implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String skuCode;
    private String skuName;
    private Long printSizeId;
    private Long paperTypeId;
    private String printSize;
    private String paperType;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private String description;
    private Integer status;
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
