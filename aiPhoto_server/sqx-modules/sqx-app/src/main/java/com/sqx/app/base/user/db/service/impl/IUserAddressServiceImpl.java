package com.sqx.app.base.user.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.base.user.db.mapper.UserAddressMapper;
import com.sqx.app.base.user.db.service.IUserAddressService;
import com.sqx.app.base.user.domain.entity.UserAddress;
import org.springframework.stereotype.Service;

@Service
public class IUserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements IUserAddressService {
}
