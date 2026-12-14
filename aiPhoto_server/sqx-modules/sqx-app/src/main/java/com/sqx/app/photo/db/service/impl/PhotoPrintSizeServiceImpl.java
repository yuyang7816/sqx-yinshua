package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoPrintSizeMapper;
import com.sqx.app.photo.db.service.IPhotoPrintSizeService;
import com.sqx.app.photo.domain.entity.PhotoPrintSize;
import org.springframework.stereotype.Service;

@Service
public class PhotoPrintSizeServiceImpl extends ServiceImpl<PhotoPrintSizeMapper, PhotoPrintSize> implements IPhotoPrintSizeService {
}
