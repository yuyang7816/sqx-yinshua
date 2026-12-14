package com.sqx.app.photo.service;

import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.entity.Messages;
import com.sqx.app.base.notification.core.enums.NotificationChannel;
import com.sqx.app.base.notification.core.model.NotificationRequest;
import com.sqx.app.base.notification.core.service.INotificationService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.utils.wx.WxMaSubscribeMessage;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * 用户业务消息通知
 */
@Slf4j
@Service
public class PhotoUserNotifyService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int SUBSCRIBE_FIELD_MAX = 20;

    @Resource
    private IMessagesService messagesService;
    @Resource
    private INotificationService notificationService;
    @Resource
    private IUserService userService;
    @Resource
    private AiphotoAppProperties aiphotoAppProperties;

    public void notifyOrderPaid(PhotoOrder order) {
        if (order == null || order.getUserId() == null) {
            return;
        }
        send(order.getUserId(), "支付成功", buildOrderText(order, "支付成功，商家将尽快处理。"),
                "/package/user/order-detail?id=" + order.getId(), order.getId());
    }

    public void notifyRepairDone(Long userId, Long recordId, String title) {
        if (userId == null) {
            return;
        }
        send(userId, "修复完成", StringUtils.defaultIfBlank(title, "您的照片修复已完成，可前往查看结果。"),
                "/package/repair/result?id=" + recordId, recordId);
    }

    public void notifyRepairFailed(Long userId, Long recordId, String reason) {
        if (userId == null) {
            return;
        }
        send(userId, "修复失败", StringUtils.defaultIfBlank(reason, "照片修复未能完成，请重新上传或联系客服。"),
                recordId != null ? "/package/repair/result?id=" + recordId : "/package/user/history", recordId);
    }

    public void notifyPrintShipped(PhotoOrder order) {
        if (order == null || order.getUserId() == null) {
            return;
        }
        send(order.getUserId(), "冲印已发货",
                "您的冲印订单已发货，物流单号：" + StringUtils.defaultIfBlank(order.getLogisticsNo(), "-"),
                "/package/user/logistics?orderId=" + order.getId(), order.getId());
    }

    public void notifyOrderCanceled(PhotoOrder order) {
        if (order == null || order.getUserId() == null) {
            return;
        }
        send(order.getUserId(), "订单已取消", buildOrderText(order, "订单已取消。"),
                "/package/user/order-detail?id=" + order.getId(), order.getId());
    }

    public void notifyOrderRefunded(PhotoOrder order) {
        if (order == null || order.getUserId() == null) {
            return;
        }
        send(order.getUserId(), "订单已退款", buildOrderText(order, "订单退款已完成，请留意账户变动。"),
                "/package/user/wallet", order.getId());
    }

    public void notifyFeedbackReply(Long userId, Long feedbackId, String reply) {
        if (userId == null) {
            return;
        }
        send(userId, "反馈已回复", StringUtils.defaultIfBlank(reply, "您的意见反馈已处理，感谢反馈。"),
                "/package/service/feedback?tab=history", feedbackId);
    }

    /**
     * 客服回复仅推送，不写站内消息，避免与客服未读数重复统计。
     */
    public void pushCsReply(Long userId, Long sessionId, String content) {
        if (userId == null) {
            return;
        }
        pushRemote(userId, "客服新消息",
                StringUtils.defaultIfBlank(content, "您有一条新的客服消息，请及时查看。"),
                "/package/service/chat?sessionId=" + sessionId, sessionId);
    }

    public void notifyWalletRecharge(Long userId, BigDecimal amount, String orderNo) {
        if (userId == null || amount == null) {
            return;
        }
        send(userId, "钱包充值成功",
                "充值金额 ¥" + amount.stripTrailingZeros().toPlainString() + "，单号：" + StringUtils.defaultIfBlank(orderNo, "-"),
                "/package/user/wallet", null);
    }

    public void notifyWalletWithdrawSubmitted(Long userId, BigDecimal amount) {
        if (userId == null || amount == null) {
            return;
        }
        send(userId, "提现申请已提交",
                "提现金额 ¥" + amount.stripTrailingZeros().toPlainString() + "，请等待审核。",
                "/package/user/wallet-withdraw-records", null);
    }

    public void notifyWalletWithdrawSuccess(Long userId, BigDecimal amount) {
        if (userId == null || amount == null) {
            return;
        }
        send(userId, "提现已到账",
                "提现金额 ¥" + amount.stripTrailingZeros().toPlainString() + " 已处理完成。",
                "/package/user/wallet-withdraw-records", null);
    }

    public void notifyWalletWithdrawRejected(Long userId, BigDecimal amount, String reason) {
        if (userId == null || amount == null) {
            return;
        }
        send(userId, "提现被拒绝",
                "提现金额 ¥" + amount.stripTrailingZeros().toPlainString()
                        + " 已被拒绝，余额已退回。原因：" + StringUtils.defaultIfBlank(reason, "-"),
                "/package/user/wallet-withdraw-records", null);
    }

    public void notifyWalletChange(Long userId, String title, String content, String url) {
        if (userId == null) {
            return;
        }
        send(userId, title, content, StringUtils.defaultIfBlank(url, "/package/user/wallet"), null);
    }

    private String buildOrderText(PhotoOrder order, String suffix) {
        return StringUtils.defaultIfBlank(order.getTitle(), "订单") + "（" + order.getOrderNo() + "）" + suffix;
    }

    private void send(Long userId, String title, String content, String url, Long dataId) {
        try {
            Messages message = new Messages();
            message.setUserId(userId);
            message.setTitle(title);
            message.setContent(content);
            message.setUrl(url);
            message.setDataId(dataId);
            message.setType(2);
            message.setIsRead(0);
            messagesService.save(message);
            pushRemote(userId, title, content, url, dataId);
        } catch (Exception e) {
            log.warn("发送用户消息失败 userId={} title={}", userId, title, e);
        }
    }

    private void pushRemote(Long userId, String title, String content, String url, Long dataId) {
        try {
            UserEntity user = userService.getById(userId);
            if (user == null) {
                return;
            }
            NotificationRequest request = new NotificationRequest();
            request.setUserId(userId);
            request.setTitle(title);
            request.setContent(content);
            request.setUrl(url);
            request.setDataId(dataId);
            request.setType(2);
            request.setMsgNo(String.valueOf(System.currentTimeMillis()));
            request.setCid(user.getCid());
            request.setClientType("ma");

            WxMaSubscribeMessage subscribeMessage = buildSubscribeMessage(user, title, content, url);
            if (subscribeMessage != null) {
                request.setWxMaSubscribeMessage(subscribeMessage);
                notificationService.send(request, NotificationChannel.MA.code());
            }
            if (StringUtils.isNotBlank(user.getCid())) {
                notificationService.send(request, NotificationChannel.APP.code());
            }
        } catch (Exception e) {
            log.warn("推送用户消息失败 userId={} title={}", userId, title, e);
        }
    }

    private WxMaSubscribeMessage buildSubscribeMessage(UserEntity user, String title, String content, String url) {
        String templateId = aiphotoAppProperties.getNotifySubscribeTemplateId();
        if (StringUtils.isAnyBlank(templateId, user.getMaOpenId())) {
            return null;
        }
        WxMaSubscribeMessage message = new WxMaSubscribeMessage();
        message.setToUser(user.getMaOpenId());
        message.setTemplateId(templateId);
        message.setPage(StringUtils.defaultIfBlank(trimMiniProgramPage(url), "package/service/chat-list"));
        message.setData(Arrays.asList(
                new WxMaSubscribeMessage.MsgData("thing1", truncate(title, SUBSCRIBE_FIELD_MAX)),
                new WxMaSubscribeMessage.MsgData("thing2", truncate(content, SUBSCRIBE_FIELD_MAX)),
                new WxMaSubscribeMessage.MsgData("time3", LocalDateTime.now().format(TIME_FORMATTER))
        ));
        return message;
    }

    private String trimMiniProgramPage(String url) {
        if (StringUtils.isBlank(url)) {
            return null;
        }
        String page = url.startsWith("/") ? url.substring(1) : url;
        return page.startsWith("package/") ? page : "package/service/chat-list";
    }

    private String truncate(String text, int maxLen) {
        String value = StringUtils.defaultString(text);
        if (value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, Math.max(0, maxLen - 1)) + "…";
    }
}
