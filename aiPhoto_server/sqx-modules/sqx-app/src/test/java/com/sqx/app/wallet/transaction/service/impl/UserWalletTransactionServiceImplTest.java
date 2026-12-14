package com.sqx.app.wallet.transaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionInfoBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionPageBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionSaveBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionUpdateBo;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.transaction.domain.vo.UserWalletTransactionVo;
import com.sqx.app.wallet.wallet.service.UserWalletRechargeRefundService;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserWalletTransactionServiceImplTest {

    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private IUserService iUserService;
    @Mock
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;
    @Mock
    private UserWalletRechargeRefundService userWalletRechargeRefundService;

    @InjectMocks
    private UserWalletTransactionServiceImpl service;

    @Test
    void saveInfo_shouldPersistTransaction() {
        UserWalletTransactionSaveBo bo = new UserWalletTransactionSaveBo();
        bo.setUserId(1L);
        bo.setAmount(new BigDecimal("10"));
        bo.setTransactionType((byte) 1);

        service.saveInfo(bo);

        ArgumentCaptor<UserWalletTransaction> captor = ArgumentCaptor.forClass(UserWalletTransaction.class);
        verify(iUserWalletTransactionService).save(captor.capture());
        assertEquals(1L, captor.getValue().getUserId());
    }

    @Test
    void pageInfo_shouldReturnEmptyWhenUserFilterMiss() {
        UserWalletTransactionPageBo bo = new UserWalletTransactionPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserPhone("999");
        when(iUserService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

        IPage<UserWalletTransactionVo> page = service.pageInfo(bo);

        assertEquals(0, page.getTotal());
        assertTrue(page.getRecords().isEmpty());
    }

    @Test
    void pageInfo_shouldMapRecordsWithDisplayFields() {
        UserWalletTransactionPageBo bo = new UserWalletTransactionPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserId(1L);

        UserWalletTransaction record = buildTransaction(1L, 1, 1, 2, "充值单号：R001，支付方式：wx");
        Page<UserWalletTransaction> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(record));

        UserEntity user = new UserEntity();
        user.setUserId(1L);
        user.setUserName("张三");
        user.setPhone("13800000000");

        when(iUserWalletTransactionService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(user));
        when(photoOrderChannelRefundService.mapPayChannelText("wx")).thenReturn("微信支付");
        when(userWalletRechargeRefundService.canRefundRecharge(any(UserWalletTransaction.class))).thenReturn(true);

        IPage<UserWalletTransactionVo> page = service.pageInfo(bo);

        assertEquals(1, page.getRecords().size());
        UserWalletTransactionVo vo = page.getRecords().get(0);
        assertEquals("张三", vo.getUserName());
        assertEquals("充值", vo.getTransactionTypeText());
        assertEquals("收入", vo.getDirectionText());
        assertEquals("已完成", vo.getStatusText());
        assertEquals("wx", vo.getPayChannel());
        assertEquals("微信支付", vo.getPayChannelText());
        assertTrue(vo.getCanRefundRecharge());
    }

    @Test
    void info_shouldThrowWhenMissing() {
        UserWalletTransactionInfoBo bo = new UserWalletTransactionInfoBo();
        bo.setId(99L);
        when(iUserWalletTransactionService.getById(99L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.info(bo));
    }

    @Test
    void info_shouldReturnVoWithAliChannelFromDescription() {
        UserWalletTransactionInfoBo bo = new UserWalletTransactionInfoBo();
        bo.setId(1L);
        UserWalletTransaction record = buildTransaction(1L, 1, 2, 2, "充值单号：R002，支付方式：ali");
        when(iUserWalletTransactionService.getById(1L)).thenReturn(record);
        when(iUserService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
        when(photoOrderChannelRefundService.mapPayChannelText("ali")).thenReturn("支付宝");
        when(userWalletRechargeRefundService.canRefundRecharge(any(UserWalletTransaction.class))).thenReturn(false);

        UserWalletTransactionVo vo = service.info(bo);

        assertNotNull(vo);
        assertEquals("ali", vo.getPayChannel());
        assertEquals("支付宝", vo.getPayChannelText());
        assertFalse(vo.getCanRefundRecharge());
    }

    @Test
    void updateInfo_shouldUpdateById() {
        UserWalletTransactionUpdateBo bo = new UserWalletTransactionUpdateBo();
        bo.setId(1L);
        bo.setTitle("更新标题");

        service.updateInfo(bo);

        verify(iUserWalletTransactionService).updateById(any(UserWalletTransaction.class));
    }

    @Test
    void delete_shouldRemoveById() {
        UserWalletTransactionInfoBo bo = new UserWalletTransactionInfoBo();
        bo.setId(1L);

        service.delete(bo);

        verify(iUserWalletTransactionService).removeById(1L);
    }

    @Test
    void pageInfo_shouldMapUnknownEnumValues() {
        UserWalletTransactionPageBo bo = new UserWalletTransactionPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserId(1L);

        UserWalletTransaction record = buildTransaction(1L, 99, 9, 9, null);
        Page<UserWalletTransaction> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(record));
        when(iUserWalletTransactionService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
        when(userWalletRechargeRefundService.canRefundRecharge(any(UserWalletTransaction.class))).thenReturn(false);

        UserWalletTransactionVo vo = service.pageInfo(bo).getRecords().get(0);

        assertEquals("99", vo.getTransactionTypeText());
        assertEquals("9", vo.getDirectionText());
        assertEquals("9", vo.getStatusText());
    }

    private UserWalletTransaction buildTransaction(Long id, int type, int direction, int status, String description) {
        UserWalletTransaction record = new UserWalletTransaction();
        record.setId(id);
        record.setUserId(1L);
        record.setTransactionType(type);
        record.setDirection(direction);
        record.setStatus(status);
        record.setAmount(new BigDecimal("1.00"));
        record.setDescription(description);
        record.setExtraData(null);
        return record;
    }
}
