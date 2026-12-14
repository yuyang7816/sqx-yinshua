package com.sqx.app.photo.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.photo.db.service.*;
import com.sqx.app.photo.domain.bo.PhotoFeedbackPageBo;
import com.sqx.app.photo.domain.bo.PhotoFeedbackSubmitBo;
import com.sqx.app.photo.domain.bo.PhotoReviewSubmitBo;
import com.sqx.app.photo.domain.entity.*;
import com.sqx.app.photo.domain.vo.*;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.enums.ReviewLevelEnum;
import com.sqx.app.photo.enums.ReviewStatusEnum;
import com.sqx.app.photo.service.PhotoAppService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户端聚合服务实现
 */
@Service
public class PhotoAppServiceImpl implements PhotoAppService {

    @Resource
    private IPhotoServiceProductService photoServiceProductService;
    @Resource
    private IPhotoCaseDisplayService photoCaseDisplayService;
    @Resource
    private IPhotoContentConfigService photoContentConfigService;
    @Resource
    private IPhotoRepairRecordService photoRepairRecordService;
    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private IPhotoReviewService photoReviewService;
    @Resource
    private IPhotoFeedbackService photoFeedbackService;
    @Resource
    private IPhotoInviteRewardService photoInviteRewardService;
    @Resource
    private IPhotoInviteFriendService photoInviteFriendService;
    @Resource
    private IUserService userService;

    @Override
    public PhotoServiceListVo listServices(Long userId) {
        List<PhotoServiceProduct> list = photoServiceProductService.list(new LambdaQueryWrapper<PhotoServiceProduct>()
                .eq(PhotoServiceProduct::getStatus, 1).orderByAsc(PhotoServiceProduct::getSort));
        PhotoServiceListVo result = new PhotoServiceListVo();
        result.setList(list.stream().map(this::toServiceVo).collect(Collectors.toList()));
        result.setRewardTimes(0);
        result.setVipActive(false);
        result.setFreeSaveAvailable(false);
        result.setSavePriceTip("修复后可预览效果，解锁高清原图需支付对应修复服务费用；会员或免费次数可用时不扣费");
        if (userId == null) {
            return result;
        }
        UserDashboardVo dashboard = dashboard(userId);
        int rewardTimes = dashboard.getRewardTimes() != null ? dashboard.getRewardTimes() : 0;
        boolean vipActive = Boolean.TRUE.equals(dashboard.getVipActive());
        result.setRewardTimes(rewardTimes);
        result.setVipActive(vipActive);
        result.setFreeSaveAvailable(vipActive || rewardTimes > 0);
        if (vipActive) {
            result.setSavePriceTip("当前账号已开通会员，解锁高清原图免费");
        } else if (rewardTimes > 0) {
            result.setSavePriceTip(String.format("当前剩余 %d 次免费解锁，可直接保存高清原图", rewardTimes));
        }
        return result;
    }

    @Override
    public Map<String, Object> homeConfig() {
        PhotoContentConfig config = getConfig("home_hero");
        if (config == null || StringUtils.isBlank(config.getContentJson())) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("eyebrow", "限时福利");
            fallback.put("title", "新人首次修复 0 元");
            fallback.put("desc", "AI 算法深度还原，留住珍贵记忆");
            return fallback;
        }
        return JSON.parseObject(config.getContentJson());
    }

    @Override
    public List<PhotoCaseVo> homeCases() {
        List<PhotoCaseDisplay> reviewCases = photoCaseDisplayService.list(new LambdaQueryWrapper<PhotoCaseDisplay>()
                .eq(PhotoCaseDisplay::getStatus, 1)
                .eq(PhotoCaseDisplay::getSourceType, "review")
                .orderByAsc(PhotoCaseDisplay::getSort)
                .orderByDesc(PhotoCaseDisplay::getCreateTime)
                .last("limit 10"));
        List<PhotoCaseDisplay> cases = new ArrayList<>(reviewCases);
        if (cases.size() < 10) {
            int remain = 10 - cases.size();
            List<Long> existingIds = cases.stream().map(PhotoCaseDisplay::getId).filter(Objects::nonNull).collect(Collectors.toList());
            LambdaQueryWrapper<PhotoCaseDisplay> libraryWrapper = new LambdaQueryWrapper<PhotoCaseDisplay>()
                    .eq(PhotoCaseDisplay::getStatus, 1)
                    .ne(PhotoCaseDisplay::getSourceType, "review")
                    .orderByAsc(PhotoCaseDisplay::getSort)
                    .orderByDesc(PhotoCaseDisplay::getCreateTime)
                    .last("limit " + remain);
            if (!existingIds.isEmpty()) {
                libraryWrapper.notIn(PhotoCaseDisplay::getId, existingIds);
            }
            cases.addAll(photoCaseDisplayService.list(libraryWrapper));
        }
        return cases.stream().map(this::caseToVo).collect(Collectors.toList());
    }

    @Override
    public PhotoCaseVo caseInfo(Long caseId, Long recordId, Long feedbackId) {
        if (feedbackId != null) {
            PhotoReview review = photoReviewService.getById(feedbackId);
            if (review != null && ReviewStatusEnum.APPROVED.getCode().equals(review.getStatus())) {
                return reviewToCase(review);
            }
        }
        if (recordId != null) {
            PhotoRepairRecord record = photoRepairRecordService.getById(recordId);
            if (record != null) {
                PhotoCaseVo vo = new PhotoCaseVo();
                vo.setRecordId(record.getId());
                vo.setCaseType("feedback");
                vo.setTitle(record.getTitle());
                vo.setBeforeImage(record.getOriginUrl());
                vo.setAfterImage(StringUtils.defaultIfBlank(record.getResultUrl(), record.getOriginUrl()));
                vo.setFilePath(record.getOriginUrl());
                vo.setResultFilePath(vo.getAfterImage());
                PhotoServiceProduct service = photoServiceProductService.getById(record.getServiceId());
                if (service != null) {
                    vo.setServiceTitle(service.getServiceName());
                    vo.setSubtitle(service.getServiceName());
                }
                return vo;
            }
        }
        PhotoCaseDisplay display = photoCaseDisplayService.getById(caseId);
        if (display == null) {
            throw new BizException("案例不存在");
        }
        return caseToVo(display);
    }

    @Override
    public UserDashboardVo dashboard(Long userId) {
        UserDashboardVo vo = new UserDashboardVo();
        if (userId == null) {
            vo.setRepairedCount(0);
            vo.setPendingPayCount(0);
            vo.setRewardTimes(0);
            vo.setSavedCount(0);
            vo.setPrintPendingCount(0);
            vo.setVipActive(false);
            vo.setVipLevel("普通会员");
            return vo;
        }
        vo.setRepairedCount((int) photoRepairRecordService.count(new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(PhotoRepairRecord::getUserId, userId)));
        vo.setPendingPayCount((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getUserId, userId)
                .eq(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.PENDING_PAY.getCode())));
        vo.setSavedCount((int) photoRepairRecordService.count(new LambdaQueryWrapper<PhotoRepairRecord>()
                .eq(PhotoRepairRecord::getUserId, userId).eq(PhotoRepairRecord::getSavedFlag, 1)));
        vo.setPrintPendingCount((int) photoOrderService.count(new LambdaQueryWrapper<PhotoOrder>()
                .eq(PhotoOrder::getUserId, userId)
                .eq(PhotoOrder::getOrderType, PhotoOrderTypeEnum.PRINT.getCode())
                .in(PhotoOrder::getOrderStatus, PhotoOrderStatusEnum.DOING.getCode(),
                        PhotoOrderStatusEnum.SHIPPED.getCode(), PhotoOrderStatusEnum.PAID.getCode())));
        PhotoInviteReward reward = photoInviteRewardService.getOne(new LambdaQueryWrapper<PhotoInviteReward>()
                .eq(PhotoInviteReward::getUserId, userId).last("limit 1"));
        vo.setRewardTimes(reward != null && reward.getRewardTimes() != null ? reward.getRewardTimes() : 0);
        UserEntity user = userService.getById(userId);
        boolean vipActive = user != null && Objects.equals(user.getIsVip(), 1)
                && (user.getVipExpireTime() == null || user.getVipExpireTime().isAfter(LocalDateTime.now()));
        vo.setVipActive(vipActive);
        vo.setVipLevel(vipActive ? "VIP会员" : "普通会员");
        if (user != null && user.getVipExpireTime() != null) {
            vo.setVipExpireTime(user.getVipExpireTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        return vo;
    }

    @Override
    public PhotoInviteVo inviteInfo(Long userId) {
        PhotoInviteReward reward = ensureInviteReward(userId);
        PhotoInviteVo vo = new PhotoInviteVo();
        vo.setCount(reward.getInviteCount());
        vo.setRewardTimes(reward.getRewardTimes());
        UserEntity user = userService.getById(userId);
        vo.setInviteCode(user != null ? user.getInvitationCode() : "");
        applyInviteConfig(vo);
        List<PhotoInviteFriend> friends = photoInviteFriendService.list(new LambdaQueryWrapper<PhotoInviteFriend>()
                .eq(PhotoInviteFriend::getInviterUserId, userId).orderByDesc(PhotoInviteFriend::getCreateTime));
        vo.setFriends(friends.stream().map(item -> {
            PhotoInviteFriendVo friendVo = new PhotoInviteFriendVo();
            BeanUtils.copyProperties(item, friendVo);
            friendVo.setInvitedAt(item.getCreateTime());
            return friendVo;
        }).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public void shareLog(Long userId) {
        // 分享行为仅用于前端展示，邀请奖励在被邀请人注册成功后发放
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReview(Long userId, PhotoReviewSubmitBo bo) {
        PhotoRepairRecord record = null;
        if (bo.getRepairRecordId() != null) {
            record = photoRepairRecordService.getById(bo.getRepairRecordId());
            if (record == null) {
                throw new BizException("修复记录不存在");
            }
            if (userId != null && record.getUserId() != null && !Objects.equals(record.getUserId(), userId)) {
                throw new BizException("无权评价该修复记录");
            }
            if (StringUtils.isBlank(record.getResultUrl())) {
                throw new BizException("修复结果尚未生成，暂不可评价");
            }
            long exists = photoReviewService.count(new LambdaQueryWrapper<PhotoReview>()
                    .eq(PhotoReview::getRepairRecordId, bo.getRepairRecordId()));
            if (exists > 0) {
                throw new BizException("该修复记录已评价");
            }
        }
        ReviewLevelEnum level = ReviewLevelEnum.fromCode(bo.getReviewLevel());
        PhotoReview review = new PhotoReview();
        review.setUserId(userId);
        review.setOrderId(bo.getOrderId());
        review.setRepairRecordId(bo.getRepairRecordId());
        review.setReviewLevel(level.getCode());
        review.setReviewLabel(level.getLabel());
        review.setContent(bo.getContent());
        review.setStatus(ReviewStatusEnum.PENDING_REVIEW.getCode());
        review.setRecommendFlag(0);
        if (record != null) {
            review.setServiceId(record.getServiceId());
        }
        photoReviewService.save(review);
    }

    @Override
    public void submitFeedback(Long userId, PhotoFeedbackSubmitBo bo) {
        PhotoFeedback feedback = new PhotoFeedback();
        feedback.setUserId(userId);
        feedback.setFeedbackType(bo.getFeedbackType());
        feedback.setContent(bo.getContent());
        feedback.setContact(bo.getContact());
        feedback.setStatus("pending");
        photoFeedbackService.save(feedback);
    }

    @Override
    public IPage<PhotoFeedback> feedbackPage(Long userId, PhotoFeedbackPageBo bo) {
        if (userId == null) {
            throw new BizException("请先登录");
        }
        Page<PhotoFeedback> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PhotoFeedback> wrapper = new LambdaQueryWrapper<PhotoFeedback>()
                .eq(PhotoFeedback::getUserId, userId)
                .eq(StringUtils.isNotBlank(bo.getStatus()), PhotoFeedback::getStatus, bo.getStatus())
                .orderByDesc(PhotoFeedback::getCreateTime);
        return photoFeedbackService.page(page, wrapper);
    }

    @Override
    public Map<String, Object> getContent(String configCode) {
        PhotoContentConfig config = getConfig(configCode);
        if (config == null || StringUtils.isBlank(config.getContentJson())) {
            return Collections.emptyMap();
        }
        Object parsed = JSON.parse(config.getContentJson());
        if (parsed instanceof JSONObject) {
            return ((JSONObject) parsed).getInnerMap();
        }
        Map<String, Object> map = new HashMap<>();
        map.put("content", parsed);
        return map;
    }

    private PhotoInviteReward ensureInviteReward(Long userId) {
        PhotoInviteReward reward = photoInviteRewardService.getOne(new LambdaQueryWrapper<PhotoInviteReward>()
                .eq(PhotoInviteReward::getUserId, userId).last("limit 1"));
        if (reward != null) {
            return reward;
        }
        reward = new PhotoInviteReward();
        reward.setUserId(userId);
        reward.setInviteCount(0);
        reward.setRewardTimes(0);
        reward.setTotalRewardTimes(0);
        photoInviteRewardService.save(reward);
        return reward;
    }

    private PhotoContentConfig getConfig(String code) {
        return photoContentConfigService.getOne(new LambdaQueryWrapper<PhotoContentConfig>()
                .eq(PhotoContentConfig::getConfigCode, code).eq(PhotoContentConfig::getStatus, 1).last("limit 1"));
    }

    private void applyInviteConfig(PhotoInviteVo vo) {
        vo.setShareText("我在用 AI 相册修复老照片，效果很棒，邀请你一起体验！");
        vo.setInviteRules(defaultInviteRules());
        PhotoContentConfig config = getConfig("invite_config");
        if (config == null || StringUtils.isBlank(config.getContentJson())) {
            return;
        }
        JSONObject json = JSON.parseObject(config.getContentJson());
        if (json == null) {
            return;
        }
        String shareText = json.getString("shareText");
        if (StringUtils.isNotBlank(shareText)) {
            vo.setShareText(shareText);
        }
        String posterUrl = StringUtils.defaultIfBlank(json.getString("posterUrl"), json.getString("invitePosterUrl"));
        if (StringUtils.isNotBlank(posterUrl)) {
            vo.setPosterUrl(posterUrl);
        }
        if (json.containsKey("inviteRules") && json.get("inviteRules") != null) {
            com.alibaba.fastjson.JSONArray inviteRulesArray = json.getJSONArray("inviteRules");
            if (inviteRulesArray != null && !inviteRulesArray.isEmpty()) {
                List<String> inviteRules = inviteRulesArray.toJavaList(String.class).stream()
                        .filter(StringUtils::isNotBlank)
                        .map(String::trim)
                        .collect(Collectors.toList());
                if (!inviteRules.isEmpty()) {
                    vo.setInviteRules(inviteRules);
                }
            }
        }
    }

    private List<String> defaultInviteRules() {
        List<String> rules = new ArrayList<>();
        rules.add("注册即赠送 1 次免费保存，可直接保存修复原图。");
        rules.add("好友需通过邀请链接注册，并填写链接中的邀请码，邀请才算成功。");
        rules.add("邀请成功后，您将获得 1 次免费提现保存权益。");
        rules.add("已邀请成功的好友会同步展示在邀请好友列表中。");
        return rules;
    }

    private PhotoServiceProductVo toServiceVo(PhotoServiceProduct item) {
        PhotoServiceProductVo vo = new PhotoServiceProductVo();
        BeanUtils.copyProperties(item, vo);
        vo.setTitle(item.getServiceName());
        vo.setDesc(item.getServiceDesc());
        vo.setBg(item.getBgColor());
        vo.setServicePrice(item.getPrice());
        vo.setSavePrice(item.getPrice());
        String priceText = StringUtils.defaultIfBlank(item.getPriceText(), formatPriceText(item.getPrice()));
        vo.setPriceText(priceText);
        vo.setSavePriceText(priceText);
        vo.setPriceTip("修复服务价格，保存原图需支付该费用；有免费保存次数或会员时不扣费");
        return vo;
    }

    private String formatPriceText(java.math.BigDecimal price) {
        if (price == null) {
            return "¥0";
        }
        return "¥" + price.stripTrailingZeros().toPlainString();
    }

    private PhotoCaseVo caseToVo(PhotoCaseDisplay item) {
        PhotoCaseVo vo = new PhotoCaseVo();
        vo.setId(item.getId());
        boolean fromReview = "review".equals(item.getSourceType()) && item.getReviewId() != null;
        vo.setCaseType(fromReview ? "feedback" : "library");
        if (fromReview) {
            vo.setFeedbackId(item.getReviewId());
            PhotoReview review = photoReviewService.getById(item.getReviewId());
            if (review != null) {
                vo.setRecordId(review.getRepairRecordId());
            }
        }
        vo.setTitle(item.getTitle());
        vo.setSubtitle(item.getSubtitle());
        vo.setBeforeImage(item.getBeforeUrl());
        vo.setAfterImage(item.getAfterUrl());
        vo.setFilePath(item.getBeforeUrl());
        vo.setResultFilePath(item.getAfterUrl());
        vo.setReviewLevel(item.getReviewLevel());
        vo.setReviewLabel(item.getReviewLabel());
        vo.setScene(item.getScene());
        vo.setHighlightsJson(item.getHighlightsJson());
        vo.setStory(item.getStory());
        vo.setResultDesc(item.getResultDesc());
        if (item.getServiceId() != null) {
            PhotoServiceProduct service = photoServiceProductService.getById(item.getServiceId());
            if (service != null) {
                vo.setServiceTitle(service.getServiceName());
            }
        }
        return vo;
    }

    private PhotoCaseVo reviewToCase(PhotoReview review) {
        PhotoCaseVo vo = new PhotoCaseVo();
        vo.setId(review.getId());
        vo.setFeedbackId(review.getId());
        vo.setRecordId(review.getRepairRecordId());
        vo.setCaseType("feedback");
        vo.setTitle(review.getContent());
        vo.setReviewLevel(review.getReviewLevel());
        vo.setReviewLabel(review.getReviewLabel());
        if (review.getRepairRecordId() != null) {
            PhotoRepairRecord record = photoRepairRecordService.getById(review.getRepairRecordId());
            if (record != null) {
                vo.setBeforeImage(record.getOriginUrl());
                vo.setAfterImage(StringUtils.defaultIfBlank(record.getResultUrl(), record.getOriginUrl()));
                vo.setFilePath(record.getOriginUrl());
                vo.setResultFilePath(vo.getAfterImage());
                vo.setTitle(StringUtils.defaultIfBlank(review.getContent(), record.getTitle()));
            }
        }
        if (review.getServiceId() != null) {
            PhotoServiceProduct service = photoServiceProductService.getById(review.getServiceId());
            if (service != null) {
                vo.setServiceTitle(service.getServiceName());
                vo.setSubtitle(service.getServiceName());
            }
        }
        return vo;
    }
}
