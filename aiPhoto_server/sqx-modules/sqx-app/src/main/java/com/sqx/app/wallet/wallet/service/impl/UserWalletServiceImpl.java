package com.sqx.app.wallet.wallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.bo.*;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;
import com.sqx.app.wallet.wallet.enums.Operator;
import com.sqx.app.wallet.wallet.service.UserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.shiro.utils.UserContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户钱包主表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:09:58
 */
@Slf4j
@Service
public class UserWalletServiceImpl implements UserWalletService {

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IUserService iUserService;

    @Override
    public void saveInfo(UserWalletSaveBo userWalletSaveBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletSaveBo, userWallet);

        iUserWalletService.save(userWallet);
    }

    @Override
    public IPage<UserWalletVo> pageInfo(UserWalletPageBo userWalletPageBo) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(userWalletPageBo.getUserPhone(), userWalletPageBo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyWalletPage(userWalletPageBo);
        }

        Page<UserWallet> initPage = PageUtil.initPage(userWalletPageBo.getPage(), userWalletPageBo.getLimit());

        QueryWrapper<UserWallet> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(userIds != null, UserWallet::getUserId, userIds)
                .orderByDesc(UserWallet::getCreateTime);

        IPage<UserWallet> iPage = iUserWalletService.page(initPage, queryWrapper);
        List<UserWalletVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            Map<Long, UserEntity> userMap = loadUserMap(iPage.getRecords().stream()
                    .map(UserWallet::getUserId)
                    .collect(Collectors.toList()));
            for (UserWallet record : iPage.getRecords()) {
                voList.add(toVo(record, userMap.get(record.getUserId())));
            }
        }

        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public UserWalletVo info(UserWalletInfoBo userWalletInfoBo) {
        UserWallet userWallet = iUserWalletService.getById(userWalletInfoBo.getId());
        if (Objects.isNull(userWallet)) {
            throw new BizException("信息不存在");
        }

        UserWalletVo vo = new UserWalletVo();
        BeanUtils.copyProperties(userWallet, vo);
        fillUserInfo(vo, loadUserMap(Collections.singletonList(userWallet.getUserId()))
                .get(userWallet.getUserId()));
        return vo;
    }

    @Override
    public void updateInfo(UserWalletUpdateBo userWalletUpdateBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletUpdateBo, userWallet);

        iUserWalletService.updateById(userWallet);
    }

    @Override
    public void delete(UserWalletInfoBo userWalletInfoBo) {
        iUserWalletService.removeById(userWalletInfoBo.getId());
    }

    @Override
    public UserWalletVo wallet() {
        LambdaQueryWrapper<UserWallet> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserWallet::getUserId, UserContextHolder.getAppUserId());
        UserWallet userWallet = iUserWalletService.getOne(queryWrapper);
        UserWalletVo vo = new UserWalletVo();
        if (Objects.isNull(userWallet)) {
            vo.setUserId(UserContextHolder.getAppUserId());
            vo.setAmount(BigDecimal.ZERO);
            return vo;
        }

        BeanUtils.copyProperties(userWallet, vo);
        fillUserInfo(vo, loadUserMap(Collections.singletonList(userWallet.getUserId()))
                .get(userWallet.getUserId()));
        return vo;
    }

    private UserWalletVo toVo(UserWallet record, UserEntity user) {
        UserWalletVo vo = new UserWalletVo();
        BeanUtils.copyProperties(record, vo);
        fillUserInfo(vo, user);
        return vo;
    }

    private void fillUserInfo(UserWalletVo vo, UserEntity user) {
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
    }

    private Map<Long, UserEntity> loadUserMap(List<Long> userIds) {
        List<Long> ids = userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        return iUserService.list(new LambdaQueryWrapper<UserEntity>().in(UserEntity::getUserId, ids))
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(UserEntity::getUserId, Function.identity(), (left, right) -> left));
    }

    private List<Long> resolveUserIdsByPhoneAndNickname(String userPhone, String userNickname) {
        if (StringUtils.isAllBlank(userPhone, userNickname)) {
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

    private IPage<UserWalletVo> emptyWalletPage(UserWalletPageBo bo) {
        Page<UserWalletVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAmount(UserWalletUpdateAmountBo userWalletUpdateAmountBo) {
        if (userWalletUpdateAmountBo.getAmount() == null
                || userWalletUpdateAmountBo.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("调整金额必须大于0");
        }
        ensureWallet(userWalletUpdateAmountBo.getUserId());
        if (Objects.equals(Operator.INCR.getValue(), userWalletUpdateAmountBo.getOperator())) {
            int rows = iUserWalletService.incr(userWalletUpdateAmountBo.getUserId(), userWalletUpdateAmountBo.getAmount());
            if (rows <= 0) {
                throw new BizException("钱包余额增加失败");
            }
            recordTransaction(userWalletUpdateAmountBo, 1, "管理员增加余额", String.format("管理员增加余额: %s", userWalletUpdateAmountBo.getAmount()));
            return;
        }

        if (Objects.equals(Operator.DECR.getValue(), userWalletUpdateAmountBo.getOperator())) {
            int rows = iUserWalletService.decr(userWalletUpdateAmountBo.getUserId(), userWalletUpdateAmountBo.getAmount());
            if (rows <= 0) {
                throw new BizException("钱包余额不足或扣除失败");
            }
            recordTransaction(userWalletUpdateAmountBo, 2, "管理员扣除余额", String.format("管理员扣除余额: %s", userWalletUpdateAmountBo.getAmount()));
            return;
        }

        log.error("不支持的操作: [{}]", userWalletUpdateAmountBo.getOperator());
        throw new BizException("不支持的操作");
    }

    private void ensureWallet(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("limit 1"));
        if (wallet != null) {
            return;
        }
        UserWallet newWallet = new UserWallet();
        newWallet.setUserId(userId);
        newWallet.setAmount(BigDecimal.ZERO);
        iUserWalletService.save(newWallet);
    }
    /**
     * 记录钱包交易流水
     */
    private void recordTransaction(UserWalletUpdateAmountBo bo, int direction, String title, String description) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(bo.getUserId());
        transaction.setAmount(bo.getAmount());
        transaction.setTransactionType(5);
        transaction.setStatus(2);
        transaction.setDirection(direction);
        transaction.setTitle(title);
        transaction.setDescription(description);

        try {
            iUserWalletTransactionService.save(transaction);
        } catch (Exception e) {
            log.warn("保存交易记录失败，用户ID: {}, 金额: {}", bo.getUserId(), bo.getAmount(), e);
        }
    }

}
