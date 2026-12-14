package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.*;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.domain.vo.PhotoAdminNotifyVo;
import com.sqx.app.photo.domain.vo.PhotoBusinessReportVo;
import com.sqx.app.photo.domain.vo.PhotoBusinessTrendVo;
import com.sqx.app.photo.domain.vo.PhotoCaseVo;
import com.sqx.app.photo.domain.vo.PhotoInviteManageVo;
import com.sqx.app.photo.domain.vo.PhotoOrderVo;
import com.sqx.app.photo.domain.vo.PhotoReviewVo;
import com.sqx.app.photo.domain.vo.PhotoServiceProductVo;
import com.sqx.app.photo.domain.vo.RepairRecordVo;
import com.sqx.app.photo.domain.vo.RepairTaskVo;

/**
 * 管理端业务服务
 */
public interface PhotoManageService {

    void saveService(PhotoServiceProductSaveBo bo);

    void updateService(PhotoServiceProductUpdateBo bo);

    void deleteService(Long id);

    IPage<PhotoServiceProductVo> servicePage(PhotoServiceProductPageBo bo);

    PhotoServiceProductVo serviceInfo(Long id);

    IPage<RepairTaskVo> taskPage(PhotoRepairTaskPageBo bo);

    RepairTaskVo taskInfo(Long id);

    IPage<RepairRecordVo> recordPage(RepairRecordPageBo bo);

    IPage<PhotoOrderVo> orderPage(PhotoOrderPageBo bo);

    IPage<PhotoOrderVo> vipOrderPage(PhotoOrderPageBo bo);

    PhotoOrderVo orderInfo(Long id);

    void completeOrder(Long id);

    void closeOrder(Long id);

    void updateOrderRemark(PhotoOrderRemarkBo bo);

    void shipPrintOrder(PhotoOrderShipBo bo);

    RepairRecordVo recordInfo(Long id);

    void retryTask(Long id);

    void markTaskSuccess(Long id);

    void markTaskFailed(PhotoTaskFailBo bo);

    IPage<PhotoReviewVo> reviewPage(PhotoReviewPageBo bo);

    void auditReview(PhotoReviewAuditBo bo);

    void deleteReview(Long id);

    IPage<PhotoFeedback> feedbackPage(PhotoFeedbackPageBo bo);

    void saveCase(PhotoCaseSaveBo bo);

    void deleteCase(Long id);

    IPage<PhotoCaseVo> casePage(PhotoServiceProductPageBo bo);

    void saveContent(PhotoContentSaveBo bo);

    void deleteContent(Long id);

    IPage<PhotoContentConfig> contentPage(PhotoServiceProductPageBo bo);

    PhotoContentConfig getContentByCode(String configCode);

    PhotoAdminNotifyVo notifyCounts();

    PhotoBusinessReportVo businessReport();

    PhotoBusinessTrendVo businessTrend(PhotoReportTrendQueryBo bo);

    IPage<PhotoInviteManageVo> inviteFriendPage(PhotoInviteFriendPageBo bo);

    void updatePrintMakingStatus(PhotoOrderPrintStatusBo bo);

    void refundOrder(PhotoOrderRefundBo bo);

    void processFeedback(PhotoFeedbackProcessBo bo);

    void batchUpdatePrintStatusByRecords(PhotoRecordBatchPrintBo bo);
}
