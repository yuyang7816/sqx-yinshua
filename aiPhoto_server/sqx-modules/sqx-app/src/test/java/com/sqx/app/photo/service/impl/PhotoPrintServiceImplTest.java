package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.IPhotoPrintAddonService;
import com.sqx.app.photo.db.service.IPhotoPrintPaperService;
import com.sqx.app.photo.db.service.IPhotoPrintSettingService;
import com.sqx.app.photo.db.service.IPhotoPrintSizeService;
import com.sqx.app.photo.db.service.IPhotoPrintSkuService;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.entity.PhotoPrintAddon;
import com.sqx.app.photo.domain.entity.PhotoPrintPaper;
import com.sqx.app.photo.domain.entity.PhotoPrintSetting;
import com.sqx.app.photo.domain.entity.PhotoPrintSize;
import com.sqx.app.photo.domain.entity.PhotoPrintSku;
import com.sqx.app.photo.domain.vo.PhotoPrintOptionsVo;
import com.sqx.app.photo.domain.vo.PhotoPrintQuoteVo;
import com.sqx.app.photo.domain.vo.PhotoPrintSettingVo;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoPrintServiceImplTest {

    @Mock
    private IPhotoPrintSkuService photoPrintSkuService;
    @Mock
    private IPhotoPrintSizeService photoPrintSizeService;
    @Mock
    private IPhotoPrintPaperService photoPrintPaperService;
    @Mock
    private IPhotoPrintAddonService photoPrintAddonService;
    @Mock
    private IPhotoPrintSettingService photoPrintSettingService;
    @Mock
    private IUserService userService;

    @InjectMocks
    private PhotoPrintServiceImpl photoPrintService;

    private PhotoPrintSku sku;
    private PhotoPrintSize size;
    private PhotoPrintPaper paper;
    private PhotoPrintSetting setting;

    @BeforeEach
    void setUp() {
        size = new PhotoPrintSize();
        size.setId(10L);
        size.setSizeCode("size_6");
        size.setSizeName("6寸");
        size.setStatus(1);

        paper = new PhotoPrintPaper();
        paper.setId(20L);
        paper.setPaperCode("velvet");
        paper.setPaperName("绒面相纸");
        paper.setStatus(1);

        sku = new PhotoPrintSku();
        sku.setId(1L);
        sku.setSkuName("6寸绒面相纸冲印");
        sku.setPrintSizeId(10L);
        sku.setPaperTypeId(20L);
        sku.setPrintSize("6寸");
        sku.setPaperType("绒面相纸");
        sku.setPrice(new BigDecimal("19.90"));
        sku.setVipPrice(new BigDecimal("17.90"));
        sku.setStatus(1);
        sku.setSort(1);

        setting = new PhotoPrintSetting();
        setting.setId(1L);
        setting.setShippingFee(new BigDecimal("8.00"));
        setting.setFreeShippingAmount(new BigDecimal("99.00"));
        setting.setIncludeSave(1);
        setting.setPromoText("冲印即赠高清数字保存");
    }

    @Test
    void listOptions_shouldReturnVipPriceForActiveMember() {
        UserEntity user = new UserEntity();
        user.setUserId(1L);
        user.setIsVip(1);
        user.setVipExpireTime(LocalDateTime.now().plusDays(10));
        when(userService.getById(1L)).thenReturn(user);
        when(photoPrintSkuService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(sku));
        when(photoPrintSizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(size));
        when(photoPrintPaperService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(paper));
        when(photoPrintAddonService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(photoPrintSettingService.getById(1L)).thenReturn(setting);

        PhotoPrintOptionsVo vo = photoPrintService.listOptions(1L);

        assertTrue(vo.getVipActive());
        assertEquals(new BigDecimal("17.90"), vo.getSkus().get(0).getDisplayPrice());
        assertEquals("¥17.90", vo.getStartPriceText().replace("¥", "¥"));
    }

    @Test
    void quote_shouldApplyFreeShippingWhenGoodsAmountReached() {
        when(photoPrintSkuService.getById(1L)).thenReturn(sku);
        when(photoPrintAddonService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(photoPrintSettingService.getById(1L)).thenReturn(setting);

        PrintQuoteBo bo = new PrintQuoteBo();
        bo.setPrintSkuId(1L);
        bo.setPrintQuantity(5);
        PhotoPrintQuoteVo quote = photoPrintService.quote(null, bo);

        assertEquals(new BigDecimal("99.50"), quote.getGoodsAmount());
        assertEquals(new BigDecimal("0.00"), quote.getShippingFee());
        assertEquals(new BigDecimal("99.50"), quote.getTotalAmount());
        assertTrue(quote.getPrintSpecRemark().contains("含数字保存"));
    }

    @Test
    void quote_shouldChargeOrderAddonOnce() {
        PhotoPrintAddon addon = new PhotoPrintAddon();
        addon.setId(2L);
        addon.setAddonName("复古相框");
        addon.setPrice(new BigDecimal("29.00"));
        addon.setChargeType("order");
        addon.setStatus(1);
        when(photoPrintSkuService.getById(1L)).thenReturn(sku);
        when(photoPrintAddonService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(addon));
        when(photoPrintSettingService.getById(1L)).thenReturn(setting);

        PrintQuoteBo bo = new PrintQuoteBo();
        bo.setPrintSkuId(1L);
        bo.setPrintQuantity(3);
        bo.setAddonIds(Collections.singletonList(2L));
        PhotoPrintQuoteVo quote = photoPrintService.quote(null, bo);

        assertEquals(new BigDecimal("88.70"), quote.getGoodsAmount());
        assertEquals(1, quote.getLines().stream().filter(line -> "addon".equals(line.getItemType())).findFirst().get().getQuantity());
    }

    @Test
    void quote_shouldRejectInvalidAddon() {
        when(photoPrintSkuService.getById(1L)).thenReturn(sku);
        when(photoPrintAddonService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        PrintQuoteBo bo = new PrintQuoteBo();
        bo.setPrintSkuId(1L);
        bo.setAddonIds(Arrays.asList(99L));

        assertThrows(BizException.class, () -> photoPrintService.quote(null, bo));
    }

    @Test
    void saveSku_shouldApplyDefaults() {
        when(photoPrintSizeService.getById(10L)).thenReturn(size);
        when(photoPrintPaperService.getById(20L)).thenReturn(paper);
        when(photoPrintSkuService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoPrintSkuSaveBo bo = new PhotoPrintSkuSaveBo();
        bo.setPrintSizeId(10L);
        bo.setPaperTypeId(20L);
        bo.setPrice(new BigDecimal("10.00"));

        photoPrintService.saveSku(bo);

        verify(photoPrintSkuService).save(any(PhotoPrintSku.class));
    }

    @Test
    void updateSku_shouldThrowWhenMissing() {
        when(photoPrintSkuService.getById(1L)).thenReturn(null);
        PhotoPrintSkuUpdateBo bo = new PhotoPrintSkuUpdateBo();
        bo.setId(1L);
        assertThrows(BizException.class, () -> photoPrintService.updateSku(bo));
    }

    @Test
    void loadSetting_shouldCreateDefaultWhenMissing() {
        when(photoPrintSettingService.getById(1L)).thenReturn(null);

        PhotoPrintSettingVo vo = photoPrintService.getSetting();

        verify(photoPrintSettingService).save(any(PhotoPrintSetting.class));
        assertNotNull(vo);
    }

    @Test
    void quote_shouldChargeShippingWhenBelowThreshold() {
        when(photoPrintSkuService.getById(1L)).thenReturn(sku);
        when(photoPrintAddonService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(photoPrintSettingService.getById(1L)).thenReturn(setting);

        PrintQuoteBo bo = new PrintQuoteBo();
        bo.setPrintSkuId(1L);
        bo.setPrintQuantity(1);
        PhotoPrintQuoteVo quote = photoPrintService.quote(null, bo);

        assertEquals(new BigDecimal("19.90"), quote.getGoodsAmount());
        assertEquals(new BigDecimal("8.00"), quote.getShippingFee());
        assertEquals(new BigDecimal("27.90"), quote.getTotalAmount());
    }

    @Test
    void listOptions_shouldUseNormalPriceForGuest() {
        when(photoPrintSkuService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(sku));
        when(photoPrintSizeService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(size));
        when(photoPrintPaperService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(paper));
        when(photoPrintAddonService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(photoPrintSettingService.getById(1L)).thenReturn(setting);

        PhotoPrintOptionsVo vo = photoPrintService.listOptions(null);

        assertFalse(vo.getVipActive());
        assertEquals(new BigDecimal("19.90"), vo.getSkus().get(0).getDisplayPrice());
    }

    @Test
    void buildPrintSpecRemark_shouldIncludeAddonsAndSaveFlag() {
        PhotoPrintAddon addon = new PhotoPrintAddon();
        addon.setId(3L);
        String remark = photoPrintService.buildPrintSpecRemark(sku, 2, Collections.singletonList(addon), setting);

        assertTrue(remark.contains("含数字保存"));
        assertTrue(remark.contains("addons:3"));
        assertTrue(remark.contains("×2"));
    }

    @Test
    void resolveSku_shouldRejectInvalidSku() {
        sku.setStatus(0);
        when(photoPrintSkuService.getById(1L)).thenReturn(sku);

        PrintQuoteBo bo = new PrintQuoteBo();
        bo.setPrintSkuId(1L);

        assertThrows(BizException.class, () -> photoPrintService.quote(null, bo));
    }
}
