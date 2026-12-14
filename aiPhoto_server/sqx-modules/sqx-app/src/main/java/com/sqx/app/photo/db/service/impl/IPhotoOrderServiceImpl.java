package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoOrderMapper;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import org.springframework.stereotype.Service;

@Service
public class IPhotoOrderServiceImpl extends ServiceImpl<PhotoOrderMapper, PhotoOrder> implements IPhotoOrderService {
}
