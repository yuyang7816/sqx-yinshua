package com.sqx.app.vip.rights.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.vip.rights.db.service.IVipRightsService;
import com.sqx.app.vip.rights.domain.bo.VipRightsInfoBo;
import com.sqx.app.vip.rights.domain.bo.VipRightsPageBo;
import com.sqx.app.vip.rights.domain.bo.VipRightsSaveBo;
import com.sqx.app.vip.rights.domain.bo.VipRightsUpdateBo;
import com.sqx.app.vip.rights.domain.entity.VipRights;
import com.sqx.app.vip.rights.domain.vo.VipRightsVo;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VipRightsServiceImplTest {

    @Mock
    private IVipRightsService iVipRightsService;

    @InjectMocks
    private VipRightsServiceImpl service;

    @Test
    void saveInfo_shouldPersistRights() {
        VipRightsSaveBo bo = new VipRightsSaveBo();
        bo.setName("免费修复");

        service.saveInfo(bo);

        ArgumentCaptor<VipRights> captor = ArgumentCaptor.forClass(VipRights.class);
        verify(iVipRightsService).save(captor.capture());
        assertEquals("免费修复", captor.getValue().getName());
    }

    @Test
    void pageInfo_shouldMapRecords() {
        VipRightsPageBo bo = new VipRightsPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);

        VipRights rights = new VipRights();
        rights.setId(1L);
        rights.setName("无限保存");
        Page<VipRights> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(rights));
        when(iVipRightsService.page(any(Page.class), any())).thenReturn(dataPage);

        IPage<VipRightsVo> page = service.pageInfo(bo);

        assertEquals(1, page.getRecords().size());
        assertEquals("无限保存", page.getRecords().get(0).getName());
    }

    @Test
    void info_shouldThrowWhenMissing() {
        VipRightsInfoBo bo = new VipRightsInfoBo();
        bo.setId(99L);
        when(iVipRightsService.getById(99L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.info(bo));
    }

    @Test
    void info_shouldReturnVo() {
        VipRightsInfoBo bo = new VipRightsInfoBo();
        bo.setId(1L);
        VipRights rights = new VipRights();
        rights.setId(1L);
        rights.setName("专属客服");
        when(iVipRightsService.getById(1L)).thenReturn(rights);

        VipRightsVo vo = service.info(bo);

        assertEquals("专属客服", vo.getName());
    }

    @Test
    void updateInfo_shouldUpdateById() {
        VipRightsUpdateBo bo = new VipRightsUpdateBo();
        bo.setId(1L);
        bo.setName("更新权益");

        service.updateInfo(bo);

        verify(iVipRightsService).updateById(any(VipRights.class));
    }

    @Test
    void delete_shouldRemoveById() {
        VipRightsInfoBo bo = new VipRightsInfoBo();
        bo.setId(1L);

        service.delete(bo);

        verify(iVipRightsService).removeById(1L);
    }

    @Test
    void list_shouldReturnEmptyWhenNoRights() {
        when(iVipRightsService.list()).thenReturn(Collections.emptyList());

        List<VipRightsVo> list = service.list();

        assertTrue(list.isEmpty());
    }

    @Test
    void list_shouldMapAllRights() {
        VipRights rights = new VipRights();
        rights.setId(1L);
        rights.setName("优先处理");
        when(iVipRightsService.list()).thenReturn(Collections.singletonList(rights));

        List<VipRightsVo> list = service.list();

        assertEquals(1, list.size());
        assertEquals("优先处理", list.get(0).getName());
    }
}
