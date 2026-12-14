package com.sqx.app.referral.withdraw.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawalAccountService;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawRecordConfirmBo;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawRecordInfoBo;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawRecordPageBo;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawRecordSaveBo;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawRecordUpdateBo;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.referral.withdraw.domain.vo.WithdrawRecordVo;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.service.ISysConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WithdrawRecordServiceImplTest {

    @Mock
    private IWithdrawRecordService iWithdrawRecordService;
    @Mock
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Mock
    private ISysConfigService iSysConfigService;
    @Mock
    private IUserService iUserService;
    @Mock
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Mock
    private IReferralCommissionService iReferralCommissionService;
    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private IUserWalletService iUserWalletService;
    @Mock
    private PhotoUserNotifyService photoUserNotifyService;

    @InjectMocks
    private WithdrawRecordServiceImpl service;

    private ReferralUserCommission commission;

    @BeforeEach
    void setUp() {
        commission = new ReferralUserCommission();
        commission.setUserId(1L);
        commission.setCommission(new BigDecimal("100.00"));
    }

    @Test
    void saveInfo_shouldRejectWhenCommissionMissing() {
        WithdrawRecordSaveBo bo = buildSaveBo(new BigDecimal("10"));
        when(iReferralUserCommissionService.getByUserId(1L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.saveInfo(bo));
    }

    @Test
    void saveInfo_shouldRejectInsufficientBalance() {
        WithdrawRecordSaveBo bo = buildSaveBo(new BigDecimal("200"));
        when(iReferralUserCommissionService.getByUserId(1L)).thenReturn(commission);

        assertThrows(BizException.class, () -> service.saveInfo(bo));
    }

    @Test
    void saveInfo_shouldRejectAmountAboveMax() {
        WithdrawRecordSaveBo bo = buildSaveBo(new BigDecimal("50"));
        when(iReferralUserCommissionService.getByUserId(1L)).thenReturn(commission);
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MAX)).thenReturn("30");

        assertThrows(BizException.class, () -> service.saveInfo(bo));
    }

    @Test
    void saveInfo_shouldRejectAmountBelowMin() {
        WithdrawRecordSaveBo bo = buildSaveBo(new BigDecimal("5"));
        when(iReferralUserCommissionService.getByUserId(1L)).thenReturn(commission);
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MAX)).thenReturn("100");
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MIN)).thenReturn("10");

        assertThrows(BizException.class, () -> service.saveInfo(bo));
    }

    @Test
    void saveInfo_shouldPersistAndDeductCommission() {
        WithdrawRecordSaveBo bo = buildSaveBo(new BigDecimal("20"));
        when(iReferralUserCommissionService.getByUserId(1L)).thenReturn(commission);
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MAX)).thenReturn("100");
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MIN)).thenReturn("1");
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_RATE)).thenReturn("0.01");

        service.saveInfo(bo);

        ArgumentCaptor<WithdrawRecord> captor = ArgumentCaptor.forClass(WithdrawRecord.class);
        verify(iWithdrawRecordService).save(captor.capture());
        assertEquals(new BigDecimal("19.80"), captor.getValue().getActualAmount());
        assertEquals(1, captor.getValue().getStatus());
        verify(iReferralUserCommissionService).decr(1L, new BigDecimal("20"));
        verify(iReferralCommissionService).saveWithdraw(1L, new BigDecimal("20"));
    }

    @Test
    void pageInfo_shouldReturnEmptyWhenUserFilterMiss() {
        WithdrawRecordPageBo bo = new WithdrawRecordPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserPhone("999");
        when(iUserService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

        IPage<WithdrawRecordVo> page = service.pageInfo(bo);

        assertEquals(0, page.getTotal());
    }

    @Test
    void pageInfo_shouldMapRecordsWithUser() {
        WithdrawRecordPageBo bo = new WithdrawRecordPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserId(1L);

        WithdrawRecord record = new WithdrawRecord();
        record.setId(1L);
        record.setUserId(1L);
        record.setAmount(new BigDecimal("10"));
        Page<WithdrawRecord> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(record));

        UserEntity user = new UserEntity();
        user.setUserId(1L);
        user.setUserName("张三");
        user.setPhone("13800000000");

        when(iWithdrawRecordService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.getById(1L)).thenReturn(user);
        when(iWithdrawalAccountService.getOne(any(Wrapper.class))).thenReturn(null);

        IPage<WithdrawRecordVo> page = service.pageInfo(bo);

        assertEquals(1, page.getRecords().size());
        assertEquals("张三", page.getRecords().get(0).getUserName());
    }

    @Test
    void info_shouldThrowWhenMissing() {
        WithdrawRecordInfoBo bo = new WithdrawRecordInfoBo();
        bo.setId(99L);
        when(iWithdrawRecordService.getById(99L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.info(bo));
    }

    @Test
    void updateInfo_shouldUpdateById() {
        WithdrawRecordUpdateBo bo = new WithdrawRecordUpdateBo();
        bo.setId(1L);

        service.updateInfo(bo);

        verify(iWithdrawRecordService).updateById(any(WithdrawRecord.class));
    }

    @Test
    void delete_shouldRemoveById() {
        WithdrawRecordInfoBo bo = new WithdrawRecordInfoBo();
        bo.setId(1L);

        service.delete(bo);

        verify(iWithdrawRecordService).removeById(1L);
    }

    @Test
    void confirm_shouldApproveCommissionWithdraw() {
        WithdrawRecord record = buildPendingRecord();
        when(iWithdrawRecordService.getById(1L)).thenReturn(record);
        when(iUserWalletTransactionService.getOne(any(Wrapper.class))).thenReturn(null);

        WithdrawRecordConfirmBo bo = new WithdrawRecordConfirmBo();
        bo.setId(1L);
        bo.setStatus(2);
        service.confirm(bo);

        assertEquals(2, record.getStatus());
        verify(iReferralUserCommissionService, never()).incr(any(), any());
        verify(photoUserNotifyService).notifyWalletWithdrawSuccess(1L, new BigDecimal("20"));
    }

    @Test
    void confirm_shouldRejectWithoutReason() {
        WithdrawRecord record = buildPendingRecord();
        when(iWithdrawRecordService.getById(1L)).thenReturn(record);

        WithdrawRecordConfirmBo bo = new WithdrawRecordConfirmBo();
        bo.setId(1L);
        bo.setStatus(3);

        assertThrows(BizException.class, () -> service.confirm(bo));
    }

    @Test
    void confirm_shouldRefundCommissionWhenNoWalletTransaction() {
        WithdrawRecord record = buildPendingRecord();
        when(iWithdrawRecordService.getById(1L)).thenReturn(record);
        when(iUserWalletTransactionService.getOne(any(Wrapper.class))).thenReturn(null);

        WithdrawRecordConfirmBo bo = new WithdrawRecordConfirmBo();
        bo.setId(1L);
        bo.setStatus(3);
        bo.setReason("资料不全");
        service.confirm(bo);

        assertEquals(3, record.getStatus());
        verify(iReferralUserCommissionService).incr(1L, new BigDecimal("20"));
        verify(iReferralCommissionService).saveRefuseWithdraw(1L, new BigDecimal("20"));
    }

    @Test
    void confirm_shouldRefundWalletWhenWalletTransactionExists() {
        WithdrawRecord record = buildPendingRecord();
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setId(10L);
        transaction.setDescription("提现申请");
        when(iWithdrawRecordService.getById(1L)).thenReturn(record);
        when(iUserWalletTransactionService.getOne(any(Wrapper.class))).thenReturn(transaction);
        when(iUserWalletService.incr(1L, new BigDecimal("20"))).thenReturn(1);

        WithdrawRecordConfirmBo bo = new WithdrawRecordConfirmBo();
        bo.setId(1L);
        bo.setStatus(3);
        bo.setReason("账户异常");
        service.confirm(bo);

        verify(iUserWalletService).incr(1L, new BigDecimal("20"));
        verify(iUserWalletTransactionService).save(any(UserWalletTransaction.class));
        verify(photoUserNotifyService).notifyWalletWithdrawRejected(1L, new BigDecimal("20"), "账户异常");
        verify(iReferralUserCommissionService, never()).incr(any(), any());
    }

    @Test
    void confirm_shouldRejectAlreadyProcessed() {
        WithdrawRecord record = buildPendingRecord();
        record.setStatus(2);
        when(iWithdrawRecordService.getById(1L)).thenReturn(record);

        WithdrawRecordConfirmBo bo = new WithdrawRecordConfirmBo();
        bo.setId(1L);
        bo.setStatus(2);

        assertThrows(BizException.class, () -> service.confirm(bo));
    }

    private WithdrawRecordSaveBo buildSaveBo(BigDecimal amount) {
        WithdrawRecordSaveBo bo = new WithdrawRecordSaveBo();
        bo.setUserId(1L);
        bo.setAmount(amount);
        bo.setAccountType(1);
        return bo;
    }

    private WithdrawRecord buildPendingRecord() {
        WithdrawRecord record = new WithdrawRecord();
        record.setId(1L);
        record.setUserId(1L);
        record.setAmount(new BigDecimal("20"));
        record.setStatus(1);
        return record;
    }
}
