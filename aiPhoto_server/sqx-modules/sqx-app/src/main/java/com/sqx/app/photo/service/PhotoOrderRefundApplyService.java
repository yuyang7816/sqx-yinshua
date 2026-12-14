package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyAuditBo;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyBo;
import com.sqx.app.photo.domain.bo.PhotoOrderRefundApplyPageBo;
import com.sqx.app.photo.domain.vo.PhotoOrderRefundApplyVo;

/**
 * 订单退款申请
 */
public interface PhotoOrderRefundApplyService {

    void apply(Long userId, PhotoOrderRefundApplyBo bo);

    IPage<PhotoOrderRefundApplyVo> page(Long userId, PhotoOrderRefundApplyPageBo bo);

    void audit(PhotoOrderRefundApplyAuditBo bo);
}
