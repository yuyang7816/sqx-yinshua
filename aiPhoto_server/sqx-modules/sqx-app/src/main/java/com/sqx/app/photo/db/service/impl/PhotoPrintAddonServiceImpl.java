package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoPrintAddonMapper;
import com.sqx.app.photo.db.service.IPhotoPrintAddonService;
import com.sqx.app.photo.domain.entity.PhotoPrintAddon;
import org.springframework.stereotype.Service;

@Service
public class PhotoPrintAddonServiceImpl extends ServiceImpl<PhotoPrintAddonMapper, PhotoPrintAddon> implements IPhotoPrintAddonService {
}
