package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoCsMessageMapper;
import com.sqx.app.photo.db.service.IPhotoCsMessageService;
import com.sqx.app.photo.domain.entity.PhotoCsMessage;
import org.springframework.stereotype.Service;

@Service
public class PhotoCsMessageServiceImpl extends ServiceImpl<PhotoCsMessageMapper, PhotoCsMessage> implements IPhotoCsMessageService {
}
