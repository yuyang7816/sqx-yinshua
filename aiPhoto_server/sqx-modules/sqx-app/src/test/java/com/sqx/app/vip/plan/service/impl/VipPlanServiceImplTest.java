package com.sqx.app.vip.plan.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.bo.VipPlanInfoBo;
import com.sqx.app.vip.plan.domain.bo.VipPlanPageBo;
import com.sqx.app.vip.plan.domain.bo.VipPlanSaveBo;
import com.sqx.app.vip.plan.domain.bo.VipPlanUpdateBo;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.app.vip.plan.domain.vo.VipPlanVo;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VipPlanServiceImplTest {

    @Mock
    private IVipPlanService iVipPlanService;

    @InjectMocks
    private VipPlanServiceImpl service;

    @Test
    void saveInfo_shouldPersistPlan() {
        VipPlanSaveBo bo = new VipPlanSaveBo();
        bo.setName("月度会员");
        bo.setAmount(new BigDecimal("19.9"));

        service.saveInfo(bo);

        ArgumentCaptor<VipPlan> captor = ArgumentCaptor.forClass(VipPlan.class);
        verify(iVipPlanService).save(captor.capture());
        assertEquals("月度会员", captor.getValue().getName());
    }

    @Test
    void pageInfo_shouldMapRecords() {
        VipPlanPageBo bo = new VipPlanPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);

        VipPlan plan = new VipPlan();
        plan.setId(1L);
        plan.setName("年度会员");
        Page<VipPlan> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(plan));
        when(iVipPlanService.page(any(Page.class), any())).thenReturn(dataPage);

        IPage<VipPlanVo> page = service.pageInfo(bo);

        assertEquals(1, page.getRecords().size());
        assertEquals("年度会员", page.getRecords().get(0).getName());
    }

    @Test
    void info_shouldThrowWhenMissing() {
        VipPlanInfoBo bo = new VipPlanInfoBo();
        bo.setId(99L);
        when(iVipPlanService.getById(99L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.info(bo));
    }

    @Test
    void info_shouldReturnVo() {
        VipPlanInfoBo bo = new VipPlanInfoBo();
        bo.setId(1L);
        VipPlan plan = new VipPlan();
        plan.setId(1L);
        plan.setName("季度会员");
        when(iVipPlanService.getById(1L)).thenReturn(plan);

        VipPlanVo vo = service.info(bo);

        assertEquals("季度会员", vo.getName());
    }

    @Test
    void updateInfo_shouldUpdateById() {
        VipPlanUpdateBo bo = new VipPlanUpdateBo();
        bo.setId(1L);
        bo.setName("更新套餐");

        service.updateInfo(bo);

        verify(iVipPlanService).updateById(any(VipPlan.class));
    }

    @Test
    void delete_shouldRemoveById() {
        VipPlanInfoBo bo = new VipPlanInfoBo();
        bo.setId(1L);

        service.delete(bo);

        verify(iVipPlanService).removeById(1L);
    }

    @Test
    void list_shouldReturnEmptyWhenNoPlans() {
        when(iVipPlanService.list()).thenReturn(Collections.emptyList());

        List<VipPlanVo> list = service.list();

        assertTrue(list.isEmpty());
    }

    @Test
    void list_shouldMapAllPlans() {
        VipPlan plan = new VipPlan();
        plan.setId(1L);
        plan.setName("体验会员");
        when(iVipPlanService.list()).thenReturn(Collections.singletonList(plan));

        List<VipPlanVo> list = service.list();

        assertEquals(1, list.size());
        assertEquals("体验会员", list.get(0).getName());
    }
}
