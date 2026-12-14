package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoPrintSkuMapper;
import com.sqx.app.photo.db.service.IPhotoPrintSkuService;
import com.sqx.app.photo.domain.entity.PhotoPrintSku;
import org.springframework.stereotype.Service;

@Service
public class PhotoPrintSkuServiceImpl extends ServiceImpl<PhotoPrintSkuMapper, PhotoPrintSku> implements IPhotoPrintSkuService {
}
