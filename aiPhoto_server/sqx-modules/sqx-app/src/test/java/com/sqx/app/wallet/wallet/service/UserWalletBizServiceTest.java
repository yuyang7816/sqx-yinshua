package com.sqx.app.wallet.wallet.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawalAccountService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletRechargeBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletWithdrawAccountBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletWithdrawBo;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletWithdrawConfigVo;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.service.ISysConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserWalletBizServiceTest {

    @Mock
    private IUserWalletService iUserWalletService;
    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Mock
    private IWithdrawRecordService iWithdrawRecordService;
    @Mock
    private ISysConfigService iSysConfigService;
    @Mock
    private AiphotoAppProperties aiphotoAppProperties;
    @Mock
    private PhotoUserNotifyService photoUserNotifyService;

    @InjectMocks
    private UserWalletBizService service;

    @BeforeEach
    void setUp() {
        when(aiphotoAppProperties.isUserWalletEnabled()).thenReturn(true);
    }

    @Test
    void ensureUserWalletEnabled_shouldThrowWhenDisabled() {
        when(aiphotoAppProperties.isUserWalletEnabled()).thenReturn(false);
        assertThrows(BizException.class, () -> service.ensureUserWalletEnabled());
    }

    @Test
    void ensureBalancePayEnabled_shouldRequireBalanceSwitch() {
        when(aiphotoAppProperties.isBalancePayEnabled()).thenReturn(false);
        assertThrows(BizException.class, () -> service.ensureBalancePayEnabled());
    }

    @Test
    void getWithdrawConfig_shouldUseDefaults() {
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MIN)).thenReturn("");
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MAX)).thenReturn("");
        when(iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_RATE)).thenReturn("");

        UserWalletWithdrawConfigVo vo = service.getWithdrawConfig();

        assertEquals(new BigDecimal("1"), vo.getMinAmount());
        assertEquals(new BigDecimal("10000"), vo.getMaxAmount());
        assertEquals(BigDecimal.ZERO, vo.getServiceFeeRate());
    }

    @Test
    void applyRechargeSuccess_shouldIncreaseBalance() {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setId(1L);
        transaction.setUserId(1L);
        transaction.setAmount(new BigDecimal("50.00"));
        transaction.setStatus(1);
        transaction.setExtraData("{\"orderNo\":\"R001\"}");
        when(iUserWalletTransactionService.getOne(any(LambdaQueryWrapper.class))).thenReturn(transaction);
        when(iUserWalletService.getOne(any(LambdaQueryWrapper.class))).thenReturn(new UserWallet());
        when(iUserWalletService.incr(1L, new BigDecimal("50.00"))).thenReturn(1);

        service.applyRechargeSuccess("R001", "ali", "ALI001");

        verify(iUserWalletTransactionService).updateById(transaction);
        verify(photoUserNotifyService).notifyWalletRecharge(1L, new BigDecimal("50.00"), "R001");
        assertEquals(2, transaction.getStatus());
    }

    @Test
    void validateRechargeBeforePay_shouldRejectMismatchedAmount() {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(1L);
        transaction.setAmount(new BigDecimal("10.00"));
        transaction.setStatus(1);
        when(iUserWalletTransactionService.getOne(any(LambdaQueryWrapper.class))).thenReturn(transaction);

        BusinessParam param = new BusinessParam();
        param.setOrderNo("R001");
        param.setAmount(new BigDecimal("9.00"));

        assertThrows(BizException.class, () -> service.validateRechargeBeforePay(param));
    }

    @Test
    void saveWithdrawAccount_shouldCreateNewAccount() {
        UserWalletWithdrawAccountBo bo = new UserWalletWithdrawAccountBo();
        bo.setType(1);
        bo.setAccountName("张三");
        bo.setAccountNumber("13800000000");
        when(iWithdrawalAccountService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        service.saveWithdrawAccount(1L, bo);

        verify(iWithdrawalAccountService).save(any(WithdrawalAccount.class));
    }

    @Test
    void withdraw_shouldRejectWhenAccountMissing() {
        UserWalletWithdrawBo bo = new UserWalletWithdrawBo();
        bo.setAmount(new BigDecimal("10.00"));
        bo.setAccountType(1);
        when(iWithdrawalAccountService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(BizException.class, () -> service.withdraw(1L, bo));
    }

    @Test
    void recharge_shouldRejectInvalidAmount() {
        UserWalletRechargeBo bo = new UserWalletRechargeBo();
        bo.setAmount(new BigDecimal("0.00"));
        assertThrows(BizException.class, () -> service.recharge(1L, bo));
    }

    @Test
    void recharge_shouldRequireLogin() {
        UserWalletRechargeBo bo = new UserWalletRechargeBo();
        bo.setAmount(new BigDecimal("10.00"));
        assertThrows(BizException.class, () -> service.recharge(null, bo));
    }
}
