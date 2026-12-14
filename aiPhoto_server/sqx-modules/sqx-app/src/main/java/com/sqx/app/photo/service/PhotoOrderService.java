package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.vo.PhotoOrderVo;

/**
 * 订单业务服务
 */
public interface PhotoOrderService {

    IPage<PhotoOrderVo> page(Long userId, PhotoOrderPageBo bo);

    IPage<PhotoOrderVo> vipPage(Long userId, PhotoOrderPageBo bo);

    PhotoOrderVo info(Long userId, Long orderId);

    PhotoOrderVo createRepairOrder(Long userId, Long recordId);

    PhotoOrderVo createPrintOrder(Long userId, CreatePrintOrderBo bo);

    PhotoOrderVo createBatchPrintOrder(Long userId, CreateBatchPrintOrderBo bo);

    PhotoOrderVo createVipOrder(Long userId, CreateVipOrderBo bo);

    PhotoOrderVo pay(Long userId, PhotoOrderPayBo bo);

    PhotoOrderVo confirmReceive(Long userId, Long orderId);

    PhotoOrderVo cancelOrder(Long userId, Long orderId);

    PhotoOrderVo updatePrintAddress(Long userId, PhotoOrderUpdateAddressBo bo);
}
