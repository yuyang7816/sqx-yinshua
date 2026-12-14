package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserAddressService;
import com.sqx.app.base.user.domain.bo.UserAddressIdBo;
import com.sqx.app.base.user.domain.bo.UserAddressPageBo;
import com.sqx.app.base.user.domain.bo.UserAddressSaveBo;
import com.sqx.app.base.user.domain.entity.UserAddress;
import com.sqx.app.base.user.domain.vo.UserAddressVo;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAddressServiceImplTest {

    @Mock
    private IUserAddressService userAddressService;

    @InjectMocks
    private UserAddressServiceImpl service;

    @Test
    void page_shouldMapAddressList() {
        UserAddressPageBo bo = new UserAddressPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);

        UserAddress entity = buildAddress(1L, 1L, 1);
        Page<UserAddress> dataPage = new Page<>(1, 10, 1);
        dataPage.setRecords(Collections.singletonList(entity));
        when(userAddressService.page(any(Page.class), any())).thenReturn(dataPage);

        IPage<UserAddressVo> page = service.page(1L, bo);

        assertEquals(1, page.getRecords().size());
        assertTrue(page.getRecords().get(0).getFullAddress().contains("高新区"));
    }

    @Test
    void save_shouldCreateFirstAddressAsDefault() {
        UserAddressSaveBo bo = new UserAddressSaveBo();
        bo.setReceiverName(" 张三 ");
        bo.setReceiverPhone("13800000000");
        bo.setProvince("陕西省");
        bo.setCity("西安市");
        bo.setDistrict("高新区");
        bo.setDetailAddress("软件园");

        when(userAddressService.count(any())).thenReturn(0L);

        UserAddressVo vo = service.save(1L, bo);

        verify(userAddressService).save(any(UserAddress.class));
        verify(userAddressService).update(isNull(), any());
        assertEquals("张三", vo.getReceiverName());
        assertEquals(1, vo.getIsDefault());
    }

    @Test
    void save_shouldUpdateExistingAddress() {
        UserAddress existing = buildAddress(2L, 1L, 0);
        when(userAddressService.getById(2L)).thenReturn(existing);

        UserAddressSaveBo bo = new UserAddressSaveBo();
        bo.setId(2L);
        bo.setReceiverName("李四");
        bo.setReceiverPhone("13900000000");
        bo.setProvince("陕西省");
        bo.setCity("西安市");
        bo.setDistrict("雁塔区");
        bo.setDetailAddress("小寨");
        bo.setIsDefault(1);

        UserAddressVo vo = service.save(1L, bo);

        verify(userAddressService).updateById(existing);
        assertEquals("李四", vo.getReceiverName());
    }

    @Test
    void save_shouldRejectForeignAddress() {
        UserAddress existing = buildAddress(2L, 99L, 0);
        when(userAddressService.getById(2L)).thenReturn(existing);

        UserAddressSaveBo bo = new UserAddressSaveBo();
        bo.setId(2L);
        bo.setReceiverName("李四");
        bo.setReceiverPhone("13900000000");
        bo.setProvince("陕西省");
        bo.setCity("西安市");
        bo.setDistrict("雁塔区");
        bo.setDetailAddress("小寨");

        assertThrows(BizException.class, () -> service.save(1L, bo));
    }

    @Test
    void delete_shouldPromoteLatestWhenDefaultRemoved() {
        UserAddress entity = buildAddress(1L, 1L, 1);
        UserAddress latest = buildAddress(2L, 1L, 0);
        when(userAddressService.getById(1L)).thenReturn(entity);
        when(userAddressService.getOne(any())).thenReturn(latest);

        UserAddressIdBo bo = new UserAddressIdBo();
        bo.setId(1L);
        service.delete(1L, bo);

        verify(userAddressService).removeById(1L);
        verify(userAddressService).updateById(latest);
        assertEquals(1, latest.getIsDefault());
    }

    @Test
    void setDefault_shouldClearOthers() {
        UserAddress entity = buildAddress(3L, 1L, 0);
        when(userAddressService.getById(3L)).thenReturn(entity);

        UserAddressIdBo bo = new UserAddressIdBo();
        bo.setId(3L);
        service.setDefault(1L, bo);

        verify(userAddressService).update(isNull(), any());
        verify(userAddressService).updateById(entity);
        assertEquals(1, entity.getIsDefault());
    }

    @Test
    void delete_shouldRejectMissingAddress() {
        when(userAddressService.getById(1L)).thenReturn(null);
        UserAddressIdBo bo = new UserAddressIdBo();
        bo.setId(1L);
        assertThrows(BizException.class, () -> service.delete(1L, bo));
    }

    private UserAddress buildAddress(Long id, Long userId, int isDefault) {
        UserAddress entity = new UserAddress();
        entity.setId(id);
        entity.setUserId(userId);
        entity.setReceiverName("张三");
        entity.setReceiverPhone("13800000000");
        entity.setProvince("陕西省");
        entity.setCity("西安市");
        entity.setDistrict("高新区");
        entity.setDetailAddress("软件园");
        entity.setIsDefault(isDefault);
        return entity;
    }
}
