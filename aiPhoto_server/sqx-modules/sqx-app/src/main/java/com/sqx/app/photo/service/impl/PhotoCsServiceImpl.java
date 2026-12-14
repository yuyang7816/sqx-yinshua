package com.sqx.app.photo.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoContentConfigService;
import com.sqx.app.photo.db.service.IPhotoCsMessageService;
import com.sqx.app.photo.db.service.IPhotoCsSessionService;
import com.sqx.app.photo.domain.bo.PhotoCsMessagePageBo;
import com.sqx.app.photo.domain.bo.PhotoCsMessageSendBo;
import com.sqx.app.photo.domain.bo.PhotoCsSessionPageBo;
import com.sqx.app.photo.domain.entity.PhotoContentConfig;
import com.sqx.app.photo.domain.entity.PhotoCsMessage;
import com.sqx.app.photo.domain.entity.PhotoCsSession;
import com.sqx.app.photo.domain.vo.PhotoCsMessageVo;
import com.sqx.app.photo.domain.vo.PhotoCsSessionVo;
import com.sqx.app.photo.service.PhotoCsService;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PhotoCsServiceImpl implements PhotoCsService {

    private static final String SENDER_USER = "user";
    private static final String SENDER_ADMIN = "admin";
    private static final String CUSTOMER_SERVICE_CODE = "customer_service";
    private static final String DEFAULT_CS_NAME = "在线客服";

    @Resource
    private IPhotoCsSessionService photoCsSessionService;
    @Resource
    private IPhotoCsMessageService photoCsMessageService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPhotoContentConfigService photoContentConfigService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;

    @Override
    public PhotoCsSessionVo getOrCreateSession(Long userId) {
        if (userId == null) {
            throw new BizException("请先登录");
        }
        PhotoCsSession session = photoCsSessionService.getOne(new LambdaQueryWrapper<PhotoCsSession>()
                .eq(PhotoCsSession::getUserId, userId)
                .orderByDesc(PhotoCsSession::getUpdateTime)
                .last("limit 1"));
        if (session == null) {
            session = new PhotoCsSession();
            session.setUserId(userId);
            session.setLastMessage("");
            session.setUserUnread(0);
            session.setAdminUnread(0);
            session.setStatus("open");
            photoCsSessionService.save(session);
        }
        return toSessionVo(session);
    }

    @Override
    public List<PhotoCsSessionVo> listUserSessions(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        PhotoCsSessionVo sessionVo = getOrCreateSession(userId);
        return Collections.singletonList(sessionVo);
    }

    @Override
    public Integer getUserUnreadCount(Long userId) {
        if (userId == null) {
            return 0;
        }
        List<PhotoCsSession> sessions = photoCsSessionService.list(new LambdaQueryWrapper<PhotoCsSession>()
                .eq(PhotoCsSession::getUserId, userId));
        return sessions.stream()
                .map(item -> item.getUserUnread() == null ? 0 : item.getUserUnread())
                .reduce(0, Integer::sum);
    }

    @Override
    public Integer getAdminUnreadCount() {
        List<PhotoCsSession> sessions = photoCsSessionService.list(new LambdaQueryWrapper<PhotoCsSession>()
                .gt(PhotoCsSession::getAdminUnread, 0));
        return sessions.stream()
                .map(item -> item.getAdminUnread() == null ? 0 : item.getAdminUnread())
                .reduce(0, Integer::sum);
    }

    @Override
    public IPage<PhotoCsSessionVo> adminSessionPage(PhotoCsSessionPageBo bo) {
        Page<PhotoCsSession> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<PhotoCsSession> sessionPage = photoCsSessionService.page(page, new LambdaQueryWrapper<PhotoCsSession>()
                .orderByDesc(PhotoCsSession::getUpdateTime));
        List<PhotoCsSessionVo> records = sessionPage.getRecords().stream()
                .map(this::toSessionVo)
                .collect(Collectors.toList());
        return PageUtil.copyPage(sessionPage, records);
    }

    @Override
    public IPage<PhotoCsMessageVo> messagePage(Long viewerUserId, boolean adminView, PhotoCsMessagePageBo bo) {
        PhotoCsSession session = requireSession(bo.getSessionId());
        if (!adminView && (viewerUserId == null || !Objects.equals(session.getUserId(), viewerUserId))) {
            throw new BizException("无权查看该会话");
        }
        Page<PhotoCsMessage> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<PhotoCsMessage> messagePage = photoCsMessageService.page(page, new LambdaQueryWrapper<PhotoCsMessage>()
                .eq(PhotoCsMessage::getSessionId, bo.getSessionId())
                .orderByAsc(PhotoCsMessage::getCreateTime));
        UserEntity sessionUser = getSessionUser(session);
        CsSenderProfile csProfile = getCsSenderProfile();
        List<PhotoCsMessageVo> records = messagePage.getRecords().stream()
                .map(message -> toMessageVo(message, sessionUser, csProfile))
                .collect(Collectors.toList());
        markRead(session.getId(), viewerUserId, adminView);
        return PageUtil.copyPage(messagePage, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoCsMessageVo sendUserMessage(Long userId, PhotoCsMessageSendBo bo) {
        if (userId == null) {
            throw new BizException("请先登录");
        }
        PhotoCsSession session = requireSession(bo.getSessionId());
        if (!Objects.equals(session.getUserId(), userId)) {
            throw new BizException("无权发送消息");
        }
        return saveMessage(session, SENDER_USER, userId, bo.getContent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoCsMessageVo sendAdminMessage(PhotoCsMessageSendBo bo) {
        PhotoCsSession session = requireSession(bo.getSessionId());
        return saveMessage(session, SENDER_ADMIN, 0L, bo.getContent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long sessionId, Long userId, boolean adminView) {
        PhotoCsSession session = requireSession(sessionId);
        if (!adminView && (userId == null || !Objects.equals(session.getUserId(), userId))) {
            throw new BizException("无权操作该会话");
        }
        if (adminView) {
            session.setAdminUnread(0);
        } else {
            session.setUserUnread(0);
        }
        photoCsSessionService.updateById(session);
        photoCsMessageService.update(null, Wrappers.lambdaUpdate(PhotoCsMessage.class)
                .eq(PhotoCsMessage::getSessionId, sessionId)
                .eq(PhotoCsMessage::getSenderType, adminView ? SENDER_USER : SENDER_ADMIN)
                .set(PhotoCsMessage::getIsRead, 1));
    }

    private PhotoCsMessageVo saveMessage(PhotoCsSession session, String senderType, Long senderId, String content) {
        String messageContent = StringUtils.trimToEmpty(content);
        if (StringUtils.isBlank(messageContent)) {
            throw new BizException("消息内容不能为空");
        }
        PhotoCsMessage message = new PhotoCsMessage();
        message.setSessionId(session.getId());
        message.setSenderType(senderType);
        message.setSenderId(senderId);
        message.setContent(messageContent);
        message.setIsRead(0);
        photoCsMessageService.save(message);

        session.setLastMessage(messageContent.length() > 120 ? messageContent.substring(0, 120) : messageContent);
        if (SENDER_USER.equals(senderType)) {
            session.setAdminUnread((session.getAdminUnread() == null ? 0 : session.getAdminUnread()) + 1);
        } else {
            session.setUserUnread((session.getUserUnread() == null ? 0 : session.getUserUnread()) + 1);
            photoUserNotifyService.pushCsReply(session.getUserId(), session.getId(), messageContent);
        }
        photoCsSessionService.updateById(session);
        return toMessageVo(message, getSessionUser(session), getCsSenderProfile());
    }

    private PhotoCsSession requireSession(Long sessionId) {
        PhotoCsSession session = photoCsSessionService.getById(sessionId);
        if (session == null) {
            throw new BizException("会话不存在");
        }
        return session;
    }

    private PhotoCsSessionVo toSessionVo(PhotoCsSession session) {
        PhotoCsSessionVo vo = new PhotoCsSessionVo();
        BeanUtils.copyProperties(session, vo);
        if (session.getUserId() != null) {
            UserEntity user = iUserService.getById(session.getUserId());
            if (user != null) {
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
            }
        }
        return vo;
    }

    private UserEntity getSessionUser(PhotoCsSession session) {
        if (session == null || session.getUserId() == null) {
            return null;
        }
        return iUserService.getById(session.getUserId());
    }

    private CsSenderProfile getCsSenderProfile() {
        CsSenderProfile profile = new CsSenderProfile();
        profile.name = DEFAULT_CS_NAME;
        profile.avatar = "";
        PhotoContentConfig config = photoContentConfigService.getOne(new LambdaQueryWrapper<PhotoContentConfig>()
                .eq(PhotoContentConfig::getConfigCode, CUSTOMER_SERVICE_CODE)
                .eq(PhotoContentConfig::getStatus, 1)
                .last("limit 1"));
        if (config == null || StringUtils.isBlank(config.getContentJson())) {
            return profile;
        }
        try {
            JSONObject json = JSON.parseObject(config.getContentJson());
            if (json == null) {
                return profile;
            }
            if (StringUtils.isNotBlank(json.getString("title"))) {
                profile.name = json.getString("title");
            }
            if (StringUtils.isNotBlank(json.getString("csAvatar"))) {
                profile.avatar = json.getString("csAvatar");
            }
        } catch (Exception ignored) {
            // 配置解析失败时使用默认客服信息
        }
        return profile;
    }

    private PhotoCsMessageVo toMessageVo(PhotoCsMessage message, UserEntity sessionUser, CsSenderProfile csProfile) {
        PhotoCsMessageVo vo = new PhotoCsMessageVo();
        BeanUtils.copyProperties(message, vo);
        if (SENDER_ADMIN.equals(message.getSenderType())) {
            vo.setSenderName(csProfile.name);
            vo.setSenderAvatar(csProfile.avatar);
        } else if (sessionUser != null) {
            vo.setSenderName(StringUtils.defaultIfBlank(sessionUser.getUserName(), "用户"));
            vo.setSenderAvatar(StringUtils.defaultString(sessionUser.getAvatar()));
        } else {
            vo.setSenderName("用户");
            vo.setSenderAvatar("");
        }
        return vo;
    }

    private static class CsSenderProfile {
        private String name;
        private String avatar;
    }
}
