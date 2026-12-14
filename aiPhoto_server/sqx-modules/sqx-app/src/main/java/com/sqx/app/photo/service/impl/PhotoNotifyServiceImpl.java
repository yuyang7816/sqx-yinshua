package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.entity.Messages;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.domain.bo.PhotoNotifyPageBo;
import com.sqx.app.photo.domain.vo.PhotoCsSessionVo;
import com.sqx.app.photo.domain.vo.PhotoNoticeItemVo;
import com.sqx.app.photo.domain.vo.PhotoNotifyConfigVo;
import com.sqx.app.photo.domain.vo.PhotoNotifySummaryVo;
import com.sqx.app.photo.service.PhotoCsService;
import com.sqx.app.photo.service.PhotoNotifyService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class PhotoNotifyServiceImpl implements PhotoNotifyService {

    @Resource
    private IMessagesService messagesService;
    @Resource
    private PhotoCsService photoCsService;
    @Resource
    private AiphotoAppProperties aiphotoAppProperties;

    @Override
    public PhotoNotifySummaryVo unreadSummary(Long userId) {
        PhotoNotifySummaryVo vo = new PhotoNotifySummaryVo();
        if (userId == null) {
            vo.setMessageUnread(0);
            vo.setCsUnread(0);
            vo.setTotalUnread(0);
            return vo;
        }
        int messageUnread = (int) messagesService.count(new LambdaQueryWrapper<Messages>()
                .eq(Messages::getUserId, userId)
                .eq(Messages::getType, 2)
                .eq(Messages::getIsRead, 0));
        int csUnread = photoCsService.getUserUnreadCount(userId);
        vo.setMessageUnread(messageUnread);
        vo.setCsUnread(csUnread);
        vo.setTotalUnread(messageUnread + csUnread);
        return vo;
    }

    @Override
    public IPage<PhotoNoticeItemVo> pageNotices(Long userId, PhotoNotifyPageBo bo) {
        Page<PhotoNoticeItemVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        if (userId == null) {
            page.setRecords(Collections.emptyList());
            page.setTotal(0);
            return page;
        }
        List<PhotoNoticeItemVo> csItems = new ArrayList<>();
        for (PhotoCsSessionVo session : photoCsService.listUserSessions(userId)) {
            csItems.add(toCsItem(session));
        }
        csItems.sort(Comparator.comparing(PhotoNoticeItemVo::getTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        long messageTotal = messagesService.count(new LambdaQueryWrapper<Messages>()
                .eq(Messages::getUserId, userId)
                .eq(Messages::getType, 2));
        long total = csItems.size() + messageTotal;
        page.setTotal(total);
        if (total == 0) {
            page.setRecords(Collections.emptyList());
            return page;
        }
        long offset = (page.getCurrent() - 1) * page.getSize();
        if (offset >= total) {
            page.setRecords(Collections.emptyList());
            return page;
        }
        List<PhotoNoticeItemVo> records = new ArrayList<>();
        long remaining = page.getSize();
        if (offset < csItems.size()) {
            int csStart = (int) offset;
            int csEnd = (int) Math.min(csItems.size(), offset + remaining);
            records.addAll(csItems.subList(csStart, csEnd));
            remaining -= csEnd - csStart;
        }
        if (remaining > 0) {
            long messageOffset = Math.max(0, offset - csItems.size());
            List<Messages> messages = messagesService.list(new LambdaQueryWrapper<Messages>()
                    .eq(Messages::getUserId, userId)
                    .eq(Messages::getType, 2)
                    .orderByDesc(Messages::getCreateTime)
                    .last("limit " + remaining + " offset " + messageOffset));
            for (Messages message : messages) {
                records.add(toMessageItem(message));
            }
        }
        page.setRecords(records);
        return page;
    }

    @Override
    public PhotoNotifyConfigVo getConfig() {
        PhotoNotifyConfigVo vo = new PhotoNotifyConfigVo();
        String templateId = aiphotoAppProperties.getNotifySubscribeTemplateId();
        if (StringUtils.isBlank(templateId)) {
            vo.setSubscribeTemplateIds(Collections.emptyList());
            return vo;
        }
        vo.setSubscribeTemplateIds(Collections.singletonList(templateId));
        return vo;
    }

    @Override
    public void markMessageRead(Long userId, Long messageId) {
        if (userId == null || messageId == null) {
            throw new BizException("参数错误");
        }
        Messages message = messagesService.getById(messageId);
        if (message == null) {
            throw new BizException("消息不存在");
        }
        if (!Objects.equals(message.getUserId(), userId)) {
            throw new BizException("无权操作该消息");
        }
        if (Objects.equals(message.getIsRead(), 1)) {
            return;
        }
        Messages update = new Messages();
        update.setId(messageId);
        update.setIsRead(1);
        messagesService.updateById(update);
    }

    private PhotoNoticeItemVo toCsItem(PhotoCsSessionVo session) {
        PhotoNoticeItemVo item = new PhotoNoticeItemVo();
        item.setKey("cs-" + session.getId());
        item.setType("cs");
        item.setTypeTag("客服");
        item.setTypeClass("cs");
        item.setTitle("在线客服");
        item.setMessage(StringUtils.defaultIfBlank(session.getLastMessage(), "点击进入对话"));
        item.setTime(session.getUpdateTime());
        int unread = session.getUserUnread() == null ? 0 : session.getUserUnread();
        item.setBadge(unread > 0 ? unread : null);
        item.setUnread(unread > 0);
        item.setUrl("/package/service/chat?sessionId=" + session.getId());
        item.setRefId(session.getId());
        return item;
    }

    private PhotoNoticeItemVo toMessageItem(Messages message) {
        PhotoNoticeItemVo item = new PhotoNoticeItemVo();
        item.setKey("message-" + message.getId());
        item.setType("message");
        item.setTypeTag(resolveMessageTypeTag(message));
        item.setTypeClass(resolveMessageTypeClass(message));
        item.setTitle(StringUtils.defaultIfBlank(message.getTitle(), "系统通知"));
        item.setMessage(StringUtils.defaultIfBlank(message.getContent(), "点击查看详情"));
        item.setTime(message.getCreateTime());
        boolean unread = !Objects.equals(message.getIsRead(), 1);
        item.setUnread(unread);
        item.setBadge(unread ? 1 : null);
        item.setUrl(message.getUrl());
        item.setRefId(message.getId());
        return item;
    }

    private String resolveMessageTypeTag(Messages message) {
        String title = StringUtils.defaultString(message.getTitle());
        String url = StringUtils.defaultString(message.getUrl());
        if (title.contains("钱包") || title.contains("充值") || title.contains("提现")
                || title.contains("退款") || title.contains("余额") || url.contains("/wallet")) {
            return "钱包";
        }
        if (title.contains("冲印") || url.contains("logistics") || url.contains("print-progress")) {
            return "冲印";
        }
        if (title.contains("修复") || url.contains("/repair/")) {
            return "修复";
        }
        if (title.contains("反馈")) {
            return "反馈";
        }
        if (title.contains("订单") || url.contains("/order")) {
            return "订单";
        }
        return "通知";
    }

    private String resolveMessageTypeClass(Messages message) {
        String tag = resolveMessageTypeTag(message);
        if ("钱包".equals(tag)) {
            return "wallet";
        }
        if ("冲印".equals(tag)) {
            return "print";
        }
        if ("修复".equals(tag)) {
            return "repair";
        }
        if ("反馈".equals(tag)) {
            return "feedback";
        }
        if ("订单".equals(tag)) {
            return "order";
        }
        return "notice";
    }
}
