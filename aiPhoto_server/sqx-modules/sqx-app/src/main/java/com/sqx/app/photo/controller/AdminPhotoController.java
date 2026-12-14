package com.sqx.app.photo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.entity.PhotoContentConfig;
import com.sqx.app.photo.domain.entity.PhotoFeedback;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.vo.PhotoAdminNotifyVo;
import com.sqx.app.photo.domain.vo.PhotoCaseVo;
import com.sqx.app.photo.domain.vo.PhotoOrderRefundApplyVo;
import com.sqx.app.photo.domain.vo.PhotoOrderVo;
import com.sqx.app.photo.domain.vo.PhotoServiceProductVo;
import com.sqx.app.photo.domain.vo.PhotoReviewVo;
import com.sqx.app.photo.domain.vo.RepairRecordVo;
import com.sqx.app.photo.domain.vo.RepairTaskVo;
import com.sqx.app.photo.domain.vo.PhotoLogisticsVo;
import com.sqx.app.photo.domain.vo.PhotoBusinessReportVo;
import com.sqx.app.photo.domain.vo.PhotoBusinessTrendVo;
import com.sqx.app.photo.domain.vo.PhotoInviteManageVo;
import com.sqx.app.photo.domain.vo.PhotoCsMessageVo;
import com.sqx.app.photo.domain.vo.PhotoCsSessionVo;
import com.sqx.app.photo.service.PhotoLogisticsService;
import com.sqx.app.photo.service.PhotoCsService;
import com.sqx.app.photo.service.PhotoManageService;
import com.sqx.app.photo.service.PhotoOrderRefundApplyService;
import com.sqx.app.photo.service.PhotoPrintService;
import com.sqx.app.photo.domain.vo.PhotoPrintAddonVo;
import com.sqx.app.photo.domain.vo.PhotoPrintPaperVo;
import com.sqx.app.photo.domain.vo.PhotoPrintSettingVo;
import com.sqx.app.photo.domain.vo.PhotoPrintSizeVo;
import com.sqx.app.photo.domain.vo.PhotoPrintSkuVo;
import com.sqx.app.photo.domain.vo.PhotoPrintSkuGenerateVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 管理端-相册修复
 */
@Tag(name = "管理端-相册修复", description = "管理端-相册修复")
@RestController
@RequestMapping("/admin/photo")
public class AdminPhotoController {

    @Resource
    private PhotoManageService photoManageService;
    @Resource
    private PhotoLogisticsService photoLogisticsService;
    @Resource
    private PhotoCsService photoCsService;
    @Resource
    private PhotoPrintService photoPrintService;
    @Resource
    private PhotoOrderRefundApplyService photoOrderRefundApplyService;

    @Operation(summary = "服务项目分页")
    @PostMapping("service/page")
    public Result<IPage<PhotoServiceProductVo>> servicePage(@RequestBody @Validated PhotoServiceProductPageBo bo) {
        return Result.success(photoManageService.servicePage(bo));
    }

    @Operation(summary = "服务项目详情")
    @PostMapping("service/info")
    public Result<PhotoServiceProductVo> serviceInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoManageService.serviceInfo(bo.getId()));
    }

    @Operation(summary = "保存服务项目")
    @PostMapping("service/save")
    public Result<Void> saveService(@RequestBody @Validated PhotoServiceProductSaveBo bo) {
        photoManageService.saveService(bo);
        return Result.success();
    }

    @Operation(summary = "更新服务项目")
    @PostMapping("service/update")
    public Result<Void> updateService(@RequestBody @Validated PhotoServiceProductUpdateBo bo) {
        photoManageService.updateService(bo);
        return Result.success();
    }

    @Operation(summary = "删除服务项目")
    @PostMapping("service/delete")
    public Result<Void> deleteService(@RequestBody @Validated IdBo bo) {
        photoManageService.deleteService(bo.getId());
        return Result.success();
    }

    @Operation(summary = "修复任务分页")
    @PostMapping("task/page")
    public Result<IPage<RepairTaskVo>> taskPage(@RequestBody @Validated PhotoRepairTaskPageBo bo) {
        return Result.success(photoManageService.taskPage(bo));
    }

    @Operation(summary = "修复任务详情")
    @PostMapping("task/info")
    public Result<RepairTaskVo> taskInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoManageService.taskInfo(bo.getId()));
    }

    @Operation(summary = "修复记录分页")
    @PostMapping("record/page")
    public Result<IPage<RepairRecordVo>> recordPage(@RequestBody @Validated RepairRecordPageBo bo) {
        return Result.success(photoManageService.recordPage(bo));
    }

    @Operation(summary = "订单分页")
    @PostMapping("order/page")
    public Result<IPage<PhotoOrderVo>> orderPage(@RequestBody @Validated PhotoOrderPageBo bo) {
        return Result.success(photoManageService.orderPage(bo));
    }

    @Operation(summary = "会员订单分页")
    @PostMapping("order/vipPage")
    public Result<IPage<PhotoOrderVo>> vipOrderPage(@RequestBody @Validated PhotoOrderPageBo bo) {
        return Result.success(photoManageService.vipOrderPage(bo));
    }

    @Operation(summary = "订单详情")
    @PostMapping("order/info")
    public Result<PhotoOrderVo> orderInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoManageService.orderInfo(bo.getId()));
    }

    @Operation(summary = "订单完结")
    @PostMapping("order/complete")
    public Result<Void> completeOrder(@RequestBody @Validated IdBo bo) {
        photoManageService.completeOrder(bo.getId());
        return Result.success();
    }

    @Operation(summary = "关闭订单")
    @PostMapping("order/close")
    public Result<Void> closeOrder(@RequestBody @Validated IdBo bo) {
        photoManageService.closeOrder(bo.getId());
        return Result.success();
    }

    @Operation(summary = "更新订单备注")
    @PostMapping("order/remark")
    public Result<Void> updateOrderRemark(@RequestBody @Validated PhotoOrderRemarkBo bo) {
        photoManageService.updateOrderRemark(bo);
        return Result.success();
    }

    @Operation(summary = "冲印订单发货")
    @PostMapping("order/ship")
    public Result<Void> shipPrintOrder(@RequestBody @Validated PhotoOrderShipBo bo) {
        photoManageService.shipPrintOrder(bo);
        return Result.success();
    }

    @Operation(summary = "查询冲印订单物流")
    @PostMapping("order/logistics")
    public Result<PhotoLogisticsVo> orderLogistics(@RequestBody @Validated IdBo bo) {
        return Result.success(photoLogisticsService.queryLogistics(null, bo.getId()));
    }

    @Operation(summary = "修复记录详情")
    @PostMapping("record/info")
    public Result<RepairRecordVo> recordInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoManageService.recordInfo(bo.getId()));
    }

    @Operation(summary = "修复任务重试")
    @PostMapping("task/retry")
    public Result<Void> retryTask(@RequestBody @Validated IdBo bo) {
        photoManageService.retryTask(bo.getId());
        return Result.success();
    }

    @Operation(summary = "修复任务标记成功")
    @PostMapping("task/markSuccess")
    public Result<Void> markTaskSuccess(@RequestBody @Validated IdBo bo) {
        photoManageService.markTaskSuccess(bo.getId());
        return Result.success();
    }

    @Operation(summary = "修复任务标记失败")
    @PostMapping("task/markFailed")
    public Result<Void> markTaskFailed(@RequestBody @Validated PhotoTaskFailBo bo) {
        photoManageService.markTaskFailed(bo);
        return Result.success();
    }

    @Operation(summary = "评价分页")
    @PostMapping("review/page")
    public Result<IPage<PhotoReviewVo>> reviewPage(@RequestBody @Validated PhotoReviewPageBo bo) {
        return Result.success(photoManageService.reviewPage(bo));
    }

    @Operation(summary = "评价审核")
    @PostMapping("review/audit")
    public Result<Void> auditReview(@RequestBody @Validated PhotoReviewAuditBo bo) {
        photoManageService.auditReview(bo);
        return Result.success();
    }

    @Operation(summary = "删除评价")
    @PostMapping("review/delete")
    public Result<Void> deleteReview(@RequestBody @Validated IdBo bo) {
        photoManageService.deleteReview(bo.getId());
        return Result.success();
    }

    @Operation(summary = "反馈分页")
    @PostMapping("feedback/page")
    public Result<IPage<PhotoFeedback>> feedbackPage(@RequestBody @Validated PhotoFeedbackPageBo bo) {
        return Result.success(photoManageService.feedbackPage(bo));
    }

    @Operation(summary = "案例分页")
    @PostMapping("case/page")
    public Result<IPage<PhotoCaseVo>> casePage(@RequestBody @Validated PhotoServiceProductPageBo bo) {
        return Result.success(photoManageService.casePage(bo));
    }

    @Operation(summary = "保存案例")
    @PostMapping("case/save")
    public Result<Void> saveCase(@RequestBody @Validated PhotoCaseSaveBo bo) {
        photoManageService.saveCase(bo);
        return Result.success();
    }

    @Operation(summary = "删除案例")
    @PostMapping("case/delete")
    public Result<Void> deleteCase(@RequestBody @Validated IdBo bo) {
        photoManageService.deleteCase(bo.getId());
        return Result.success();
    }

    @Operation(summary = "内容配置分页")
    @PostMapping("content/page")
    public Result<IPage<PhotoContentConfig>> contentPage(@RequestBody @Validated PhotoServiceProductPageBo bo) {
        return Result.success(photoManageService.contentPage(bo));
    }

    @Operation(summary = "保存内容配置")
    @PostMapping("content/save")
    public Result<Void> saveContent(@RequestBody @Validated PhotoContentSaveBo bo) {
        photoManageService.saveContent(bo);
        return Result.success();
    }

    @Operation(summary = "删除内容配置")
    @PostMapping("content/delete")
    public Result<Void> deleteContent(@RequestBody @Validated IdBo bo) {
        photoManageService.deleteContent(bo.getId());
        return Result.success();
    }

    @Operation(summary = "按编码获取内容配置")
    @PostMapping("content/get")
    public Result<PhotoContentConfig> getContent(@RequestBody @Validated PhotoContentCodeBo bo) {
        return Result.success(photoManageService.getContentByCode(bo.getConfigCode()));
    }

    @Operation(summary = "客服会话分页")
    @PostMapping("cs/session/page")
    public Result<IPage<PhotoCsSessionVo>> csSessionPage(@RequestBody @Validated PhotoCsSessionPageBo bo) {
        return Result.success(photoCsService.adminSessionPage(bo));
    }

    @Operation(summary = "客服消息分页")
    @PostMapping("cs/message/page")
    public Result<IPage<PhotoCsMessageVo>> csMessagePage(@RequestBody @Validated PhotoCsMessagePageBo bo) {
        return Result.success(photoCsService.messagePage(null, true, bo));
    }

    @Operation(summary = "客服回复消息")
    @PostMapping("cs/message/send")
    public Result<PhotoCsMessageVo> csMessageSend(@RequestBody @Validated PhotoCsMessageSendBo bo) {
        return Result.success(photoCsService.sendAdminMessage(bo));
    }

    @Operation(summary = "客服消息已读")
    @PostMapping("cs/message/read")
    public Result<Void> csMessageRead(@RequestBody @Validated IdBo bo) {
        photoCsService.markRead(bo.getId(), null, true);
        return Result.success();
    }

    @Operation(summary = "管理端提醒数量")
    @PostMapping("notify/counts")
    public Result<PhotoAdminNotifyVo> notifyCounts() {
        return Result.success(photoManageService.notifyCounts());
    }

    @Operation(summary = "冲印规格分页")
    @PostMapping("print/sku/page")
    public Result<IPage<PhotoPrintSkuVo>> printSkuPage(@RequestBody @Validated PhotoServiceProductPageBo bo) {
        return Result.success(photoPrintService.skuPage(bo));
    }

    @Operation(summary = "冲印尺寸分页")
    @PostMapping("print/size/page")
    public Result<IPage<PhotoPrintSizeVo>> printSizePage(@RequestBody @Validated PhotoServiceProductPageBo bo) {
        return Result.success(photoPrintService.sizePage(bo));
    }

    @Operation(summary = "冲印尺寸详情")
    @PostMapping("print/size/info")
    public Result<PhotoPrintSizeVo> printSizeInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoPrintService.sizeInfo(bo.getId()));
    }

    @Operation(summary = "保存冲印尺寸")
    @PostMapping("print/size/save")
    public Result<Void> savePrintSize(@RequestBody @Validated PhotoPrintSizeSaveBo bo) {
        photoPrintService.saveSize(bo);
        return Result.success();
    }

    @Operation(summary = "更新冲印尺寸")
    @PostMapping("print/size/update")
    public Result<Void> updatePrintSize(@RequestBody @Validated PhotoPrintSizeUpdateBo bo) {
        photoPrintService.updateSize(bo);
        return Result.success();
    }

    @Operation(summary = "删除冲印尺寸")
    @PostMapping("print/size/delete")
    public Result<Void> deletePrintSize(@RequestBody @Validated IdBo bo) {
        photoPrintService.deleteSize(bo.getId());
        return Result.success();
    }

    @Operation(summary = "冲印相纸类型分页")
    @PostMapping("print/paper/page")
    public Result<IPage<PhotoPrintPaperVo>> printPaperPage(@RequestBody @Validated PhotoServiceProductPageBo bo) {
        return Result.success(photoPrintService.paperPage(bo));
    }

    @Operation(summary = "冲印相纸类型详情")
    @PostMapping("print/paper/info")
    public Result<PhotoPrintPaperVo> printPaperInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoPrintService.paperInfo(bo.getId()));
    }

    @Operation(summary = "保存冲印相纸类型")
    @PostMapping("print/paper/save")
    public Result<Void> savePrintPaper(@RequestBody @Validated PhotoPrintPaperSaveBo bo) {
        photoPrintService.savePaper(bo);
        return Result.success();
    }

    @Operation(summary = "更新冲印相纸类型")
    @PostMapping("print/paper/update")
    public Result<Void> updatePrintPaper(@RequestBody @Validated PhotoPrintPaperUpdateBo bo) {
        photoPrintService.updatePaper(bo);
        return Result.success();
    }

    @Operation(summary = "删除冲印相纸类型")
    @PostMapping("print/paper/delete")
    public Result<Void> deletePrintPaper(@RequestBody @Validated IdBo bo) {
        photoPrintService.deletePaper(bo.getId());
        return Result.success();
    }

    @Operation(summary = "冲印规格详情")
    @PostMapping("print/sku/info")
    public Result<PhotoPrintSkuVo> printSkuInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoPrintService.skuInfo(bo.getId()));
    }

    @Operation(summary = "保存冲印规格")
    @PostMapping("print/sku/save")
    public Result<Void> savePrintSku(@RequestBody @Validated PhotoPrintSkuSaveBo bo) {
        photoPrintService.saveSku(bo);
        return Result.success();
    }

    @Operation(summary = "更新冲印规格")
    @PostMapping("print/sku/update")
    public Result<Void> updatePrintSku(@RequestBody @Validated PhotoPrintSkuUpdateBo bo) {
        photoPrintService.updateSku(bo);
        return Result.success();
    }

    @Operation(summary = "删除冲印规格")
    @PostMapping("print/sku/delete")
    public Result<Void> deletePrintSku(@RequestBody @Validated IdBo bo) {
        photoPrintService.deleteSku(bo.getId());
        return Result.success();
    }

    @Operation(summary = "批量生成冲印规格")
    @PostMapping("print/sku/generateAll")
    public Result<PhotoPrintSkuGenerateVo> generateAllPrintSkus() {
        return Result.success(photoPrintService.generateAllSkus());
    }

    @Operation(summary = "冲印增值项分页")
    @PostMapping("print/addon/page")
    public Result<IPage<PhotoPrintAddonVo>> printAddonPage(@RequestBody @Validated PhotoServiceProductPageBo bo) {
        return Result.success(photoPrintService.addonPage(bo));
    }

    @Operation(summary = "冲印增值项详情")
    @PostMapping("print/addon/info")
    public Result<PhotoPrintAddonVo> printAddonInfo(@RequestBody @Validated IdBo bo) {
        return Result.success(photoPrintService.addonInfo(bo.getId()));
    }

    @Operation(summary = "保存冲印增值项")
    @PostMapping("print/addon/save")
    public Result<Void> savePrintAddon(@RequestBody @Validated PhotoPrintAddonSaveBo bo) {
        photoPrintService.saveAddon(bo);
        return Result.success();
    }

    @Operation(summary = "更新冲印增值项")
    @PostMapping("print/addon/update")
    public Result<Void> updatePrintAddon(@RequestBody @Validated PhotoPrintAddonUpdateBo bo) {
        photoPrintService.updateAddon(bo);
        return Result.success();
    }

    @Operation(summary = "删除冲印增值项")
    @PostMapping("print/addon/delete")
    public Result<Void> deletePrintAddon(@RequestBody @Validated IdBo bo) {
        photoPrintService.deleteAddon(bo.getId());
        return Result.success();
    }

    @Operation(summary = "冲印全局配置")
    @PostMapping("print/setting/info")
    public Result<PhotoPrintSettingVo> printSettingInfo() {
        return Result.success(photoPrintService.getSetting());
    }

    @Operation(summary = "保存冲印全局配置")
    @PostMapping("print/setting/save")
    public Result<Void> savePrintSetting(@RequestBody @Validated PhotoPrintSettingSaveBo bo) {
        photoPrintService.saveSetting(bo);
        return Result.success();
    }

    @Operation(summary = "业务报表")
    @PostMapping("report/business")
    public Result<PhotoBusinessReportVo> businessReport() {
        return Result.success(photoManageService.businessReport());
    }

    @Operation(summary = "业务趋势统计")
    @PostMapping("report/trend")
    public Result<PhotoBusinessTrendVo> businessTrend(@RequestBody(required = false) PhotoReportTrendQueryBo bo) {
        return Result.success(photoManageService.businessTrend(bo == null ? new PhotoReportTrendQueryBo() : bo));
    }

    @Operation(summary = "邀请记录分页")
    @PostMapping("invite/page")
    public Result<IPage<PhotoInviteManageVo>> invitePage(@RequestBody @Validated PhotoInviteFriendPageBo bo) {
        return Result.success(photoManageService.inviteFriendPage(bo));
    }

    @Operation(summary = "更新冲印制作状态")
    @PostMapping("order/printStatus")
    public Result<Void> updatePrintMakingStatus(@RequestBody @Validated PhotoOrderPrintStatusBo bo) {
        photoManageService.updatePrintMakingStatus(bo);
        return Result.success();
    }

    @Operation(summary = "订单退款")
    @PostMapping("order/refund")
    public Result<Void> refundOrder(@RequestBody @Validated PhotoOrderRefundBo bo) {
        photoManageService.refundOrder(bo);
        return Result.success();
    }

    @Operation(summary = "退款申请分页")
    @PostMapping("refundApply/page")
    public Result<IPage<PhotoOrderRefundApplyVo>> refundApplyPage(@RequestBody @Validated PhotoOrderRefundApplyPageBo bo) {
        return Result.success(photoOrderRefundApplyService.page(null, bo));
    }

    @Operation(summary = "退款申请审核")
    @PostMapping("refundApply/audit")
    public Result<Void> refundApplyAudit(@RequestBody @Validated PhotoOrderRefundApplyAuditBo bo) {
        photoOrderRefundApplyService.audit(bo);
        return Result.success();
    }

    @Operation(summary = "处理意见反馈")
    @PostMapping("feedback/process")
    public Result<Void> processFeedback(@RequestBody @Validated PhotoFeedbackProcessBo bo) {
        photoManageService.processFeedback(bo);
        return Result.success();
    }

    @Operation(summary = "修复记录批量更新冲印状态")
    @PostMapping("record/batchPrintStatus")
    public Result<Void> batchPrintStatus(@RequestBody @Validated PhotoRecordBatchPrintBo bo) {
        photoManageService.batchUpdatePrintStatusByRecords(bo);
        return Result.success();
    }
}
