package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoServiceProductMapper;
import com.sqx.app.photo.db.service.IPhotoServiceProductService;
import com.sqx.app.photo.domain.entity.PhotoServiceProduct;
import org.springframework.stereotype.Service;

@Service
public class PhotoServiceProductServiceImpl extends ServiceImpl<PhotoServiceProductMapper, PhotoServiceProduct> implements IPhotoServiceProductService {
}
