package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoFeedbackMapper;
import com.sqx.app.photo.db.service.IPhotoFeedbackService;
import com.sqx.app.photo.domain.entity.PhotoFeedback;
import org.springframework.stereotype.Service;

@Service
public class PhotoFeedbackServiceImpl extends ServiceImpl<PhotoFeedbackMapper, PhotoFeedback> implements IPhotoFeedbackService {
}
