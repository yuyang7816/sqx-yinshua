package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.PhotoCsMessagePageBo;
import com.sqx.app.photo.domain.bo.PhotoCsMessageSendBo;
import com.sqx.app.photo.domain.bo.PhotoCsSessionPageBo;
import com.sqx.app.photo.domain.vo.PhotoCsMessageVo;
import com.sqx.app.photo.domain.vo.PhotoCsSessionVo;

import java.util.List;

/**
 * 在线客服服务
 */
public interface PhotoCsService {

    PhotoCsSessionVo getOrCreateSession(Long userId);

    List<PhotoCsSessionVo> listUserSessions(Long userId);

    Integer getUserUnreadCount(Long userId);

    Integer getAdminUnreadCount();

    IPage<PhotoCsSessionVo> adminSessionPage(PhotoCsSessionPageBo bo);

    IPage<PhotoCsMessageVo> messagePage(Long viewerUserId, boolean adminView, PhotoCsMessagePageBo bo);

    PhotoCsMessageVo sendUserMessage(Long userId, PhotoCsMessageSendBo bo);

    PhotoCsMessageVo sendAdminMessage(PhotoCsMessageSendBo bo);

    void markRead(Long sessionId, Long userId, boolean adminView);
}
