package com.sqx.app.photo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.entity.PhotoFeedback;
import com.sqx.app.photo.domain.vo.*;
import com.sqx.app.photo.service.PhotoAppService;
import com.sqx.app.photo.service.PhotoCsService;
import com.sqx.app.photo.service.PhotoLogisticsService;
import com.sqx.app.photo.service.PhotoOrderService;
import com.sqx.app.photo.service.PhotoNotifyService;
import com.sqx.app.photo.service.PhotoOrderRefundApplyService;
import com.sqx.app.photo.service.PhotoPrintService;
import com.sqx.app.photo.service.PhotoRepairService;
import com.sqx.app.photo.domain.vo.PhotoLogisticsVo;
import com.sqx.common.core.domain.Result;
import com.sqx.common.shiro.utils.UserContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 用户端-相册修复
 */
@Tag(name = "用户端-相册修复", description = "用户端-相册修复")
@RestController
@RequestMapping("/app/photo")
public class AppPhotoController {

    @Resource
    private PhotoAppService photoAppService;
    @Resource
    private PhotoRepairService photoRepairService;
    @Resource
    private PhotoOrderService photoOrderService;
    @Resource
    private PhotoLogisticsService photoLogisticsService;
    @Resource
    private PhotoCsService photoCsService;
    @Resource
    private PhotoPrintService photoPrintService;
    @Resource
    private PhotoNotifyService photoNotifyService;
    @Resource
    private PhotoOrderRefundApplyService photoOrderRefundApplyService;

    @Operation(summary = "服务列表")
    @PostMapping("service/list")
    public Result<PhotoServiceListVo> serviceList() {
        return Result.success(photoAppService.listServices(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "首页配置")
    @GetMapping("home/config")
    public Result<Map<String, Object>> homeConfig() {
        return Result.success(photoAppService.homeConfig());
    }

    @Operation(summary = "首页案例")
    @GetMapping("home/cases")
    public Result<List<PhotoCaseVo>> homeCases() {
        return Result.success(photoAppService.homeCases());
    }

    @Operation(summary = "案例详情")
    @GetMapping("case/info")
    public Result<PhotoCaseVo> caseInfo(@RequestParam(required = false) Long caseId,
                                        @RequestParam(required = false) Long recordId,
                                        @RequestParam(required = false) Long feedbackId) {
        return Result.success(photoAppService.caseInfo(caseId, recordId, feedbackId));
    }

    @Operation(summary = "创建修复任务")
    @Login
    @PostMapping("repair/createTask")
    public Result<RepairTaskVo> createTask(@RequestBody @Validated CreateRepairTaskBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        return Result.success(photoRepairService.createTask(userId, bo));
    }

    @Operation(summary = "查询修复任务状态")
    @Login
    @PostMapping("repair/taskStatus")
    public Result<RepairTaskVo> taskStatus(@RequestBody @Validated RepairTaskInfoBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        return Result.success(photoRepairService.getTaskStatus(userId, bo.getTaskId()));
    }

    @Operation(summary = "客户端转存修复结果到OSS")
    @Login
    @PostMapping("repair/persistResult")
    public Result<RepairTaskVo> persistResult(@RequestBody @Validated RepairPersistResultBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        photoRepairService.persistClientResult(userId, bo);
        return Result.success(photoRepairService.getTaskStatus(userId, bo.getTaskId()));
    }

    @Operation(summary = "修复记录分页")
    @Login
    @PostMapping("repair/recordPage")
    public Result<IPage<RepairRecordVo>> recordPage(@RequestBody @Validated RepairRecordPageBo bo) {
        return Result.success(photoRepairService.recordPage(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "修复记录详情")
    @PostMapping("repair/recordInfo")
    public Result<RepairRecordVo> recordInfo(@RequestBody @Validated RepairRecordInfoBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        return Result.success(photoRepairService.recordInfo(userId, bo.getId()));
    }

    @Operation(summary = "修复结果图片代理")
    @GetMapping("repair/resultImage")
    public void resultImage(@RequestParam Long recordId, HttpServletResponse response) throws IOException {
        photoRepairService.streamResultImage(recordId, response);
    }

    @Operation(summary = "保存原图资格校验")
    @Login
    @PostMapping("repair/saveOrigin")
    public Result<SaveOriginVo> saveOrigin(@RequestBody @Validated RepairRecordInfoBo bo) {
        return Result.success(photoRepairService.saveOrigin(UserContextHolder.getAppUserId(), bo.getId()));
    }

    @Operation(summary = "订单分页")
    @Login
    @PostMapping("order/page")
    public Result<IPage<PhotoOrderVo>> orderPage(@RequestBody @Validated PhotoOrderPageBo bo) {
        return Result.success(photoOrderService.page(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "会员开通记录分页")
    @Login
    @PostMapping("order/vipPage")
    public Result<IPage<PhotoOrderVo>> vipOrderPage(@RequestBody @Validated PhotoOrderPageBo bo) {
        return Result.success(photoOrderService.vipPage(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "订单详情")
    @Login
    @PostMapping("order/info")
    public Result<PhotoOrderVo> orderInfo(@RequestBody @Validated PhotoOrderInfoBo bo) {
        return Result.success(photoOrderService.info(UserContextHolder.getAppUserId(), bo.getId()));
    }

    @Operation(summary = "创建修复订单")
    @Login
    @PostMapping("order/createRepair")
    public Result<PhotoOrderVo> createRepairOrder(@RequestBody @Validated RepairRecordInfoBo bo) {
        return Result.success(photoOrderService.createRepairOrder(UserContextHolder.getAppUserId(), bo.getId()));
    }

    @Operation(summary = "创建冲印订单")
    @Login
    @PostMapping("order/createPrint")
    public Result<PhotoOrderVo> createPrintOrder(@RequestBody @Validated CreatePrintOrderBo bo) {
        return Result.success(photoOrderService.createPrintOrder(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "冲印可选项")
    @Login
    @GetMapping("print/options")
    public Result<PhotoPrintOptionsVo> printOptions() {
        return Result.success(photoPrintService.listOptions(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "冲印报价")
    @Login
    @PostMapping("print/quote")
    public Result<PhotoPrintQuoteVo> printQuote(@RequestBody @Validated PrintQuoteBo bo) {
        return Result.success(photoPrintService.quote(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "合并冲印报价")
    @Login
    @PostMapping("print/quoteBatch")
    public Result<PhotoPrintQuoteVo> printQuoteBatch(@RequestBody @Validated PrintBatchQuoteBo bo) {
        return Result.success(photoPrintService.quoteBatch(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "创建合并冲印订单")
    @Login
    @PostMapping("print/createBatchOrder")
    public Result<PhotoOrderVo> createBatchPrintOrder(@RequestBody @Validated CreateBatchPrintOrderBo bo) {
        return Result.success(photoOrderService.createBatchPrintOrder(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "创建会员订单")
    @Login
    @PostMapping("order/createVip")
    public Result<PhotoOrderVo> createVipOrder(@RequestBody @Validated CreateVipOrderBo bo) {
        return Result.success(photoOrderService.createVipOrder(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "订单支付")
    @Login
    @PostMapping("order/pay")
    public Result<PhotoOrderVo> pay(@RequestBody @Validated PhotoOrderPayBo bo) {
        return Result.success(photoOrderService.pay(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "冲印订单确认收货")
    @Login
    @PostMapping("order/confirmReceive")
    public Result<PhotoOrderVo> confirmReceive(@RequestBody @Validated PhotoOrderInfoBo bo) {
        return Result.success(photoOrderService.confirmReceive(UserContextHolder.getAppUserId(), bo.getId()));
    }

    @Operation(summary = "取消待支付订单")
    @Login
    @PostMapping("order/cancel")
    public Result<PhotoOrderVo> cancelOrder(@RequestBody @Validated PhotoOrderInfoBo bo) {
        return Result.success(photoOrderService.cancelOrder(UserContextHolder.getAppUserId(), bo.getId()));
    }

    @Operation(summary = "提交退款申请")
    @Login
    @PostMapping("order/refundApply")
    public Result<Void> refundApply(@RequestBody @Validated PhotoOrderRefundApplyBo bo) {
        photoOrderRefundApplyService.apply(UserContextHolder.getAppUserId(), bo);
        return Result.success();
    }

    @Operation(summary = "修改冲印订单收货地址")
    @Login
    @PostMapping("order/updateAddress")
    public Result<PhotoOrderVo> updateAddress(@RequestBody @Validated PhotoOrderUpdateAddressBo bo) {
        return Result.success(photoOrderService.updatePrintAddress(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "意见反馈历史")
    @Login
    @PostMapping("feedback/page")
    public Result<IPage<PhotoFeedback>> feedbackPage(@RequestBody @Validated PhotoFeedbackPageBo bo) {
        return Result.success(photoAppService.feedbackPage(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "查询冲印订单物流")
    @Login
    @PostMapping("order/logistics")
    public Result<PhotoLogisticsVo> logistics(@RequestBody @Validated PhotoOrderInfoBo bo) {
        return Result.success(photoLogisticsService.queryLogistics(UserContextHolder.getAppUserId(), bo.getId()));
    }

    @Operation(summary = "用户中心统计")
    @Login
    @GetMapping("user/dashboard")
    public Result<UserDashboardVo> dashboard() {
        return Result.success(photoAppService.dashboard(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "邀请信息")
    @Login
    @GetMapping("invite/info")
    public Result<PhotoInviteVo> inviteInfo() {
        return Result.success(photoAppService.inviteInfo(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "分享行为上报")
    @Login
    @PostMapping("invite/shareLog")
    public Result<Void> shareLog() {
        photoAppService.shareLog(UserContextHolder.getAppUserId());
        return Result.success();
    }

    @Operation(summary = "提交修复评价")
    @Login
    @PostMapping("review/submit")
    public Result<Void> submitReview(@RequestBody @Validated PhotoReviewSubmitBo bo) {
        photoAppService.submitReview(UserContextHolder.getAppUserId(), bo);
        return Result.success();
    }

    @Operation(summary = "提交意见反馈")
    @PostMapping("feedback/submit")
    public Result<Void> submitFeedback(@RequestBody @Validated PhotoFeedbackSubmitBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        photoAppService.submitFeedback(userId, bo);
        return Result.success();
    }

    @Operation(summary = "获取内容配置")
    @GetMapping("content/get")
    public Result<Map<String, Object>> getContent(@RequestParam String configCode) {
        return Result.success(photoAppService.getContent(configCode));
    }

    @Operation(summary = "获取或创建客服会话")
    @Login
    @PostMapping("cs/session/get")
    public Result<PhotoCsSessionVo> csSessionGet() {
        return Result.success(photoCsService.getOrCreateSession(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "客服会话列表")
    @Login
    @GetMapping("cs/session/list")
    public Result<List<PhotoCsSessionVo>> csSessionList() {
        return Result.success(photoCsService.listUserSessions(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "客服未读数")
    @Login
    @GetMapping("cs/unread/count")
    public Result<Integer> csUnreadCount() {
        return Result.success(photoCsService.getUserUnreadCount(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "客服消息分页")
    @Login
    @PostMapping("cs/message/page")
    public Result<IPage<PhotoCsMessageVo>> csMessagePage(@RequestBody @Validated PhotoCsMessagePageBo bo) {
        return Result.success(photoCsService.messagePage(UserContextHolder.getAppUserId(), false, bo));
    }

    @Operation(summary = "发送客服消息")
    @Login
    @PostMapping("cs/message/send")
    public Result<PhotoCsMessageVo> csMessageSend(@RequestBody @Validated PhotoCsMessageSendBo bo) {
        return Result.success(photoCsService.sendUserMessage(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "客服消息已读")
    @Login
    @PostMapping("cs/message/read")
    public Result<Void> csMessageRead(@RequestBody @Validated IdBo bo) {
        photoCsService.markRead(bo.getId(), UserContextHolder.getAppUserId(), false);
        return Result.success();
    }

    @Operation(summary = "消息提醒汇总")
    @Login
    @GetMapping("notify/unread/count")
    public Result<PhotoNotifySummaryVo> notifyUnreadCount() {
        return Result.success(photoNotifyService.unreadSummary(UserContextHolder.getAppUserId()));
    }

    @Operation(summary = "消息通知分页列表")
    @Login
    @PostMapping("notify/list")
    public Result<IPage<PhotoNoticeItemVo>> notifyList(@RequestBody @Validated PhotoNotifyPageBo bo) {
        return Result.success(photoNotifyService.pageNotices(UserContextHolder.getAppUserId(), bo));
    }

    @Operation(summary = "消息推送配置")
    @GetMapping("notify/config")
    public Result<PhotoNotifyConfigVo> notifyConfig() {
        return Result.success(photoNotifyService.getConfig());
    }

    @Operation(summary = "标记站内消息已读")
    @Login
    @PostMapping("notify/read")
    public Result<Void> notifyRead(@RequestBody @Validated PhotoNotifyReadBo bo) {
        photoNotifyService.markMessageRead(UserContextHolder.getAppUserId(), bo.getMessageId());
        return Result.success();
    }
}
