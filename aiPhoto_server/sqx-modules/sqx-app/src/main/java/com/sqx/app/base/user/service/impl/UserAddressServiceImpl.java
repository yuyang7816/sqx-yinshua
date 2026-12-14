package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserAddressService;
import com.sqx.app.base.user.domain.bo.UserAddressIdBo;
import com.sqx.app.base.user.domain.bo.UserAddressPageBo;
import com.sqx.app.base.user.domain.bo.UserAddressSaveBo;
import com.sqx.app.base.user.domain.entity.UserAddress;
import com.sqx.app.base.user.domain.vo.UserAddressVo;
import com.sqx.app.base.user.service.UserAddressService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserAddressServiceImpl implements UserAddressService {

    @Resource
    private IUserAddressService userAddressService;

    @Override
    public IPage<UserAddressVo> page(Long userId, UserAddressPageBo bo) {
        Page<UserAddress> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getUpdateTime);
        IPage<UserAddress> dataPage = userAddressService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream().map(this::toVo).collect(Collectors.toList()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAddressVo save(Long userId, UserAddressSaveBo bo) {
        UserAddress entity;
        if (bo.getId() != null) {
            entity = requireAddress(userId, bo.getId());
        } else {
            entity = new UserAddress();
            entity.setUserId(userId);
        }
        entity.setReceiverName(StringUtils.trim(bo.getReceiverName()));
        entity.setReceiverPhone(StringUtils.trim(bo.getReceiverPhone()));
        entity.setProvince(StringUtils.trim(bo.getProvince()));
        entity.setCity(StringUtils.trim(bo.getCity()));
        entity.setDistrict(StringUtils.trim(bo.getDistrict()));
        entity.setDetailAddress(StringUtils.trim(bo.getDetailAddress()));
        boolean setDefault = Objects.equals(bo.getIsDefault(), 1);
        if (bo.getId() == null) {
            long count = userAddressService.count(new LambdaQueryWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, userId));
            if (count == 0) {
                setDefault = true;
            }
        }
        entity.setIsDefault(setDefault ? 1 : 0);
        if (setDefault) {
            clearDefault(userId, entity.getId());
        }
        if (entity.getId() == null) {
            userAddressService.save(entity);
        } else {
            userAddressService.updateById(entity);
        }
        return toVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, UserAddressIdBo bo) {
        UserAddress entity = requireAddress(userId, bo.getId());
        userAddressService.removeById(entity.getId());
        if (Objects.equals(entity.getIsDefault(), 1)) {
            UserAddress latest = userAddressService.getOne(new LambdaQueryWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, userId)
                    .orderByDesc(UserAddress::getUpdateTime)
                    .last("limit 1"));
            if (latest != null) {
                latest.setIsDefault(1);
                userAddressService.updateById(latest);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, UserAddressIdBo bo) {
        UserAddress entity = requireAddress(userId, bo.getId());
        clearDefault(userId, entity.getId());
        entity.setIsDefault(1);
        userAddressService.updateById(entity);
    }

    private UserAddress requireAddress(Long userId, Long addressId) {
        UserAddress entity = userAddressService.getById(addressId);
        if (entity == null || !Objects.equals(entity.getUserId(), userId)) {
            throw new BizException("地址不存在");
        }
        return entity;
    }

    private void clearDefault(Long userId, Long excludeId) {
        LambdaUpdateWrapper<UserAddress> wrapper = new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getIsDefault, 0);
        if (excludeId != null) {
            wrapper.ne(UserAddress::getId, excludeId);
        }
        userAddressService.update(null, wrapper);
    }

    private UserAddressVo toVo(UserAddress entity) {
        UserAddressVo vo = new UserAddressVo();
        BeanUtils.copyProperties(entity, vo);
        vo.setFullAddress(buildFullAddress(entity));
        return vo;
    }

    private String buildFullAddress(UserAddress entity) {
        return entity.getProvince() + entity.getCity() + entity.getDistrict() + entity.getDetailAddress();
    }
}
