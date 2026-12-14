package com.sqx.app.photo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.photo.domain.bo.PhotoFeedbackPageBo;
import com.sqx.app.photo.domain.bo.PhotoFeedbackSubmitBo;
import com.sqx.app.photo.domain.bo.PhotoReviewSubmitBo;
import com.sqx.app.photo.domain.entity.PhotoFeedback;
import com.sqx.app.photo.domain.vo.*;

import java.util.List;
import java.util.Map;

/**
 * 用户端聚合服务
 */
public interface PhotoAppService {

    PhotoServiceListVo listServices(Long userId);

    Map<String, Object> homeConfig();

    List<PhotoCaseVo> homeCases();

    PhotoCaseVo caseInfo(Long caseId, Long recordId, Long feedbackId);

    UserDashboardVo dashboard(Long userId);

    PhotoInviteVo inviteInfo(Long userId);

    void shareLog(Long userId);

    void submitReview(Long userId, PhotoReviewSubmitBo bo);

    void submitFeedback(Long userId, PhotoFeedbackSubmitBo bo);

    IPage<PhotoFeedback> feedbackPage(Long userId, PhotoFeedbackPageBo bo);

    Map<String, Object> getContent(String configCode);
}
