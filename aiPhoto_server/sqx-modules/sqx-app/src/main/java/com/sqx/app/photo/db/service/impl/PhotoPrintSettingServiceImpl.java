package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoPrintSettingMapper;
import com.sqx.app.photo.db.service.IPhotoPrintSettingService;
import com.sqx.app.photo.domain.entity.PhotoPrintSetting;
import org.springframework.stereotype.Service;

@Service
public class PhotoPrintSettingServiceImpl extends ServiceImpl<PhotoPrintSettingMapper, PhotoPrintSetting> implements IPhotoPrintSettingService {
}
