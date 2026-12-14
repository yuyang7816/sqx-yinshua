package com.sqx.app.wallet.transaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionInfoBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionPageBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionSaveBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionUpdateBo;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.transaction.domain.vo.UserWalletTransactionVo;
import com.sqx.app.wallet.transaction.service.UserWalletTransactionService;
import com.sqx.app.photo.service.PhotoOrderChannelRefundService;
import com.sqx.app.wallet.wallet.domain.WalletRechargeExtra;
import com.sqx.app.wallet.wallet.service.UserWalletRechargeRefundService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户钱包交易记录表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:12:03
 */
@Service
public class UserWalletTransactionServiceImpl implements UserWalletTransactionService {

    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IUserService iUserService;
    @Resource
    private PhotoOrderChannelRefundService photoOrderChannelRefundService;
    @Resource
    private UserWalletRechargeRefundService userWalletRechargeRefundService;

    @Override
    public void saveInfo(UserWalletTransactionSaveBo userWalletTransactionSaveBo) {
        UserWalletTransaction userWalletTransaction = new UserWalletTransaction();
        BeanUtils.copyProperties(userWalletTransactionSaveBo, userWalletTransaction);

        iUserWalletTransactionService.save(userWalletTransaction);
    }

    @Override
    public IPage<UserWalletTransactionVo> pageInfo(UserWalletTransactionPageBo userWalletTransactionPageBo) {
        List<Long> userIds = resolveUserIdsByPhoneAndNickname(
                userWalletTransactionPageBo.getUserId(),
                userWalletTransactionPageBo.getUserPhone(),
                userWalletTransactionPageBo.getUserNickname());
        if (userIds != null && userIds.isEmpty()) {
            return emptyTransactionPage(userWalletTransactionPageBo);
        }

        Page<UserWalletTransaction> initPage = PageUtil.initPage(
                userWalletTransactionPageBo.getPage(), userWalletTransactionPageBo.getLimit());

        QueryWrapper<UserWalletTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(Objects.nonNull(userWalletTransactionPageBo.getUserId()), UserWalletTransaction::getUserId, userWalletTransactionPageBo.getUserId())
                .in(userIds != null, UserWalletTransaction::getUserId, userIds)
                .orderByDesc(UserWalletTransaction::getCreateTime);

        IPage<UserWalletTransaction> iPage = iUserWalletTransactionService.page(initPage, queryWrapper);
        List<UserWalletTransactionVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            Map<Long, UserEntity> userMap = loadUserMap(iPage.getRecords().stream()
                    .map(UserWalletTransaction::getUserId)
                    .collect(Collectors.toList()));
            for (UserWalletTransaction record : iPage.getRecords()) {
                voList.add(toVo(record, userMap.get(record.getUserId())));
            }
        }

        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public UserWalletTransactionVo info(UserWalletTransactionInfoBo userWalletTransactionInfoBo) {
        UserWalletTransaction userWalletTransaction = iUserWalletTransactionService.getById(userWalletTransactionInfoBo.getId());
        if (Objects.isNull(userWalletTransaction)) {
            throw new BizException("信息不存在");
        }

        UserWalletTransactionVo vo = new UserWalletTransactionVo();
        BeanUtils.copyProperties(userWalletTransaction, vo);
        fillDisplayFields(vo, loadUserMap(Collections.singletonList(userWalletTransaction.getUserId()))
                .get(userWalletTransaction.getUserId()));
        return vo;
    }

    @Override
    public void updateInfo(UserWalletTransactionUpdateBo userWalletTransactionUpdateBo) {
        UserWalletTransaction userWalletTransaction = new UserWalletTransaction();
        BeanUtils.copyProperties(userWalletTransactionUpdateBo, userWalletTransaction);

        iUserWalletTransactionService.updateById(userWalletTransaction);
    }

    @Override
    public void delete(UserWalletTransactionInfoBo userWalletTransactionInfoBo) {
        iUserWalletTransactionService.removeById(userWalletTransactionInfoBo.getId());
    }

    private UserWalletTransactionVo toVo(UserWalletTransaction record, UserEntity user) {
        UserWalletTransactionVo vo = new UserWalletTransactionVo();
        BeanUtils.copyProperties(record, vo);
        fillDisplayFields(vo, user);
        return vo;
    }

    private void fillDisplayFields(UserWalletTransactionVo vo, UserEntity user) {
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        vo.setTransactionTypeText(mapTransactionTypeText(vo.getTransactionType()));
        vo.setDirectionText(mapDirectionText(vo.getDirection()));
        vo.setStatusText(mapStatusText(vo.getStatus()));
        WalletRechargeExtra extra = WalletRechargeExtra.parse(vo.getExtraData());
        String payChannel = extra.getPayChannel();
        if (StringUtils.isBlank(payChannel) && StringUtils.isNotBlank(vo.getDescription())) {
            if (vo.getDescription().contains("支付方式：wx")) {
                payChannel = "wx";
            } else if (vo.getDescription().contains("支付方式：ali")) {
                payChannel = "ali";
            }
        }
        if (StringUtils.isNotBlank(payChannel)) {
            vo.setPayChannel(payChannel);
            vo.setPayChannelText(photoOrderChannelRefundService.mapPayChannelText(payChannel));
        }
        vo.setCanRefundRecharge(userWalletRechargeRefundService.canRefundRecharge(vo));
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

    private String mapTransactionTypeText(Integer transactionType) {
        if (transactionType == null) {
            return "-";
        }
        switch (transactionType) {
            case 1:
                return "充值";
            case 2:
                return "消费";
            case 3:
                return "退款";
            case 4:
                return "提现";
            case 5:
                return "系统调整";
            case 6:
                return "退保证金";
            default:
                return String.valueOf(transactionType);
        }
    }

    private String mapDirectionText(Integer direction) {
        if (direction == null) {
            return "-";
        }
        if (Objects.equals(direction, 1)) {
            return "收入";
        }
        if (Objects.equals(direction, 2)) {
            return "支出";
        }
        return String.valueOf(direction);
    }

    private String mapStatusText(Integer status) {
        if (status == null) {
            return "-";
        }
        switch (status) {
            case 1:
                return "待处理";
            case 2:
                return "已完成";
            case 3:
                return "已取消";
            case 4:
                return "失败";
            default:
                return String.valueOf(status);
        }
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

    private IPage<UserWalletTransactionVo> emptyTransactionPage(UserWalletTransactionPageBo bo) {
        Page<UserWalletTransactionVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        return page;
    }
}
