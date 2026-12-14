package com.sqx.app.base.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.user.domain.bo.UserAddressIdBo;
import com.sqx.app.base.user.domain.bo.UserAddressPageBo;
import com.sqx.app.base.user.domain.bo.UserAddressSaveBo;
import com.sqx.app.base.user.domain.vo.UserAddressVo;

public interface UserAddressService {

    IPage<UserAddressVo> page(Long userId, UserAddressPageBo bo);

    UserAddressVo save(Long userId, UserAddressSaveBo bo);

    void delete(Long userId, UserAddressIdBo bo);

    void setDefault(Long userId, UserAddressIdBo bo);
}
