package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoRepairRecordMapper;
import com.sqx.app.photo.db.service.IPhotoRepairRecordService;
import com.sqx.app.photo.domain.entity.PhotoRepairRecord;
import org.springframework.stereotype.Service;

@Service
public class PhotoRepairRecordServiceImpl extends ServiceImpl<PhotoRepairRecordMapper, PhotoRepairRecord> implements IPhotoRepairRecordService {
}
