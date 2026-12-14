package com.sqx.app.referral.withdraw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.sqx.app.referral.withdraw.domain.bo.*;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.referral.withdraw.domain.vo.WithdrawRecordVo;
import com.sqx.app.referral.withdraw.service.WithdrawRecordService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 提现记录 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-05 10:10:32
 */
@Service
public class WithdrawRecordServiceImpl implements WithdrawRecordService {

    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveInfo(WithdrawRecordSaveBo withdrawRecordSaveBo) {
        // 用户收益余额
        ReferralUserCommission referralUserCommission = iReferralUserCommissionService.getByUserId(withdrawRecordSaveBo.getUserId());
        if (Objects.isNull(referralUserCommission)) {
            throw new BizException("用户收益不存在");
        }

        if (withdrawRecordSaveBo.getAmount().compareTo(referralUserCommission.getCommission()) > 0) {
            throw new BizException("余额不足");
        }

        String maxAmount = iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MAX);
        if (withdrawRecordSaveBo.getAmount().compareTo(new BigDecimal(maxAmount)) > 0) {
            throw new BizException("最大提现金额为" + maxAmount);
        }

        String minAmount = iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MIN);
        if (withdrawRecordSaveBo.getAmount().compareTo(new BigDecimal(minAmount)) < 0) {
            throw new BizException("最小提现金额为" + maxAmount);
        }

        // 计算到账金额
        String serviceFeeRate = iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_RATE);
        BigDecimal serviceFee = withdrawRecordSaveBo.getAmount().multiply(new BigDecimal(serviceFeeRate));
        BigDecimal actualAmount = withdrawRecordSaveBo.getAmount().subtract(serviceFee);

        // 保存提现记录
        WithdrawRecord withdrawRecord = new WithdrawRecord();
        BeanUtils.copyProperties(withdrawRecordSaveBo, withdrawRecord);
        withdrawRecord.setActualAmount(actualAmount);
        withdrawRecord.setServiceFee(serviceFee);
        withdrawRecord.setStatus(1);

        iWithdrawRecordService.save(withdrawRecord);

        // 扣除用户收益余额
        iReferralUserCommissionService.decr(withdrawRecordSaveBo.getUserId(), withdrawRecordSaveBo.getAmount());

        // 用户收益明细
        iReferralCommissionService.saveWithdraw(withdrawRecordSaveBo.getUserId(), withdrawRecordSaveBo.getAmount());
    }

    @Override
    public IPage<WithdrawRecordVo> pageInfo(WithdrawRecordPageBo withdrawRecordPageBo) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(
                withdrawRecordPageBo.getUserId(),
                withdrawRecordPageBo.getUserPhone(),
                withdrawRecordPageBo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyWithdrawPage(withdrawRecordPageBo);
        }

        Page<WithdrawRecord> initPage = PageUtil.initPage(withdrawRecordPageBo.getPage(), withdrawRecordPageBo.getLimit());

        QueryWrapper<WithdrawRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(Objects.nonNull(withdrawRecordPageBo.getUserId()), WithdrawRecord::getUserId, withdrawRecordPageBo.getUserId())
                .in(userIds != null, WithdrawRecord::getUserId, userIds)
                .eq(Objects.nonNull(withdrawRecordPageBo.getStatus()), WithdrawRecord::getStatus, withdrawRecordPageBo.getStatus())
                .orderByDesc(WithdrawRecord::getCreateTime);

        IPage<WithdrawRecord> iPage = iWithdrawRecordService.page(initPage, queryWrapper);
        List<WithdrawRecordVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (WithdrawRecord record : iPage.getRecords()) {
                voList.add(toVo(record));
            }
        }

        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public WithdrawRecordVo info(WithdrawRecordInfoBo withdrawRecordInfoBo) {
        WithdrawRecord withdrawRecord = iWithdrawRecordService.getById(withdrawRecordInfoBo.getId());
        if (Objects.isNull(withdrawRecord)) {
            throw new BizException("信息不存在");
        }
        return toVo(withdrawRecord);
    }

    @Override
    public void updateInfo(WithdrawRecordUpdateBo withdrawRecordUpdateBo) {
        WithdrawRecord withdrawRecord = new WithdrawRecord();
        BeanUtils.copyProperties(withdrawRecordUpdateBo, withdrawRecord);

        iWithdrawRecordService.updateById(withdrawRecord);
    }

    @Override
    public void delete(WithdrawRecordInfoBo withdrawRecordInfoBo) {
        iWithdrawRecordService.removeById(withdrawRecordInfoBo.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirm(WithdrawRecordConfirmBo withdrawRecordConfirmBo) {
        WithdrawRecord withdrawRecord = iWithdrawRecordService.getById(withdrawRecordConfirmBo.getId());
        if (Objects.isNull(withdrawRecord)) {
            throw new BizException("提现信息不存在");
        }
        if (!Objects.equals(withdrawRecord.getStatus(), 1)) {
            throw new BizException("该提现记录已处理");
        }

        Integer status = withdrawRecordConfirmBo.getStatus();
        if (status == null) {
            status = 2;
        }

        UserWalletTransaction walletTransaction = findWalletWithdrawTransaction(
                withdrawRecord.getId(), withdrawRecord.getUserId(), withdrawRecord.getAmount());

        if (Objects.equals(status, 2)) {
            withdrawRecord.setStatus(2);
            withdrawRecord.setWithdrawTime(LocalDateTime.now());
            iWithdrawRecordService.updateById(withdrawRecord);
            completeWalletWithdrawTransaction(walletTransaction);
            photoUserNotifyService.notifyWalletWithdrawSuccess(withdrawRecord.getUserId(), withdrawRecord.getAmount());
            return;
        }

        if (Objects.equals(status, 3)) {
            if (StringUtils.isBlank(withdrawRecordConfirmBo.getReason())) {
                throw new BizException("请填写拒绝理由");
            }
            withdrawRecord.setStatus(3);
            withdrawRecord.setReason(withdrawRecordConfirmBo.getReason());
            iWithdrawRecordService.updateById(withdrawRecord);

            if (walletTransaction != null) {
                refundWalletWithdraw(withdrawRecord, walletTransaction);
                photoUserNotifyService.notifyWalletWithdrawRejected(withdrawRecord.getUserId(),
                        withdrawRecord.getAmount(), withdrawRecord.getReason());
                return;
            }

            iReferralUserCommissionService.incr(withdrawRecord.getUserId(), withdrawRecord.getAmount());
            iReferralCommissionService.saveRefuseWithdraw(withdrawRecord.getUserId(), withdrawRecord.getAmount());
            return;
        }

        throw new BizException("非法操作");
    }

    private WithdrawRecordVo toVo(WithdrawRecord record) {
        WithdrawRecordVo vo = new WithdrawRecordVo();
        BeanUtils.copyProperties(record, vo);

        UserEntity userEntity = iUserService.getById(record.getUserId());
        if (Objects.nonNull(userEntity)) {
            vo.setUserEntity(userEntity);
            vo.setUserName(userEntity.getUserName());
            vo.setUserPhone(userEntity.getPhone());
        }

        WithdrawalAccount withdrawalAccount = iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, record.getUserId())
                .eq(WithdrawalAccount::getType, record.getAccountType())
                .last("limit 1"));
        if (Objects.nonNull(withdrawalAccount)) {
            vo.setWithdrawalAccount(withdrawalAccount);
        }
        return vo;
    }

    private List<Long> resolveUserIdsByPhoneAndNickname(Long userId, String userPhone, String userNickname) {
        if (userId != null || StringUtils.isAllBlank(userPhone, userNickname)) {
            return null;
        }
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<UserEntity>()
                .like(StringUtils.isNotBlank(userPhone), UserEntity::getPhone, StringUtils.trimToEmpty(userPhone))
                .like(StringUtils.isNotBlank(userNickname), UserEntity::getUserName, StringUtils.trimToEmpty(userNickname));
        return iUserService.list(wrapper).stream()
                .map(UserEntity::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private IPage<WithdrawRecordVo> emptyWithdrawPage(WithdrawRecordPageBo bo) {
        Page<WithdrawRecordVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }

    private UserWalletTransaction findWalletWithdrawTransaction(Long withdrawRecordId, Long userId, BigDecimal amount) {
        UserWalletTransaction transaction = iUserWalletTransactionService.getOne(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getUserId, userId)
                .eq(UserWalletTransaction::getTransactionType, 4)
                .eq(UserWalletTransaction::getStatus, 1)
                .like(UserWalletTransaction::getExtraData, "\"withdrawRecordId\":" + withdrawRecordId)
                .last("limit 1"));
        if (transaction != null) {
            return transaction;
        }
        return iUserWalletTransactionService.getOne(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getUserId, userId)
                .eq(UserWalletTransaction::getTransactionType, 4)
                .eq(UserWalletTransaction::getStatus, 1)
                .eq(UserWalletTransaction::getAmount, amount)
                .orderByDesc(UserWalletTransaction::getCreateTime)
                .last("limit 1"));
    }

    private void completeWalletWithdrawTransaction(UserWalletTransaction walletTransaction) {
        if (walletTransaction == null) {
            return;
        }
        walletTransaction.setStatus(2);
        walletTransaction.setDescription(StringUtils.defaultString(walletTransaction.getDescription()) + "，管理员已确认转账");
        iUserWalletTransactionService.updateById(walletTransaction);
    }

    private void refundWalletWithdraw(WithdrawRecord withdrawRecord, UserWalletTransaction walletTransaction) {
        int rows = iUserWalletService.incr(withdrawRecord.getUserId(), withdrawRecord.getAmount());
        if (rows <= 0) {
            throw new BizException("钱包退款失败");
        }
        walletTransaction.setStatus(3);
        walletTransaction.setDescription(StringUtils.defaultString(walletTransaction.getDescription())
                + "，提现被拒绝：" + StringUtils.defaultString(withdrawRecord.getReason()));
        iUserWalletTransactionService.updateById(walletTransaction);

        UserWalletTransaction refundTransaction = new UserWalletTransaction();
        refundTransaction.setUserId(withdrawRecord.getUserId());
        refundTransaction.setAmount(withdrawRecord.getAmount());
        refundTransaction.setTransactionType(3);
        refundTransaction.setDirection(1);
        refundTransaction.setBizType(5);
        refundTransaction.setStatus(2);
        refundTransaction.setTitle("提现退回");
        refundTransaction.setDescription("提现申请被拒绝，退回余额：" + withdrawRecord.getAmount());
        iUserWalletTransactionService.save(refundTransaction);
    }
}
