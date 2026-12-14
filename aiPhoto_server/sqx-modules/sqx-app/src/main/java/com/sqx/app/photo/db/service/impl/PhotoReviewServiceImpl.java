package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoReviewMapper;
import com.sqx.app.photo.db.service.IPhotoReviewService;
import com.sqx.app.photo.domain.entity.PhotoReview;
import org.springframework.stereotype.Service;

@Service
public class PhotoReviewServiceImpl extends ServiceImpl<PhotoReviewMapper, PhotoReview> implements IPhotoReviewService {
}
