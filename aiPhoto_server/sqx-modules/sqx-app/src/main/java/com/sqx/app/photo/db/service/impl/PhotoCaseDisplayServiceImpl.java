package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoCaseDisplayMapper;
import com.sqx.app.photo.db.service.IPhotoCaseDisplayService;
import com.sqx.app.photo.domain.entity.PhotoCaseDisplay;
import org.springframework.stereotype.Service;

@Service
public class PhotoCaseDisplayServiceImpl extends ServiceImpl<PhotoCaseDisplayMapper, PhotoCaseDisplay> implements IPhotoCaseDisplayService {
}
