package com.sqx.app.wallet.wallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletInfoBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletPageBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletSaveBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletUpdateAmountBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletUpdateBo;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;
import com.sqx.app.wallet.wallet.enums.Operator;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.shiro.utils.UserContextHolder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserWalletServiceImplTest {

    @Mock
    private IUserWalletService iUserWalletService;
    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private IUserService iUserService;

    @InjectMocks
    private UserWalletServiceImpl service;

    @Test
    void pageInfo_shouldReturnEmptyWhenUserFilterMiss() {
        UserWalletPageBo bo = new UserWalletPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setUserPhone("999");
        when(iUserService.list(any(Wrapper.class))).thenReturn(Collections.emptyList());

        IPage<UserWalletVo> page = service.pageInfo(bo);

        assertEquals(0, page.getTotal());
        assertTrue(page.getRecords().isEmpty());
    }

    @Test
    void pageInfo_shouldMapWalletRecords() {
        UserWalletPageBo bo = new UserWalletPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);

        UserWallet wallet = new UserWallet();
        wallet.setId(1L);
        wallet.setUserId(1L);
        wallet.setAmount(new BigDecimal("88.00"));
        Page<UserWallet> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(wallet));

        UserEntity user = new UserEntity();
        user.setUserId(1L);
        user.setUserName("张三");
        user.setPhone("13800000000");

        when(iUserWalletService.page(any(Page.class), any(Wrapper.class))).thenReturn(dataPage);
        when(iUserService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(user));

        UserWalletVo vo = service.pageInfo(bo).getRecords().get(0);

        assertEquals("张三", vo.getUserName());
        assertEquals(new BigDecimal("88.00"), vo.getAmount());
    }

    @Test
    void info_shouldThrowWhenMissing() {
        UserWalletInfoBo bo = new UserWalletInfoBo();
        bo.setId(99L);
        when(iUserWalletService.getById(99L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.info(bo));
    }

    @Test
    void wallet_shouldReturnZeroWhenWalletMissing() {
        try (MockedStatic<UserContextHolder> holder = mockStatic(UserContextHolder.class)) {
            holder.when(UserContextHolder::getAppUserId).thenReturn(1L);
            when(iUserWalletService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

            UserWalletVo vo = service.wallet();

            assertEquals(1L, vo.getUserId());
            assertEquals(BigDecimal.ZERO, vo.getAmount());
        }
    }

    @Test
    void updateAmount_shouldIncreaseBalance() {
        UserWallet wallet = new UserWallet();
        wallet.setUserId(1L);
        when(iUserWalletService.getOne(any(LambdaQueryWrapper.class))).thenReturn(wallet);
        when(iUserWalletService.incr(1L, new BigDecimal("5.00"))).thenReturn(1);

        UserWalletUpdateAmountBo bo = new UserWalletUpdateAmountBo();
        bo.setUserId(1L);
        bo.setAmount(new BigDecimal("5.00"));
        bo.setOperator(Operator.INCR.getValue());

        service.updateAmount(bo);

        verify(iUserWalletTransactionService).save(any());
    }

    @Test
    void updateAmount_shouldRejectInvalidAmount() {
        UserWalletUpdateAmountBo bo = new UserWalletUpdateAmountBo();
        bo.setAmount(BigDecimal.ZERO);
        assertThrows(BizException.class, () -> service.updateAmount(bo));
    }

    @Test
    void saveInfo_shouldPersistWallet() {
        UserWalletSaveBo bo = new UserWalletSaveBo();
        bo.setUserId(1L);
        bo.setAmount(new BigDecimal("1.00"));
        service.saveInfo(bo);
        verify(iUserWalletService).save(any(UserWallet.class));
    }

    @Test
    void updateInfo_shouldUpdateById() {
        UserWalletUpdateBo bo = new UserWalletUpdateBo();
        bo.setId(1L);
        service.updateInfo(bo);
        verify(iUserWalletService).updateById(any(UserWallet.class));
    }
}
