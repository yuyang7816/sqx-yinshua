package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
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
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoCsServiceImplTest {

    @Mock
    private IPhotoCsSessionService photoCsSessionService;
    @Mock
    private IPhotoCsMessageService photoCsMessageService;
    @Mock
    private IUserService iUserService;
    @Mock
    private IPhotoContentConfigService photoContentConfigService;
    @Mock
    private PhotoUserNotifyService photoUserNotifyService;

    @InjectMocks
    private PhotoCsServiceImpl service;

    private PhotoCsSession session;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        session = new PhotoCsSession();
        session.setId(10L);
        session.setUserId(1L);
        session.setLastMessage("hello");
        session.setUserUnread(2);
        session.setAdminUnread(1);
        session.setStatus("open");
        session.setUpdateTime(LocalDateTime.now());

        user = new UserEntity();
        user.setUserId(1L);
        user.setUserName("张三");
        user.setPhone("13800000000");
        user.setAvatar("avatar.png");
    }

    @Test
    void getOrCreateSession_shouldRejectNullUser() {
        assertThrows(BizException.class, () -> service.getOrCreateSession(null));
    }

    @Test
    void getOrCreateSession_shouldReturnExistingSession() {
        when(photoCsSessionService.getOne(any())).thenReturn(session);
        when(iUserService.getById(1L)).thenReturn(user);

        PhotoCsSessionVo vo = service.getOrCreateSession(1L);

        assertEquals(10L, vo.getId());
        assertEquals("张三", vo.getUserName());
    }

    @Test
    void getOrCreateSession_shouldCreateWhenMissing() {
        when(photoCsSessionService.getOne(any())).thenReturn(null);
        doAnswer(invocation -> {
            PhotoCsSession saved = invocation.getArgument(0);
            saved.setId(11L);
            return true;
        }).when(photoCsSessionService).save(any(PhotoCsSession.class));
        when(iUserService.getById(1L)).thenReturn(user);

        PhotoCsSessionVo vo = service.getOrCreateSession(1L);

        verify(photoCsSessionService).save(any(PhotoCsSession.class));
        assertEquals(11L, vo.getId());
        assertEquals("open", vo.getStatus());
    }

    @Test
    void listUserSessions_shouldReturnEmptyWhenUserMissing() {
        assertTrue(service.listUserSessions(null).isEmpty());
    }

    @Test
    void getUserUnreadCount_shouldReturnZeroWhenUserMissing() {
        assertEquals(0, service.getUserUnreadCount(null));
    }

    @Test
    void getUserUnreadCount_shouldSumUnread() {
        PhotoCsSession another = new PhotoCsSession();
        another.setUserUnread(null);
        when(photoCsSessionService.list(any(Wrapper.class))).thenReturn(Arrays.asList(session, another));

        assertEquals(2, service.getUserUnreadCount(1L));
    }

    @Test
    void getAdminUnreadCount_shouldSumAdminUnread() {
        PhotoCsSession another = new PhotoCsSession();
        another.setAdminUnread(3);
        when(photoCsSessionService.list(any(Wrapper.class))).thenReturn(Arrays.asList(session, another));

        assertEquals(4, service.getAdminUnreadCount());
    }

    @Test
    void adminSessionPage_shouldMapRecords() {
        PhotoCsSessionPageBo bo = new PhotoCsSessionPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        Page<PhotoCsSession> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(session));
        when(photoCsSessionService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.getById(1L)).thenReturn(user);

        IPage<PhotoCsSessionVo> page = service.adminSessionPage(bo);

        assertEquals(1, page.getRecords().size());
        assertEquals("13800000000", page.getRecords().get(0).getUserPhone());
    }

    @Test
    void messagePage_shouldRejectUnauthorizedUser() {
        PhotoCsMessagePageBo bo = new PhotoCsMessagePageBo();
        bo.setSessionId(10L);
        bo.setPage(1L);
        bo.setLimit(10L);
        when(photoCsSessionService.getById(10L)).thenReturn(session);

        assertThrows(BizException.class, () -> service.messagePage(99L, false, bo));
    }

    @Test
    void messagePage_shouldMapMessagesAndMarkRead() {
        PhotoCsMessagePageBo bo = new PhotoCsMessagePageBo();
        bo.setSessionId(10L);
        bo.setPage(1L);
        bo.setLimit(10L);

        PhotoCsMessage message = new PhotoCsMessage();
        message.setId(1L);
        message.setSessionId(10L);
        message.setSenderType("admin");
        message.setContent("您好");
        message.setIsRead(0);

        Page<PhotoCsMessage> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(message));

        when(photoCsSessionService.getById(10L)).thenReturn(session);
        when(photoCsMessageService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.getById(1L)).thenReturn(user);
        when(photoContentConfigService.getOne(any())).thenReturn(buildCsConfig());

        List<PhotoCsMessageVo> records = service.messagePage(1L, false, bo).getRecords();

        assertEquals(1, records.size());
        assertEquals("客服小美", records.get(0).getSenderName());
        verify(photoCsSessionService).updateById(session);
        assertEquals(0, session.getUserUnread());
    }

    @Test
    void sendUserMessage_shouldValidateLoginAndOwnership() {
        PhotoCsMessageSendBo bo = new PhotoCsMessageSendBo();
        bo.setSessionId(10L);
        bo.setContent("问题咨询");

        assertThrows(BizException.class, () -> service.sendUserMessage(null, bo));

        when(photoCsSessionService.getById(10L)).thenReturn(session);
        assertThrows(BizException.class, () -> service.sendUserMessage(99L, bo));
    }

    @Test
    void sendUserMessage_shouldRejectBlankContent() {
        PhotoCsMessageSendBo bo = new PhotoCsMessageSendBo();
        bo.setSessionId(10L);
        bo.setContent("  ");
        when(photoCsSessionService.getById(10L)).thenReturn(session);

        assertThrows(BizException.class, () -> service.sendUserMessage(1L, bo));
    }

    @Test
    void sendUserMessage_shouldPersistAndIncreaseAdminUnread() {
        PhotoCsMessageSendBo bo = new PhotoCsMessageSendBo();
        bo.setSessionId(10L);
        bo.setContent(" 需要帮忙 ");
        when(photoCsSessionService.getById(10L)).thenReturn(session);
        when(iUserService.getById(1L)).thenReturn(user);
        when(photoContentConfigService.getOne(any())).thenReturn(null);

        PhotoCsMessageVo vo = service.sendUserMessage(1L, bo);

        verify(photoCsMessageService).save(any(PhotoCsMessage.class));
        verify(photoCsSessionService).updateById(session);
        assertEquals("需要帮忙", vo.getContent());
        assertEquals(2, session.getAdminUnread());
    }

    @Test
    void sendAdminMessage_shouldNotifyUserAndIncreaseUserUnread() {
        PhotoCsMessageSendBo bo = new PhotoCsMessageSendBo();
        bo.setSessionId(10L);
        bo.setContent(buildLongContent());
        when(photoCsSessionService.getById(10L)).thenReturn(session);
        when(iUserService.getById(1L)).thenReturn(user);
        when(photoContentConfigService.getOne(any())).thenReturn(null);

        service.sendAdminMessage(bo);

        verify(photoUserNotifyService).pushCsReply(1L, 10L, buildLongContent());
        assertEquals(120, session.getLastMessage().length());
        assertEquals(3, session.getUserUnread());
    }

    @Test
    void markRead_shouldRejectUnauthorizedUser() {
        when(photoCsSessionService.getById(10L)).thenReturn(session);

        assertThrows(BizException.class, () -> service.markRead(10L, 99L, false));
    }

    @Test
    void markRead_shouldClearAdminUnreadInAdminView() {
        when(photoCsSessionService.getById(10L)).thenReturn(session);

        service.markRead(10L, null, true);

        assertEquals(0, session.getAdminUnread());
        verify(photoCsMessageService).update(isNull(), any());
    }

    @Test
    void markRead_shouldClearUserUnreadInUserView() {
        when(photoCsSessionService.getById(10L)).thenReturn(session);

        service.markRead(10L, 1L, false);

        assertEquals(0, session.getUserUnread());
    }

    @Test
    void requireSession_shouldThrowWhenMissing() {
        when(photoCsSessionService.getById(99L)).thenReturn(null);
        PhotoCsMessageSendBo bo = new PhotoCsMessageSendBo();
        bo.setSessionId(99L);
        bo.setContent("hi");

        assertThrows(BizException.class, () -> service.sendAdminMessage(bo));
    }

    @Test
    void messagePage_shouldUseDefaultUserSenderWhenUserMissing() {
        PhotoCsMessagePageBo bo = new PhotoCsMessagePageBo();
        bo.setSessionId(10L);
        bo.setPage(1L);
        bo.setLimit(10L);

        PhotoCsMessage message = new PhotoCsMessage();
        message.setSenderType("user");
        message.setContent("用户消息");

        Page<PhotoCsMessage> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(message));

        when(photoCsSessionService.getById(10L)).thenReturn(session);
        when(photoCsMessageService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.getById(1L)).thenReturn(null);
        when(photoContentConfigService.getOne(any())).thenReturn(null);

        PhotoCsMessageVo vo = service.messagePage(1L, false, bo).getRecords().get(0);

        assertEquals("用户", vo.getSenderName());
    }

    @Test
    void messagePage_shouldIgnoreInvalidCsConfigJson() {
        PhotoCsMessagePageBo bo = new PhotoCsMessagePageBo();
        bo.setSessionId(10L);
        bo.setPage(1L);
        bo.setLimit(10L);

        PhotoCsMessage message = new PhotoCsMessage();
        message.setSenderType("admin");
        message.setContent("回复");

        Page<PhotoCsMessage> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(message));

        PhotoContentConfig config = new PhotoContentConfig();
        config.setContentJson("{invalid");

        when(photoCsSessionService.getById(10L)).thenReturn(session);
        when(photoCsMessageService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.getById(1L)).thenReturn(user);
        when(photoContentConfigService.getOne(any())).thenReturn(config);

        PhotoCsMessageVo vo = service.messagePage(1L, false, bo).getRecords().get(0);

        assertEquals("在线客服", vo.getSenderName());
    }

    private PhotoContentConfig buildCsConfig() {
        PhotoContentConfig config = new PhotoContentConfig();
        config.setContentJson("{\"title\":\"客服小美\",\"csAvatar\":\"cs.png\"}");
        return config;
    }

    private String buildLongContent() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            builder.append('a');
        }
        return builder.toString();
    }
}
