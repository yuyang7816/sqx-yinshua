package com.sqx.app.photo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import com.sqx.app.photo.domain.vo.*;
import com.sqx.app.photo.service.PhotoPrintService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PhotoPrintServiceImpl implements PhotoPrintService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final BigDecimal DEFAULT_SKU_PRICE = new BigDecimal("19.90");

    @Resource
    private IPhotoPrintSkuService photoPrintSkuService;
    @Resource
    private IPhotoPrintSizeService photoPrintSizeService;
    @Resource
    private IPhotoPrintPaperService photoPrintPaperService;
    @Resource
    private IPhotoPrintAddonService photoPrintAddonService;
    @Resource
    private IPhotoPrintSettingService photoPrintSettingService;
    @Resource
    private IUserService userService;

    @Override
    public PhotoPrintOptionsVo listOptions(Long userId) {
        boolean vipActive = isVipActive(userId);
        List<PhotoPrintSkuVo> skus = listActiveSkus().stream()
                .map(item -> toSkuVo(item, vipActive))
                .collect(Collectors.toList());
        List<PhotoPrintSizeVo> sizes = listActiveSizes().stream()
                .map(this::toSizeVo)
                .collect(Collectors.toList());
        List<PhotoPrintPaperVo> papers = listActivePapers().stream()
                .map(this::toPaperVo)
                .collect(Collectors.toList());
        List<PhotoPrintAddonVo> addons = listActiveAddons().stream()
                .map(item -> toAddonVo(item, vipActive))
                .collect(Collectors.toList());
        PhotoPrintSettingVo setting = toSettingVo(loadSetting());
        PhotoPrintOptionsVo vo = new PhotoPrintOptionsVo();
        vo.setSizes(sizes);
        vo.setPapers(papers);
        vo.setSkus(skus);
        vo.setAddons(addons);
        vo.setSetting(setting);
        vo.setVipActive(vipActive);
        if (!skus.isEmpty()) {
            BigDecimal startPrice = skus.stream()
                    .map(PhotoPrintSkuVo::getDisplayPrice)
                    .filter(Objects::nonNull)
                    .min(Comparator.naturalOrder())
                    .orElse(ZERO);
            vo.setStartPrice(startPrice);
            vo.setStartPriceText("¥" + formatMoney(startPrice));
        }
        return vo;
    }

    @Override
    public PhotoPrintQuoteVo quote(Long userId, PrintQuoteBo bo) {
        boolean vipActive = isVipActive(userId);
        int quantity = bo.getPrintQuantity() != null && bo.getPrintQuantity() > 0 ? bo.getPrintQuantity() : 1;
        PhotoPrintSku sku = resolveSku(bo.getPrintSkuId(), bo.getPrintSize());
        List<PhotoPrintAddon> addons = resolveAddons(bo.getAddonIds());
        PhotoPrintSetting setting = loadSetting();

        BigDecimal unitPrice = resolveUnitPrice(sku, vipActive);
        BigDecimal goodsAmount = unitPrice.multiply(new BigDecimal(quantity)).setScale(2, RoundingMode.HALF_UP);
        List<PhotoPrintQuoteLineVo> lines = new ArrayList<>();
        String skuDisplayName = resolveSkuDisplayName(sku);
        lines.add(buildLine("sku", skuDisplayName + " × " + quantity, quantity, unitPrice, goodsAmount));

        for (PhotoPrintAddon addon : addons) {
            BigDecimal addonUnit = resolveAddonUnitPrice(addon, vipActive);
            int addonQty = "order".equalsIgnoreCase(addon.getChargeType()) ? 1 : quantity;
            BigDecimal addonAmount = addonUnit.multiply(new BigDecimal(addonQty)).setScale(2, RoundingMode.HALF_UP);
            goodsAmount = goodsAmount.add(addonAmount);
            lines.add(buildLine("addon", addon.getAddonName(), addonQty, addonUnit, addonAmount));
        }

        BigDecimal shippingFee = resolveShippingFee(setting, goodsAmount);
        if (shippingFee.compareTo(ZERO) > 0) {
            lines.add(buildLine("shipping", "运费", 1, shippingFee, shippingFee));
        } else {
            lines.add(buildLine("shipping", "运费", 1, ZERO, ZERO));
        }

        BigDecimal totalAmount = goodsAmount.add(shippingFee).setScale(2, RoundingMode.HALF_UP);
        PhotoPrintQuoteVo vo = new PhotoPrintQuoteVo();
        vo.setPrintSkuId(sku.getId());
        vo.setPrintSize(sku.getPrintSize());
        vo.setSkuName(resolveSkuDisplayName(sku));
        vo.setPrintQuantity(quantity);
        vo.setAddonIds(addons.stream().map(PhotoPrintAddon::getId).collect(Collectors.toList()));
        vo.setLines(lines);
        vo.setGoodsAmount(goodsAmount.setScale(2, RoundingMode.HALF_UP));
        vo.setShippingFee(shippingFee);
        vo.setTotalAmount(totalAmount);
        vo.setVipActive(vipActive);
        vo.setIncludeSave(Objects.equals(setting.getIncludeSave(), 1));
        vo.setPromoText(setting.getPromoText());
        vo.setPrintSpecRemark(buildPrintSpecRemark(sku, quantity, addons, setting));
        return vo;
    }

    @Override
    public PhotoPrintQuoteVo quoteBatch(Long userId, PrintBatchQuoteBo bo) {
        if (bo.getItems() == null || bo.getItems().isEmpty()) {
            throw new BizException("冲印明细不能为空");
        }
        boolean vipActive = isVipActive(userId);
        PhotoPrintSetting setting = loadSetting();
        List<PhotoPrintQuoteLineVo> lines = new ArrayList<>();
        BigDecimal goodsAmount = ZERO;

        int index = 0;
        for (PrintBatchItemBo item : bo.getItems()) {
            index++;
            int quantity = item.getPrintQuantity() != null && item.getPrintQuantity() > 0 ? item.getPrintQuantity() : 1;
            PhotoPrintSku sku = resolveSku(item.getPrintSkuId(), item.getPrintSize());
            List<PhotoPrintAddon> addons = resolveAddons(item.getAddonIds());
            BigDecimal unitPrice = resolveUnitPrice(sku, vipActive);
            BigDecimal itemGoods = unitPrice.multiply(new BigDecimal(quantity)).setScale(2, RoundingMode.HALF_UP);
            goodsAmount = goodsAmount.add(itemGoods);

            String prefix = bo.getItems().size() > 1 ? "照片" + index + " · " : "";
            lines.add(buildLine("sku", prefix + resolveSkuDisplayName(sku) + " × " + quantity, quantity, unitPrice, itemGoods));

            for (PhotoPrintAddon addon : addons) {
                BigDecimal addonUnit = resolveAddonUnitPrice(addon, vipActive);
                int addonQty = "order".equalsIgnoreCase(addon.getChargeType()) ? 1 : quantity;
                BigDecimal addonAmount = addonUnit.multiply(new BigDecimal(addonQty)).setScale(2, RoundingMode.HALF_UP);
                goodsAmount = goodsAmount.add(addonAmount);
                lines.add(buildLine("addon", prefix + addon.getAddonName(), addonQty, addonUnit, addonAmount));
            }
        }

        BigDecimal shippingFee = resolveShippingFee(setting, goodsAmount);
        if (shippingFee.compareTo(ZERO) > 0) {
            lines.add(buildLine("shipping", "运费（合并订单仅收一次）", 1, shippingFee, shippingFee));
        } else {
            lines.add(buildLine("shipping", "运费", 1, ZERO, ZERO));
        }

        BigDecimal totalAmount = goodsAmount.add(shippingFee).setScale(2, RoundingMode.HALF_UP);
        PrintBatchItemBo first = bo.getItems().get(0);
        PhotoPrintSku firstSku = resolveSku(first.getPrintSkuId(), first.getPrintSize());
        List<PhotoPrintAddon> firstAddons = resolveAddons(first.getAddonIds());

        PhotoPrintQuoteVo vo = new PhotoPrintQuoteVo();
        vo.setPrintSkuId(firstSku.getId());
        vo.setPrintSize(firstSku.getPrintSize());
        vo.setSkuName(resolveSkuDisplayName(firstSku));
        vo.setPrintQuantity(bo.getItems().size());
        vo.setAddonIds(firstAddons.stream().map(PhotoPrintAddon::getId).collect(Collectors.toList()));
        vo.setLines(lines);
        vo.setGoodsAmount(goodsAmount.setScale(2, RoundingMode.HALF_UP));
        vo.setShippingFee(shippingFee);
        vo.setTotalAmount(totalAmount);
        vo.setVipActive(vipActive);
        vo.setIncludeSave(Objects.equals(setting.getIncludeSave(), 1));
        vo.setPromoText(setting.getPromoText());
        vo.setPrintSpecRemark(buildBatchPrintSpecRemark(bo.getItems().size(), firstSku,
                first.getPrintQuantity() != null ? first.getPrintQuantity() : 1, firstAddons, setting));
        return vo;
    }

    private String buildBatchPrintSpecRemark(int itemCount, PhotoPrintSku sku, int quantity,
                                             List<PhotoPrintAddon> addons, PhotoPrintSetting setting) {
        String base = buildPrintSpecRemark(sku, quantity, addons, setting);
        return "batch:" + itemCount + "|" + base;
    }

    @Override
    public IPage<PhotoPrintSizeVo> sizePage(PhotoServiceProductPageBo bo) {
        Page<PhotoPrintSize> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoPrintSize> wrapper = new LambdaQueryWrapper<PhotoPrintSize>()
                .like(StringUtils.isNotBlank(bo.getServiceName()), PhotoPrintSize::getSizeName, bo.getServiceName())
                .eq(bo.getStatus() != null, PhotoPrintSize::getStatus, bo.getStatus())
                .orderByAsc(PhotoPrintSize::getSort);
        IPage<PhotoPrintSize> dataPage = photoPrintSizeService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream()
                .map(this::toSizeVo)
                .collect(Collectors.toList()));
    }

    @Override
    public PhotoPrintSizeVo sizeInfo(Long id) {
        PhotoPrintSize entity = photoPrintSizeService.getById(id);
        if (entity == null) {
            throw new BizException("冲印尺寸不存在");
        }
        return toSizeVo(entity);
    }

    @Override
    public void saveSize(PhotoPrintSizeSaveBo bo) {
        assertSizeUnique(bo.getSizeCode(), bo.getSizeName(), null);
        PhotoPrintSize entity = new PhotoPrintSize();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        photoPrintSizeService.save(entity);
    }

    @Override
    public void updateSize(PhotoPrintSizeUpdateBo bo) {
        PhotoPrintSize existing = photoPrintSizeService.getById(bo.getId());
        if (existing == null) {
            throw new BizException("冲印尺寸不存在");
        }
        assertSizeUnique(bo.getSizeCode(), bo.getSizeName(), bo.getId());
        PhotoPrintSize entity = new PhotoPrintSize();
        BeanUtils.copyProperties(bo, entity);
        photoPrintSizeService.updateById(entity);
        syncSkuSizeText(bo.getId(), bo.getSizeName());
    }

    @Override
    public void deleteSize(Long id) {
        assertNoSkuUsingSize(id);
        photoPrintSizeService.removeById(id);
    }

    @Override
    public IPage<PhotoPrintPaperVo> paperPage(PhotoServiceProductPageBo bo) {
        Page<PhotoPrintPaper> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoPrintPaper> wrapper = new LambdaQueryWrapper<PhotoPrintPaper>()
                .like(StringUtils.isNotBlank(bo.getServiceName()), PhotoPrintPaper::getPaperName, bo.getServiceName())
                .eq(bo.getStatus() != null, PhotoPrintPaper::getStatus, bo.getStatus())
                .orderByAsc(PhotoPrintPaper::getSort);
        IPage<PhotoPrintPaper> dataPage = photoPrintPaperService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream()
                .map(this::toPaperVo)
                .collect(Collectors.toList()));
    }

    @Override
    public PhotoPrintPaperVo paperInfo(Long id) {
        PhotoPrintPaper entity = photoPrintPaperService.getById(id);
        if (entity == null) {
            throw new BizException("冲印相纸类型不存在");
        }
        return toPaperVo(entity);
    }

    @Override
    public void savePaper(PhotoPrintPaperSaveBo bo) {
        assertPaperUnique(bo.getPaperCode(), bo.getPaperName(), null);
        PhotoPrintPaper entity = new PhotoPrintPaper();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        photoPrintPaperService.save(entity);
    }

    @Override
    public void updatePaper(PhotoPrintPaperUpdateBo bo) {
        PhotoPrintPaper existing = photoPrintPaperService.getById(bo.getId());
        if (existing == null) {
            throw new BizException("冲印相纸类型不存在");
        }
        assertPaperUnique(bo.getPaperCode(), bo.getPaperName(), bo.getId());
        PhotoPrintPaper entity = new PhotoPrintPaper();
        BeanUtils.copyProperties(bo, entity);
        photoPrintPaperService.updateById(entity);
        syncSkuPaperText(bo.getId(), bo.getPaperName());
    }

    @Override
    public void deletePaper(Long id) {
        assertNoSkuUsingPaper(id);
        photoPrintPaperService.removeById(id);
    }

    @Override
    public IPage<PhotoPrintSkuVo> skuPage(PhotoServiceProductPageBo bo) {
        Page<PhotoPrintSku> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoPrintSku> wrapper = new LambdaQueryWrapper<PhotoPrintSku>()
                .like(StringUtils.isNotBlank(bo.getServiceName()), PhotoPrintSku::getSkuName, bo.getServiceName())
                .eq(bo.getStatus() != null, PhotoPrintSku::getStatus, bo.getStatus())
                .orderByAsc(PhotoPrintSku::getSort);
        IPage<PhotoPrintSku> dataPage = photoPrintSkuService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream()
                .map(item -> toSkuVo(item, false))
                .collect(Collectors.toList()));
    }

    @Override
    public PhotoPrintSkuVo skuInfo(Long id) {
        PhotoPrintSku entity = photoPrintSkuService.getById(id);
        if (entity == null) {
            throw new BizException("冲印规格不存在");
        }
        return toSkuVo(entity, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSku(PhotoPrintSkuSaveBo bo) {
        PhotoPrintSize size = requireActiveSize(bo.getPrintSizeId());
        PhotoPrintPaper paper = requireActivePaper(bo.getPaperTypeId());
        assertSkuComboUnique(bo.getPrintSizeId(), bo.getPaperTypeId(), null);
        PhotoPrintSku entity = buildSkuEntity(bo, size, paper, null);
        try {
            photoPrintSkuService.save(entity);
        } catch (DuplicateKeyException ex) {
            throw new BizException("该冲印规格已存在，请勿重复创建");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSku(PhotoPrintSkuUpdateBo bo) {
        PhotoPrintSku existing = photoPrintSkuService.getById(bo.getId());
        if (existing == null) {
            throw new BizException("冲印规格不存在");
        }
        PhotoPrintSize size = requireActiveSize(bo.getPrintSizeId());
        PhotoPrintPaper paper = requireActivePaper(bo.getPaperTypeId());
        assertSkuComboUnique(bo.getPrintSizeId(), bo.getPaperTypeId(), bo.getId());
        PhotoPrintSku entity = buildSkuEntity(bo, size, paper, bo.getId());
        entity.setId(bo.getId());
        try {
            photoPrintSkuService.updateById(entity);
        } catch (DuplicateKeyException ex) {
            throw new BizException("该冲印规格已存在，请勿重复创建");
        }
    }

    @Override
    public void deleteSku(Long id) {
        photoPrintSkuService.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PhotoPrintSkuGenerateVo generateAllSkus() {
        List<PhotoPrintSize> sizes = photoPrintSizeService.list(new LambdaQueryWrapper<PhotoPrintSize>()
                .orderByAsc(PhotoPrintSize::getSort)
                .orderByAsc(PhotoPrintSize::getId));
        List<PhotoPrintPaper> papers = photoPrintPaperService.list(new LambdaQueryWrapper<PhotoPrintPaper>()
                .orderByAsc(PhotoPrintPaper::getSort)
                .orderByAsc(PhotoPrintPaper::getId));
        if (sizes.isEmpty() || papers.isEmpty()) {
            throw new BizException("请先配置冲印尺寸和相纸类型");
        }

        Set<String> existingCombos = photoPrintSkuService.list(new LambdaQueryWrapper<PhotoPrintSku>()
                        .select(PhotoPrintSku::getPrintSizeId, PhotoPrintSku::getPaperTypeId))
                .stream()
                .map(item -> comboKey(item.getPrintSizeId(), item.getPaperTypeId()))
                .collect(Collectors.toCollection(HashSet::new));

        int createdCount = 0;
        int skippedCount = 0;
        for (PhotoPrintSize size : sizes) {
            for (PhotoPrintPaper paper : papers) {
                String comboKey = comboKey(size.getId(), paper.getId());
                if (existingCombos.contains(comboKey)) {
                    skippedCount++;
                    continue;
                }
                PhotoPrintSkuSaveBo bo = new PhotoPrintSkuSaveBo();
                bo.setPrintSizeId(size.getId());
                bo.setPaperTypeId(paper.getId());
                bo.setPrice(DEFAULT_SKU_PRICE);
                bo.setStatus(1);
                bo.setSort(resolveSkuSort(size, paper));
                PhotoPrintSku entity = buildSkuEntity(bo, size, paper, null);
                photoPrintSkuService.save(entity);
                existingCombos.add(comboKey);
                createdCount++;
            }
        }

        PhotoPrintSkuGenerateVo vo = new PhotoPrintSkuGenerateVo();
        vo.setCreatedCount(createdCount);
        vo.setSkippedCount(skippedCount);
        vo.setTotalCount(sizes.size() * papers.size());
        return vo;
    }

    @Override
    public IPage<PhotoPrintAddonVo> addonPage(PhotoServiceProductPageBo bo) {
        Page<PhotoPrintAddon> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoPrintAddon> wrapper = new LambdaQueryWrapper<PhotoPrintAddon>()
                .like(StringUtils.isNotBlank(bo.getServiceName()), PhotoPrintAddon::getAddonName, bo.getServiceName())
                .eq(bo.getStatus() != null, PhotoPrintAddon::getStatus, bo.getStatus())
                .orderByAsc(PhotoPrintAddon::getSort);
        IPage<PhotoPrintAddon> dataPage = photoPrintAddonService.page(page, wrapper);
        return PageUtil.copyPage(dataPage, dataPage.getRecords().stream()
                .map(item -> toAddonVo(item, false))
                .collect(Collectors.toList()));
    }

    @Override
    public PhotoPrintAddonVo addonInfo(Long id) {
        PhotoPrintAddon entity = photoPrintAddonService.getById(id);
        if (entity == null) {
            throw new BizException("冲印增值项不存在");
        }
        return toAddonVo(entity, false);
    }

    @Override
    public void saveAddon(PhotoPrintAddonSaveBo bo) {
        PhotoPrintAddon entity = new PhotoPrintAddon();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (StringUtils.isBlank(entity.getChargeType())) {
            entity.setChargeType("quantity");
        }
        photoPrintAddonService.save(entity);
    }

    @Override
    public void updateAddon(PhotoPrintAddonUpdateBo bo) {
        PhotoPrintAddon existing = photoPrintAddonService.getById(bo.getId());
        if (existing == null) {
            throw new BizException("冲印增值项不存在");
        }
        PhotoPrintAddon entity = new PhotoPrintAddon();
        BeanUtils.copyProperties(bo, entity);
        photoPrintAddonService.updateById(entity);
    }

    @Override
    public void deleteAddon(Long id) {
        photoPrintAddonService.removeById(id);
    }

    @Override
    public PhotoPrintSettingVo getSetting() {
        return toSettingVo(loadSetting());
    }

    @Override
    public void saveSetting(PhotoPrintSettingSaveBo bo) {
        PhotoPrintSetting setting = loadSetting();
        if (bo.getShippingFee() != null) {
            setting.setShippingFee(bo.getShippingFee());
        }
        if (bo.getFreeShippingAmount() != null) {
            setting.setFreeShippingAmount(bo.getFreeShippingAmount());
        }
        if (bo.getIncludeSave() != null) {
            setting.setIncludeSave(bo.getIncludeSave());
        }
        if (bo.getPromoText() != null) {
            setting.setPromoText(bo.getPromoText());
        }
        photoPrintSettingService.updateById(setting);
    }

    public String buildPrintSpecRemark(PhotoPrintSku sku, int quantity, List<PhotoPrintAddon> addons, PhotoPrintSetting setting) {
        StringBuilder sb = new StringBuilder("冲印规格:")
                .append(sku.getPrintSize());
        if (StringUtils.isNotBlank(sku.getPaperType())) {
            sb.append("|paper:").append(sku.getPaperType());
        }
        sb.append("×").append(quantity)
                .append("|skuId:")
                .append(sku.getId());
        if (addons != null && !addons.isEmpty()) {
            sb.append("|addons:")
                    .append(addons.stream().map(item -> String.valueOf(item.getId())).collect(Collectors.joining(",")));
        }
        if (setting != null && Objects.equals(setting.getIncludeSave(), 1)) {
            sb.append("|含数字保存");
        }
        return sb.toString();
    }

    private PhotoPrintSku resolveSku(Long skuId, String printSize) {
        PhotoPrintSku sku = null;
        if (skuId != null) {
            sku = photoPrintSkuService.getById(skuId);
        }
        if (sku == null && StringUtils.isNotBlank(printSize)) {
            sku = photoPrintSkuService.getOne(new LambdaQueryWrapper<PhotoPrintSku>()
                    .eq(PhotoPrintSku::getPrintSize, printSize.trim())
                    .eq(PhotoPrintSku::getStatus, 1)
                    .orderByAsc(PhotoPrintSku::getSort)
                    .last("limit 1"));
        }
        if (sku == null) {
            sku = photoPrintSkuService.getOne(new LambdaQueryWrapper<PhotoPrintSku>()
                    .eq(PhotoPrintSku::getStatus, 1)
                    .orderByAsc(PhotoPrintSku::getSort)
                    .last("limit 1"));
        }
        if (sku == null) {
            throw new BizException("暂无可用的冲印规格，请联系管理员配置");
        }
        if (!Objects.equals(sku.getStatus(), 1)) {
            throw new BizException("所选冲印规格已下架");
        }
        return sku;
    }

    private List<PhotoPrintAddon> resolveAddons(List<Long> addonIds) {
        if (addonIds == null || addonIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<PhotoPrintAddon> addons = photoPrintAddonService.list(new LambdaQueryWrapper<PhotoPrintAddon>()
                .in(PhotoPrintAddon::getId, addonIds)
                .eq(PhotoPrintAddon::getStatus, 1)
                .orderByAsc(PhotoPrintAddon::getSort));
        if (addons.size() != addonIds.stream().distinct().count()) {
            throw new BizException("所选增值项无效或已下架");
        }
        return addons;
    }

    private List<PhotoPrintSku> listActiveSkus() {
        return photoPrintSkuService.list(new LambdaQueryWrapper<PhotoPrintSku>()
                .eq(PhotoPrintSku::getStatus, 1)
                .orderByAsc(PhotoPrintSku::getSort));
    }

    private List<PhotoPrintSize> listActiveSizes() {
        return photoPrintSizeService.list(new LambdaQueryWrapper<PhotoPrintSize>()
                .eq(PhotoPrintSize::getStatus, 1)
                .orderByAsc(PhotoPrintSize::getSort));
    }

    private List<PhotoPrintPaper> listActivePapers() {
        return photoPrintPaperService.list(new LambdaQueryWrapper<PhotoPrintPaper>()
                .eq(PhotoPrintPaper::getStatus, 1)
                .orderByAsc(PhotoPrintPaper::getSort));
    }

    private List<PhotoPrintAddon> listActiveAddons() {
        return photoPrintAddonService.list(new LambdaQueryWrapper<PhotoPrintAddon>()
                .eq(PhotoPrintAddon::getStatus, 1)
                .orderByAsc(PhotoPrintAddon::getSort));
    }

    private PhotoPrintSetting loadSetting() {
        PhotoPrintSetting setting = photoPrintSettingService.getById(1L);
        if (setting != null) {
            return setting;
        }
        setting = new PhotoPrintSetting();
        setting.setId(1L);
        setting.setShippingFee(ZERO);
        setting.setFreeShippingAmount(ZERO);
        setting.setIncludeSave(1);
        setting.setPromoText("冲印即赠高清数字保存");
        photoPrintSettingService.save(setting);
        return setting;
    }

    private BigDecimal resolveShippingFee(PhotoPrintSetting setting, BigDecimal goodsAmount) {
        if (setting == null) {
            return ZERO;
        }
        BigDecimal shippingFee = setting.getShippingFee() != null ? setting.getShippingFee() : ZERO;
        BigDecimal freeAmount = setting.getFreeShippingAmount() != null ? setting.getFreeShippingAmount() : ZERO;
        if (freeAmount.compareTo(ZERO) > 0 && goodsAmount.compareTo(freeAmount) >= 0) {
            return ZERO;
        }
        return shippingFee.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveUnitPrice(PhotoPrintSku sku, boolean vipActive) {
        if (vipActive && sku.getVipPrice() != null && sku.getVipPrice().compareTo(ZERO) >= 0) {
            return sku.getVipPrice().setScale(2, RoundingMode.HALF_UP);
        }
        return sku.getPrice() != null ? sku.getPrice().setScale(2, RoundingMode.HALF_UP) : ZERO;
    }

    private BigDecimal resolveAddonUnitPrice(PhotoPrintAddon addon, boolean vipActive) {
        if (vipActive && addon.getVipPrice() != null && addon.getVipPrice().compareTo(ZERO) >= 0) {
            return addon.getVipPrice().setScale(2, RoundingMode.HALF_UP);
        }
        return addon.getPrice() != null ? addon.getPrice().setScale(2, RoundingMode.HALF_UP) : ZERO;
    }

    private PhotoPrintQuoteLineVo buildLine(String type, String name, int quantity, BigDecimal unitPrice, BigDecimal amount) {
        PhotoPrintQuoteLineVo line = new PhotoPrintQuoteLineVo();
        line.setItemType(type);
        line.setItemName(name);
        line.setQuantity(quantity);
        line.setUnitPrice(unitPrice);
        line.setAmount(amount);
        return line;
    }

    private PhotoPrintSkuVo toSkuVo(PhotoPrintSku entity, boolean vipActive) {
        PhotoPrintSkuVo vo = new PhotoPrintSkuVo();
        BeanUtils.copyProperties(entity, vo);
        vo.setSkuName(resolveSkuDisplayName(entity));
        vo.setDisplayPrice(resolveUnitPrice(entity, vipActive));
        return vo;
    }

    private PhotoPrintSizeVo toSizeVo(PhotoPrintSize entity) {
        PhotoPrintSizeVo vo = new PhotoPrintSizeVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private PhotoPrintPaperVo toPaperVo(PhotoPrintPaper entity) {
        PhotoPrintPaperVo vo = new PhotoPrintPaperVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private PhotoPrintSku buildSkuEntity(PhotoPrintSkuSaveBo bo, PhotoPrintSize size, PhotoPrintPaper paper, Long excludeId) {
        PhotoPrintSku entity = new PhotoPrintSku();
        BeanUtils.copyProperties(bo, entity);
        entity.setPrintSizeId(size.getId());
        entity.setPaperTypeId(paper.getId());
        entity.setPrintSize(size.getSizeName());
        entity.setPaperType(paper.getPaperName());
        if (StringUtils.isBlank(entity.getSkuCode())) {
            entity.setSkuCode(buildSkuCode(size, paper, excludeId));
        }
        if (StringUtils.isBlank(entity.getSkuName())) {
            entity.setSkuName(size.getSizeName() + paper.getPaperName() + "冲印");
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        return entity;
    }

    private PhotoPrintSize requireActiveSize(Long sizeId) {
        PhotoPrintSize size = photoPrintSizeService.getById(sizeId);
        if (size == null) {
            throw new BizException("所选冲印尺寸不存在");
        }
        if (!Objects.equals(size.getStatus(), 1)) {
            throw new BizException("所选冲印尺寸已禁用");
        }
        return size;
    }

    private PhotoPrintPaper requireActivePaper(Long paperId) {
        PhotoPrintPaper paper = photoPrintPaperService.getById(paperId);
        if (paper == null) {
            throw new BizException("所选相纸类型不存在");
        }
        if (!Objects.equals(paper.getStatus(), 1)) {
            throw new BizException("所选相纸类型已禁用");
        }
        return paper;
    }

    private String comboKey(Long printSizeId, Long paperTypeId) {
        return printSizeId + "_" + paperTypeId;
    }

    private int resolveSkuSort(PhotoPrintSize size, PhotoPrintPaper paper) {
        int sizeSort = size.getSort() != null ? size.getSort() : 0;
        int paperSort = paper.getSort() != null ? paper.getSort() : 0;
        return sizeSort * 1000 + paperSort;
    }

    private String buildSkuCode(PhotoPrintSize size, PhotoPrintPaper paper, Long excludeId) {
        String baseCode = size.getSizeCode() + "_" + paper.getPaperCode();
        if (!skuCodeExists(baseCode, excludeId)) {
            return baseCode;
        }
        String timestampCode = baseCode + "_" + System.currentTimeMillis();
        if (!skuCodeExists(timestampCode, excludeId)) {
            return timestampCode;
        }
        throw new BizException("无法生成唯一规格编码，请手动填写");
    }

    private boolean skuCodeExists(String skuCode, Long excludeId) {
        LambdaQueryWrapper<PhotoPrintSku> wrapper = new LambdaQueryWrapper<PhotoPrintSku>()
                .eq(PhotoPrintSku::getSkuCode, skuCode);
        if (excludeId != null) {
            wrapper.ne(PhotoPrintSku::getId, excludeId);
        }
        return photoPrintSkuService.count(wrapper) > 0;
    }

    private void assertSkuComboUnique(Long printSizeId, Long paperTypeId, Long excludeId) {
        LambdaQueryWrapper<PhotoPrintSku> wrapper = new LambdaQueryWrapper<PhotoPrintSku>()
                .eq(PhotoPrintSku::getPrintSizeId, printSizeId)
                .eq(PhotoPrintSku::getPaperTypeId, paperTypeId);
        if (excludeId != null) {
            wrapper.ne(PhotoPrintSku::getId, excludeId);
        }
        if (photoPrintSkuService.count(wrapper) > 0) {
            throw new BizException("该尺寸与相纸组合已存在，请勿重复创建");
        }
    }

    private void assertSizeUnique(String sizeCode, String sizeName, Long excludeId) {
        LambdaQueryWrapper<PhotoPrintSize> codeWrapper = new LambdaQueryWrapper<PhotoPrintSize>()
                .eq(PhotoPrintSize::getSizeCode, sizeCode);
        LambdaQueryWrapper<PhotoPrintSize> nameWrapper = new LambdaQueryWrapper<PhotoPrintSize>()
                .eq(PhotoPrintSize::getSizeName, sizeName);
        if (excludeId != null) {
            codeWrapper.ne(PhotoPrintSize::getId, excludeId);
            nameWrapper.ne(PhotoPrintSize::getId, excludeId);
        }
        if (photoPrintSizeService.count(codeWrapper) > 0) {
            throw new BizException("尺寸编码已存在");
        }
        if (photoPrintSizeService.count(nameWrapper) > 0) {
            throw new BizException("尺寸名称已存在");
        }
    }

    private void assertPaperUnique(String paperCode, String paperName, Long excludeId) {
        LambdaQueryWrapper<PhotoPrintPaper> codeWrapper = new LambdaQueryWrapper<PhotoPrintPaper>()
                .eq(PhotoPrintPaper::getPaperCode, paperCode);
        LambdaQueryWrapper<PhotoPrintPaper> nameWrapper = new LambdaQueryWrapper<PhotoPrintPaper>()
                .eq(PhotoPrintPaper::getPaperName, paperName);
        if (excludeId != null) {
            codeWrapper.ne(PhotoPrintPaper::getId, excludeId);
            nameWrapper.ne(PhotoPrintPaper::getId, excludeId);
        }
        if (photoPrintPaperService.count(codeWrapper) > 0) {
            throw new BizException("相纸编码已存在");
        }
        if (photoPrintPaperService.count(nameWrapper) > 0) {
            throw new BizException("相纸名称已存在");
        }
    }

    private void assertNoSkuUsingSize(Long sizeId) {
        if (photoPrintSkuService.count(new LambdaQueryWrapper<PhotoPrintSku>()
                .eq(PhotoPrintSku::getPrintSizeId, sizeId)) > 0) {
            throw new BizException("该尺寸已被冲印规格引用，无法删除");
        }
    }

    private void assertNoSkuUsingPaper(Long paperId) {
        if (photoPrintSkuService.count(new LambdaQueryWrapper<PhotoPrintSku>()
                .eq(PhotoPrintSku::getPaperTypeId, paperId)) > 0) {
            throw new BizException("该相纸类型已被冲印规格引用，无法删除");
        }
    }

    private void syncSkuSizeText(Long sizeId, String sizeName) {
        PhotoPrintSku update = new PhotoPrintSku();
        update.setPrintSize(sizeName);
        photoPrintSkuService.update(update, new LambdaQueryWrapper<PhotoPrintSku>()
                .eq(PhotoPrintSku::getPrintSizeId, sizeId));
    }

    private void syncSkuPaperText(Long paperId, String paperName) {
        PhotoPrintSku update = new PhotoPrintSku();
        update.setPaperType(paperName);
        photoPrintSkuService.update(update, new LambdaQueryWrapper<PhotoPrintSku>()
                .eq(PhotoPrintSku::getPaperTypeId, paperId));
    }

    private String resolveSkuDisplayName(PhotoPrintSku sku) {
        if (sku == null) {
            return "冲印规格";
        }
        String name = StringUtils.trimToEmpty(sku.getSkuName());
        String code = StringUtils.trimToEmpty(sku.getSkuCode());
        if (StringUtils.isNotBlank(name)
                && !name.matches("(?i)^sku\\d*$")
                && !name.equalsIgnoreCase(code)) {
            return name;
        }
        if (StringUtils.isNotBlank(sku.getPrintSize())) {
            return StringUtils.isNotBlank(sku.getPaperType())
                    ? sku.getPrintSize() + sku.getPaperType() + "冲印"
                    : sku.getPrintSize() + "标准冲印";
        }
        if (StringUtils.isNotBlank(name)) {
            return name;
        }
        return StringUtils.isNotBlank(code) ? code : "冲印规格";
    }

    private PhotoPrintAddonVo toAddonVo(PhotoPrintAddon entity, boolean vipActive) {
        PhotoPrintAddonVo vo = new PhotoPrintAddonVo();
        BeanUtils.copyProperties(entity, vo);
        vo.setDisplayPrice(resolveAddonUnitPrice(entity, vipActive));
        vo.setChargeTypeText("order".equalsIgnoreCase(entity.getChargeType()) ? "按单" : "按张");
        return vo;
    }

    private PhotoPrintSettingVo toSettingVo(PhotoPrintSetting entity) {
        PhotoPrintSettingVo vo = new PhotoPrintSettingVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private boolean isVipActive(Long userId) {
        if (userId == null) {
            return false;
        }
        UserEntity user = userService.getById(userId);
        if (user == null || !Objects.equals(user.getIsVip(), 1)) {
            return false;
        }
        return user.getVipExpireTime() == null || user.getVipExpireTime().isAfter(LocalDateTime.now());
    }

    private String formatMoney(BigDecimal amount) {
        return amount != null ? amount.setScale(2, RoundingMode.HALF_UP).toPlainString() : "0.00";
    }
}
