package com.sqx.app.photo.service;

import com.sqx.app.photo.domain.vo.PhotoLogisticsVo;

/**
 * 物流查询服务
 */
public interface PhotoLogisticsService {

    PhotoLogisticsVo queryLogistics(Long userId, Long orderId);
}
