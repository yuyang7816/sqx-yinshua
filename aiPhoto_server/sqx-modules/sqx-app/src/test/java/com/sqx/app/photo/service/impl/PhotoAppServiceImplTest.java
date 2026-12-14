package com.sqx.app.photo.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.PhotoFeedbackPageBo;
import com.sqx.app.photo.domain.bo.PhotoFeedbackSubmitBo;
import com.sqx.app.photo.domain.bo.PhotoReviewSubmitBo;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.domain.vo.*;
import com.sqx.app.photo.enums.ReviewStatusEnum;
import com.sqx.common.core.exception.BizException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoAppServiceImplTest {

    @Mock
    private IPhotoServiceProductService photoServiceProductService;
    @Mock
    private IPhotoCaseDisplayService photoCaseDisplayService;
    @Mock
    private IPhotoContentConfigService photoContentConfigService;
    @Mock
    private IPhotoRepairRecordService photoRepairRecordService;
    @Mock
    private IPhotoOrderService photoOrderService;
    @Mock
    private IPhotoReviewService photoReviewService;
    @Mock
    private IPhotoFeedbackService photoFeedbackService;
    @Mock
    private IPhotoInviteRewardService photoInviteRewardService;
    @Mock
    private IPhotoInviteFriendService photoInviteFriendService;
    @Mock
    private IUserService userService;

    @InjectMocks
    private PhotoAppServiceImpl photoAppService;

    @Test
    void homeCases_shouldPrioritizeReviewCases() {
        PhotoCaseDisplay reviewCase = new PhotoCaseDisplay();
        reviewCase.setId(1L);
        reviewCase.setSourceType("review");
        reviewCase.setTitle("用户评价案例");
        reviewCase.setStatus(1);
        reviewCase.setSort(1);
        PhotoCaseDisplay libraryCase = new PhotoCaseDisplay();
        libraryCase.setId(2L);
        libraryCase.setSourceType("library");
        libraryCase.setTitle("默认案例");
        libraryCase.setStatus(1);
        libraryCase.setSort(1);
        when(photoCaseDisplayService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reviewCase))
                .thenReturn(Collections.singletonList(libraryCase));

        java.util.List<PhotoCaseVo> cases = photoAppService.homeCases();

        assertEquals(2, cases.size());
        assertEquals("用户评价案例", cases.get(0).getTitle());
    }

    @Test
    void submitReview_shouldSavePendingReview() {
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(10L);
        record.setUserId(1L);
        record.setServiceId(2L);
        record.setResultUrl("https://cdn.example.com/result.jpg");
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);

        PhotoReviewSubmitBo bo = new PhotoReviewSubmitBo();
        bo.setRepairRecordId(10L);
        bo.setReviewLevel("satisfied");
        bo.setContent("修复效果很好");
        photoAppService.submitReview(1L, bo);

        ArgumentCaptor<PhotoReview> captor = ArgumentCaptor.forClass(PhotoReview.class);
        verify(photoReviewService).save(captor.capture());
        assertEquals(ReviewStatusEnum.PENDING_REVIEW.getCode(), captor.getValue().getStatus());
        assertEquals(2L, captor.getValue().getServiceId());
    }

    @Test
    void submitReview_shouldRejectDuplicateReview() {
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(10L);
        record.setUserId(1L);
        record.setResultUrl("https://cdn.example.com/result.jpg");
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        when(photoReviewService.count(any(LambdaQueryWrapper.class))).thenReturn(1L);

        PhotoReviewSubmitBo bo = new PhotoReviewSubmitBo();
        bo.setRepairRecordId(10L);
        bo.setReviewLevel("satisfied");

        assertThrows(BizException.class, () -> photoAppService.submitReview(1L, bo));
    }

    @Test
    void inviteInfo_shouldApplyConfigFromContent() {
        PhotoInviteReward reward = new PhotoInviteReward();
        reward.setInviteCount(2);
        reward.setRewardTimes(1);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(reward);
        UserEntity user = new UserEntity();
        user.setInvitationCode("ABC123");
        when(userService.getById(1L)).thenReturn(user);
        when(photoInviteFriendService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        PhotoContentConfig config = new PhotoContentConfig();
        config.setContentJson(JSON.toJSONString(Collections.singletonMap("shareText", "自定义分享文案")));
        when(photoContentConfigService.getOne(any(LambdaQueryWrapper.class))).thenReturn(config);

        PhotoInviteVo vo = photoAppService.inviteInfo(1L);

        assertEquals("ABC123", vo.getInviteCode());
        assertEquals("自定义分享文案", vo.getShareText());
        assertFalse(vo.getInviteRules().isEmpty());
    }

    @Test
    void dashboard_shouldReturnVipStatus() {
        when(photoRepairRecordService.count(any(LambdaQueryWrapper.class))).thenReturn(3L);
        when(photoOrderService.count(any(LambdaQueryWrapper.class))).thenReturn(1L);
        PhotoInviteReward reward = new PhotoInviteReward();
        reward.setRewardTimes(2);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(reward);
        UserEntity user = new UserEntity();
        user.setIsVip(1);
        user.setVipExpireTime(LocalDateTime.now().plusDays(5));
        when(userService.getById(1L)).thenReturn(user);

        UserDashboardVo vo = photoAppService.dashboard(1L);

        assertTrue(vo.getVipActive());
        assertEquals("VIP会员", vo.getVipLevel());
        assertEquals(2, vo.getRewardTimes());
    }

    @Test
    void listServices_shouldReturnGuestDefaults() {
        PhotoServiceProduct product = new PhotoServiceProduct();
        product.setServiceName("修复");
        product.setStatus(1);
        product.setSort(1);
        when(photoServiceProductService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(product));

        PhotoServiceListVo vo = photoAppService.listServices(null);

        assertEquals(1, vo.getList().size());
        assertFalse(vo.getVipActive());
        assertFalse(vo.getFreeSaveAvailable());
    }

    @Test
    void listServices_shouldMarkFreeSaveForVipUser() {
        when(photoServiceProductService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(photoRepairRecordService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(photoOrderService.count(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        UserEntity user = new UserEntity();
        user.setIsVip(1);
        user.setVipExpireTime(LocalDateTime.now().plusDays(3));
        when(userService.getById(1L)).thenReturn(user);

        PhotoServiceListVo vo = photoAppService.listServices(1L);

        assertTrue(vo.getVipActive());
        assertTrue(vo.getFreeSaveAvailable());
        assertTrue(vo.getSavePriceTip().contains("会员"));
    }

    @Test
    void homeConfig_shouldReturnFallbackWhenMissing() {
        when(photoContentConfigService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        Map<String, Object> config = photoAppService.homeConfig();

        assertEquals("新人首次修复 0 元", config.get("title"));
    }

    @Test
    void homeConfig_shouldParseContentJson() {
        PhotoContentConfig config = new PhotoContentConfig();
        config.setContentJson("{\"title\":\"首页标题\"}");
        when(photoContentConfigService.getOne(any(LambdaQueryWrapper.class))).thenReturn(config);

        assertEquals("首页标题", photoAppService.homeConfig().get("title"));
    }

    @Test
    void caseInfo_shouldLoadApprovedReview() {
        PhotoReview review = new PhotoReview();
        review.setId(5L);
        review.setStatus(ReviewStatusEnum.APPROVED.getCode());
        review.setContent("效果很好");
        review.setRepairRecordId(10L);
        when(photoReviewService.getById(5L)).thenReturn(review);
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setOriginUrl("before.jpg");
        record.setResultUrl("after.jpg");
        record.setTitle("老照片");
        when(photoRepairRecordService.getById(10L)).thenReturn(record);

        PhotoCaseVo vo = photoAppService.caseInfo(null, null, 5L);

        assertEquals("feedback", vo.getCaseType());
        assertEquals("before.jpg", vo.getBeforeImage());
    }

    @Test
    void caseInfo_shouldLoadByRecordId() {
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(10L);
        record.setTitle("修复记录");
        record.setOriginUrl("origin.jpg");
        record.setResultUrl("result.jpg");
        record.setServiceId(2L);
        when(photoRepairRecordService.getById(10L)).thenReturn(record);
        PhotoServiceProduct service = new PhotoServiceProduct();
        service.setServiceName("上色");
        when(photoServiceProductService.getById(2L)).thenReturn(service);

        PhotoCaseVo vo = photoAppService.caseInfo(null, 10L, null);

        assertEquals("上色", vo.getServiceTitle());
        assertEquals("result.jpg", vo.getAfterImage());
    }

    @Test
    void caseInfo_shouldThrowWhenCaseMissing() {
        when(photoCaseDisplayService.getById(99L)).thenReturn(null);
        assertThrows(BizException.class, () -> photoAppService.caseInfo(99L, null, null));
    }

    @Test
    void dashboard_shouldReturnGuestDefaults() {
        UserDashboardVo vo = photoAppService.dashboard(null);

        assertEquals(0, vo.getRepairedCount());
        assertFalse(vo.getVipActive());
        assertEquals("普通会员", vo.getVipLevel());
    }

    @Test
    void submitReview_shouldRejectUnauthorizedRecord() {
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(10L);
        record.setUserId(2L);
        record.setResultUrl("result.jpg");
        when(photoRepairRecordService.getById(10L)).thenReturn(record);

        PhotoReviewSubmitBo bo = new PhotoReviewSubmitBo();
        bo.setRepairRecordId(10L);
        bo.setReviewLevel("satisfied");

        assertThrows(BizException.class, () -> photoAppService.submitReview(1L, bo));
    }

    @Test
    void submitReview_shouldRejectWhenResultMissing() {
        PhotoRepairRecord record = new PhotoRepairRecord();
        record.setId(10L);
        record.setUserId(1L);
        when(photoRepairRecordService.getById(10L)).thenReturn(record);

        PhotoReviewSubmitBo bo = new PhotoReviewSubmitBo();
        bo.setRepairRecordId(10L);
        bo.setReviewLevel("satisfied");

        assertThrows(BizException.class, () -> photoAppService.submitReview(1L, bo));
    }

    @Test
    void submitFeedback_shouldPersistPendingFeedback() {
        PhotoFeedbackSubmitBo bo = new PhotoFeedbackSubmitBo();
        bo.setFeedbackType("suggestion");
        bo.setContent("希望增加批量修复");
        bo.setContact("13800000000");

        photoAppService.submitFeedback(1L, bo);

        verify(photoFeedbackService).save(any(PhotoFeedback.class));
    }

    @Test
    void feedbackPage_shouldRejectGuest() {
        PhotoFeedbackPageBo bo = new PhotoFeedbackPageBo();
        assertThrows(BizException.class, () -> photoAppService.feedbackPage(null, bo));
    }

    @Test
    void getContent_shouldReturnEmptyWhenMissing() {
        when(photoContentConfigService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        assertTrue(photoAppService.getContent("about_us").isEmpty());
    }

    @Test
    void getContent_shouldWrapNonObjectJson() {
        PhotoContentConfig config = new PhotoContentConfig();
        config.setContentJson("\"plain text\"");
        when(photoContentConfigService.getOne(any(LambdaQueryWrapper.class))).thenReturn(config);

        Map<String, Object> content = photoAppService.getContent("notice");

        assertEquals("plain text", content.get("content"));
    }

    @Test
    void inviteInfo_shouldCreateRewardWhenMissing() {
        when(photoInviteRewardService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        UserEntity user = new UserEntity();
        user.setInvitationCode("NEW001");
        when(userService.getById(1L)).thenReturn(user);
        when(photoInviteFriendService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(photoContentConfigService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        PhotoInviteVo vo = photoAppService.inviteInfo(1L);

        verify(photoInviteRewardService).save(any(PhotoInviteReward.class));
        assertEquals("NEW001", vo.getInviteCode());
    }

    @Test
    void shareLog_shouldNoOp() {
        photoAppService.shareLog(1L);
    }
}
