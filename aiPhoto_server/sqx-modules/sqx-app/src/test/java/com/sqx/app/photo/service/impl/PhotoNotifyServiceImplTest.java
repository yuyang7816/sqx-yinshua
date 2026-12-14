package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.entity.Messages;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.domain.bo.PhotoNotifyPageBo;
import com.sqx.app.photo.domain.vo.PhotoCsSessionVo;
import com.sqx.app.photo.domain.vo.PhotoNoticeItemVo;
import com.sqx.app.photo.domain.vo.PhotoNotifyConfigVo;
import com.sqx.app.photo.domain.vo.PhotoNotifySummaryVo;
import com.sqx.app.photo.service.PhotoCsService;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhotoNotifyServiceImplTest {

    @Mock
    private IMessagesService messagesService;
    @Mock
    private PhotoCsService photoCsService;
    @Mock
    private AiphotoAppProperties aiphotoAppProperties;

    @InjectMocks
    private PhotoNotifyServiceImpl service;

    @Test
    void unreadSummary_shouldReturnZeroWhenUserMissing() {
        PhotoNotifySummaryVo vo = service.unreadSummary(null);
        assertEquals(0, vo.getTotalUnread());
    }

    @Test
    void unreadSummary_shouldAggregateUnread() {
        when(messagesService.count(any())).thenReturn(2L);
        when(photoCsService.getUserUnreadCount(1L)).thenReturn(3);

        PhotoNotifySummaryVo vo = service.unreadSummary(1L);

        assertEquals(2, vo.getMessageUnread());
        assertEquals(3, vo.getCsUnread());
        assertEquals(5, vo.getTotalUnread());
    }

    @Test
    void pageNotices_shouldReturnEmptyWhenUserMissing() {
        PhotoNotifyPageBo bo = new PhotoNotifyPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);

        assertEquals(0, service.pageNotices(null, bo).getTotal());
    }

    @Test
    void pageNotices_shouldMergeCsAndMessagesOnFirstPage() {
        PhotoNotifyPageBo bo = new PhotoNotifyPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);

        PhotoCsSessionVo session = new PhotoCsSessionVo();
        session.setId(10L);
        session.setLastMessage("你好");
        session.setUpdateTime(LocalDateTime.now());
        session.setUserUnread(2);
        when(photoCsService.listUserSessions(1L)).thenReturn(Collections.singletonList(session));
        when(messagesService.count(any())).thenReturn(1L);

        Messages message = new Messages();
        message.setId(20L);
        message.setTitle("订单通知");
        message.setContent("您的订单已支付");
        message.setCreateTime(LocalDateTime.now().minusMinutes(1));
        message.setIsRead(0);
        message.setUrl("/package/user/order");
        when(messagesService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(message));

        List<PhotoNoticeItemVo> records = service.pageNotices(1L, bo).getRecords();

        assertEquals(2, records.size());
        assertEquals("cs", records.get(0).getType());
        assertEquals("message", records.get(1).getType());
        assertEquals("订单", records.get(1).getTypeTag());
    }

    @Test
    void pageNotices_shouldReturnEmptyWhenOffsetBeyondTotal() {
        PhotoNotifyPageBo bo = new PhotoNotifyPageBo();
        bo.setPage(99L);
        bo.setLimit(10L);
        when(photoCsService.listUserSessions(1L)).thenReturn(Collections.emptyList());
        when(messagesService.count(any())).thenReturn(1L);

        assertTrue(service.pageNotices(1L, bo).getRecords().isEmpty());
    }

    @Test
    void getConfig_shouldReturnEmptyWhenTemplateMissing() {
        when(aiphotoAppProperties.getNotifySubscribeTemplateId()).thenReturn("");

        PhotoNotifyConfigVo vo = service.getConfig();

        assertTrue(vo.getSubscribeTemplateIds().isEmpty());
    }

    @Test
    void getConfig_shouldReturnTemplateId() {
        when(aiphotoAppProperties.getNotifySubscribeTemplateId()).thenReturn("tpl-001");

        PhotoNotifyConfigVo vo = service.getConfig();

        assertEquals(Collections.singletonList("tpl-001"), vo.getSubscribeTemplateIds());
    }

    @Test
    void markMessageRead_shouldValidateOwnership() {
        Messages message = new Messages();
        message.setId(1L);
        message.setUserId(2L);
        message.setIsRead(0);
        when(messagesService.getById(1L)).thenReturn(message);

        assertThrows(BizException.class, () -> service.markMessageRead(1L, 1L));
    }

    @Test
    void markMessageRead_shouldUpdateUnreadMessage() {
        Messages message = new Messages();
        message.setId(1L);
        message.setUserId(1L);
        message.setIsRead(0);
        when(messagesService.getById(1L)).thenReturn(message);

        service.markMessageRead(1L, 1L);

        verify(messagesService).updateById(any(Messages.class));
    }

    @Test
    void markMessageRead_shouldRejectInvalidParams() {
        assertThrows(BizException.class, () -> service.markMessageRead(null, 1L));
    }

    @Test
    void pageNotices_shouldResolveWalletAndRepairTags() {
        PhotoNotifyPageBo bo = new PhotoNotifyPageBo();
        bo.setPage(1L);
        bo.setLimit(5L);
        when(photoCsService.listUserSessions(1L)).thenReturn(Collections.emptyList());
        when(messagesService.count(any())).thenReturn(2L);

        Messages walletMsg = new Messages();
        walletMsg.setId(1L);
        walletMsg.setTitle("钱包充值成功");
        walletMsg.setContent("充值 10 元");
        walletMsg.setCreateTime(LocalDateTime.now());
        walletMsg.setIsRead(1);

        Messages repairMsg = new Messages();
        repairMsg.setId(2L);
        repairMsg.setTitle("修复完成");
        repairMsg.setContent("查看结果");
        repairMsg.setUrl("/package/repair/result?id=1");
        repairMsg.setCreateTime(LocalDateTime.now().minusHours(1));
        repairMsg.setIsRead(0);

        when(messagesService.list(any(Wrapper.class))).thenReturn(Arrays.asList(walletMsg, repairMsg));

        List<PhotoNoticeItemVo> records = service.pageNotices(1L, bo).getRecords();

        assertEquals(2, records.size());
        assertEquals("wallet", records.get(0).getTypeClass());
        assertEquals("repair", records.get(1).getTypeClass());
        assertNotNull(records.get(1).getBadge());
    }
}
