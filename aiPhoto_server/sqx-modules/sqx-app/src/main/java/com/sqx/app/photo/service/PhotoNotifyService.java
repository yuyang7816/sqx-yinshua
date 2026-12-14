package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.PhotoNotifyPageBo;
import com.sqx.app.photo.domain.vo.PhotoNoticeItemVo;
import com.sqx.app.photo.domain.vo.PhotoNotifyConfigVo;
import com.sqx.app.photo.domain.vo.PhotoNotifySummaryVo;

/**
 * 用户消息提醒
 */
public interface PhotoNotifyService {

    PhotoNotifySummaryVo unreadSummary(Long userId);

    IPage<PhotoNoticeItemVo> pageNotices(Long userId, PhotoNotifyPageBo bo);

    PhotoNotifyConfigVo getConfig();

    void markMessageRead(Long userId, Long messageId);
}
