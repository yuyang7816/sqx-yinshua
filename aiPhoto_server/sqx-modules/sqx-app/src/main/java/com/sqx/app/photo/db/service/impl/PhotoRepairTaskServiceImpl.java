package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoRepairTaskMapper;
import com.sqx.app.photo.db.service.IPhotoRepairTaskService;
import com.sqx.app.photo.domain.entity.PhotoRepairTask;
import org.springframework.stereotype.Service;

@Service
public class PhotoRepairTaskServiceImpl extends ServiceImpl<PhotoRepairTaskMapper, PhotoRepairTask> implements IPhotoRepairTaskService {
}
