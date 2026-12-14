package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.vo.*;

/**
 * 冲印商品与报价服务
 */
public interface PhotoPrintService {

    PhotoPrintOptionsVo listOptions(Long userId);

    PhotoPrintQuoteVo quote(Long userId, PrintQuoteBo bo);

    PhotoPrintQuoteVo quoteBatch(Long userId, PrintBatchQuoteBo bo);

    IPage<PhotoPrintSizeVo> sizePage(PhotoServiceProductPageBo bo);

    PhotoPrintSizeVo sizeInfo(Long id);

    void saveSize(PhotoPrintSizeSaveBo bo);

    void updateSize(PhotoPrintSizeUpdateBo bo);

    void deleteSize(Long id);

    IPage<PhotoPrintPaperVo> paperPage(PhotoServiceProductPageBo bo);

    PhotoPrintPaperVo paperInfo(Long id);

    void savePaper(PhotoPrintPaperSaveBo bo);

    void updatePaper(PhotoPrintPaperUpdateBo bo);

    void deletePaper(Long id);

    IPage<PhotoPrintSkuVo> skuPage(PhotoServiceProductPageBo bo);

    PhotoPrintSkuVo skuInfo(Long id);

    void saveSku(PhotoPrintSkuSaveBo bo);

    void updateSku(PhotoPrintSkuUpdateBo bo);

    void deleteSku(Long id);

    PhotoPrintSkuGenerateVo generateAllSkus();

    IPage<PhotoPrintAddonVo> addonPage(PhotoServiceProductPageBo bo);

    PhotoPrintAddonVo addonInfo(Long id);

    void saveAddon(PhotoPrintAddonSaveBo bo);

    void updateAddon(PhotoPrintAddonUpdateBo bo);

    void deleteAddon(Long id);

    PhotoPrintSettingVo getSetting();

    void saveSetting(PhotoPrintSettingSaveBo bo);
}
