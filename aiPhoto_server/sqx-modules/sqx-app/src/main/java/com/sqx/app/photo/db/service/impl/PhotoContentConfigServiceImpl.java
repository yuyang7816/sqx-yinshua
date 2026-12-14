package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoContentConfigMapper;
import com.sqx.app.photo.db.service.IPhotoContentConfigService;
import com.sqx.app.photo.domain.entity.PhotoContentConfig;
import org.springframework.stereotype.Service;

@Service
public class PhotoContentConfigServiceImpl extends ServiceImpl<PhotoContentConfigMapper, PhotoContentConfig> implements IPhotoContentConfigService {
}
