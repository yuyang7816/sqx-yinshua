package com.sqx.app.photo.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("photo_print_addon")
@Schema(description = "冲印增值项")
public class PhotoPrintAddon implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String addonCode;
    private String addonName;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private String chargeType;
    private String description;
    private Integer defaultSelected;
    private Integer status;
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
