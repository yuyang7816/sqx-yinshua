package com.sqx.app.photo.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.photo.db.mapper.PhotoInviteFriendMapper;
import com.sqx.app.photo.db.service.IPhotoInviteFriendService;
import com.sqx.app.photo.domain.entity.PhotoInviteFriend;
import org.springframework.stereotype.Service;

@Service
public class PhotoInviteFriendServiceImpl extends ServiceImpl<PhotoInviteFriendMapper, PhotoInviteFriend> implements IPhotoInviteFriendService {
}
