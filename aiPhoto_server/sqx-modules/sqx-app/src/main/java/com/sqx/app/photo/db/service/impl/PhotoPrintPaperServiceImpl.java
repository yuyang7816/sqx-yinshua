package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoPrintPaperMapper;
import com.sqx.app.photo.db.service.IPhotoPrintPaperService;
import com.sqx.app.photo.domain.entity.PhotoPrintPaper;
import org.springframework.stereotype.Service;

@Service
public class PhotoPrintPaperServiceImpl extends ServiceImpl<PhotoPrintPaperMapper, PhotoPrintPaper> implements IPhotoPrintPaperService {
}
