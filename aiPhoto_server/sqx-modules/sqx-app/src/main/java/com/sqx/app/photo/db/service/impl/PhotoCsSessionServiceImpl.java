package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoCsSessionMapper;
import com.sqx.app.photo.db.service.IPhotoCsSessionService;
import com.sqx.app.photo.domain.entity.PhotoCsSession;
import org.springframework.stereotype.Service;

@Service
public class PhotoCsSessionServiceImpl extends ServiceImpl<PhotoCsSessionMapper, PhotoCsSession> implements IPhotoCsSessionService {
}
