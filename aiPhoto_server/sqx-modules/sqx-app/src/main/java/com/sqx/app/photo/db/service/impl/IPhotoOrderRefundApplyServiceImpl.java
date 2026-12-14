package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoOrderRefundApplyMapper;
import com.sqx.app.photo.db.service.IPhotoOrderRefundApplyService;
import com.sqx.app.photo.domain.entity.PhotoOrderRefundApply;
import org.springframework.stereotype.Service;

@Service
public class IPhotoOrderRefundApplyServiceImpl extends ServiceImpl<PhotoOrderRefundApplyMapper, PhotoOrderRefundApply>
        implements IPhotoOrderRefundApplyService {
}
