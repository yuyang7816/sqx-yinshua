package com.sqx.app.base.messages.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.bo.MessagesInfoBo;
import com.sqx.app.base.messages.domain.bo.MessagesPageBo;
import com.sqx.app.base.messages.domain.bo.MessagesSaveBo;
import com.sqx.app.base.messages.domain.bo.MessagesUpdateBo;
import com.sqx.app.base.messages.domain.entity.Messages;
import com.sqx.app.base.messages.domain.vo.MessagesVo;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessagesServiceImplTest {

    @Mock
    private IMessagesService iMessagesService;

    @InjectMocks
    private MessagesServiceImpl service;

    @Test
    void saveInfo_shouldPersistMessage() {
        MessagesSaveBo bo = new MessagesSaveBo();
        bo.setUserId(1L);
        bo.setTitle("订单通知");
        bo.setContent("支付成功");

        service.saveInfo(bo);

        ArgumentCaptor<Messages> captor = ArgumentCaptor.forClass(Messages.class);
        verify(iMessagesService).save(captor.capture());
        assertEquals("订单通知", captor.getValue().getTitle());
    }

    @Test
    void pageInfo_shouldDelegateToDbService() {
        MessagesPageBo bo = new MessagesPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        Page<MessagesVo> page = new Page<>(1, 10, 0);
        when(iMessagesService.pageInfo(any(Page.class), any(MessagesPageBo.class))).thenReturn(page);

        IPage<MessagesVo> result = service.pageInfo(bo);

        assertEquals(0, result.getTotal());
    }

    @Test
    void info_shouldThrowWhenMissing() {
        MessagesInfoBo bo = new MessagesInfoBo();
        bo.setId(99L);
        when(iMessagesService.getById(99L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.info(bo));
    }

    @Test
    void info_shouldReturnVo() {
        MessagesInfoBo bo = new MessagesInfoBo();
        bo.setId(1L);
        Messages entity = new Messages();
        entity.setId(1L);
        entity.setTitle("系统消息");
        entity.setContent("内容");
        when(iMessagesService.getById(1L)).thenReturn(entity);

        MessagesVo vo = service.info(bo);

        assertEquals("系统消息", vo.getTitle());
        assertEquals("内容", vo.getContent());
    }

    @Test
    void updateInfo_shouldUpdateById() {
        MessagesUpdateBo bo = new MessagesUpdateBo();
        bo.setId(1L);
        bo.setTitle("更新标题");

        service.updateInfo(bo);

        verify(iMessagesService).updateById(any(Messages.class));
    }

    @Test
    void delete_shouldRemoveById() {
        MessagesInfoBo bo = new MessagesInfoBo();
        bo.setId(1L);

        service.delete(bo);

        verify(iMessagesService).removeById(1L);
    }
}
