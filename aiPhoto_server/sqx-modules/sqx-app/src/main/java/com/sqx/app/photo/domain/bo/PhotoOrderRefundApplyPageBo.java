package com.sqx.app.photo.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "退款申请分页查询")
public class PhotoOrderRefundApplyPageBo extends PageParam {

    private String status;

    private String orderNo;

    private String userPhone;

    private String userNickname;
}
