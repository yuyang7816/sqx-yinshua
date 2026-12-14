package com.sqx.app.wallet.wallet.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.pay.service.PayNotifyUrlHelper;
import com.sqx.app.base.enums.ClientEnum;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.utils.RequestUtil;
import com.sqx.app.photo.config.AiphotoAppProperties;
import com.sqx.app.photo.service.PhotoUserNotifyService;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawalAccountService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletRechargeBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletWithdrawAccountBo;
import com.sqx.app.wallet.wallet.domain.bo.UserWalletWithdrawBo;
import com.sqx.app.wallet.wallet.domain.WalletRechargeExtra;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletRechargeVo;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletWithdrawConfigVo;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.exception.SqxException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.pay.constants.PayConstant;
import com.sqx.common.pay.domain.UnifiedPayRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayTradeType;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Slf4j
@Service
public class UserWalletBizService {

    private static final String NOTIFY_URL = BaseConstant.PAY_NOTIFY_URL;

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private IUserService userService;
    @Resource
    private IPayService iPayService;
    @Resource
    private AiphotoAppProperties aiphotoAppProperties;
    @Resource
    private PhotoUserNotifyService photoUserNotifyService;

    public void ensureUserWalletEnabled() {
        if (!aiphotoAppProperties.isUserWalletEnabled()) {
            throw new BizException("钱包功能未开启");
        }
    }

    public void ensureBalancePayEnabled() {
        ensureUserWalletEnabled();
        if (!aiphotoAppProperties.isBalancePayEnabled()) {
            throw new BizException("余额支付未开启");
        }
    }

    public UserWalletWithdrawConfigVo getWithdrawConfig() {
        ensureUserWalletEnabled();
        UserWalletWithdrawConfigVo vo = new UserWalletWithdrawConfigVo();
        vo.setMinAmount(parseWithdrawConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_MIN, new BigDecimal("1")));
        vo.setMaxAmount(parseWithdrawConfigAmount(ReferralConstant.withdraw.SYS_WITHDRAW_MAX, new BigDecimal("10000")));
        vo.setServiceFeeRate(parseWithdrawConfigRate(ReferralConstant.withdraw.SYS_WITHDRAW_RATE));
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public UserWalletRechargeVo recharge(Long userId, UserWalletRechargeBo bo) {
        ensureUserWalletEnabled();
        if (userId == null) {
            throw new BizException("请先登录");
        }
        if (bo.getAmount() == null || bo.getAmount().compareTo(new BigDecimal("0.01")) < 0) {
            throw new BizException("充值金额必须大于0");
        }
        aiphotoAppProperties.ensurePayChannelSupported(bo.getPayChannel(), bo.getPlatform());
        String orderNo = GenUtil.genOrderNo();
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(bo.getAmount());
        transaction.setTransactionType(1);
        transaction.setDirection(1);
        transaction.setBizType(3);
        transaction.setStatus(1);
        transaction.setTitle("余额充值");
        transaction.setDescription("充值单号：" + orderNo);
        transaction.setExtraData(buildOrderNoExtra(orderNo));
        iUserWalletTransactionService.save(transaction);

        UnifiedPayRequest request = buildRechargePayRequest(userId, orderNo, bo);
        persistRechargePayMeta(transaction, request, bo.getPayChannel());
        String payPayload;
        try {
            payPayload = iPayService.unifiedPay(request);
        } catch (SqxException e) {
            throw new BizException(StringUtils.defaultIfBlank(e.getMessage(), "拉起支付失败"));
        } catch (Exception e) {
            throw new BizException("拉起支付失败");
        }
        UserWalletRechargeVo vo = new UserWalletRechargeVo();
        vo.setOrderNo(orderNo);
        vo.setNeedLaunchPay(true);
        vo.setPayPayload(payPayload);
        return vo;
    }

    public void validateRechargeBeforePay(BusinessParam param) {
        if (StringUtils.isBlank(param.getOrderNo())) {
            throw new BizException("充值单号不能为空");
        }
        UserWalletTransaction transaction = getPendingRecharge(param.getOrderNo());
        if (param.getUserId() != null && !Objects.equals(transaction.getUserId(), param.getUserId())) {
            throw new BizException("无权支付该充值单");
        }
        if (param.getAmount() != null && transaction.getAmount().compareTo(param.getAmount()) != 0) {
            throw new BizException("充值金额不匹配");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyRechargeSuccess(String orderNo, String payChannel, String tradeNo) {
        UserWalletTransaction transaction = getPendingRecharge(orderNo);
        if (!Objects.equals(transaction.getStatus(), 1)) {
            return;
        }
        ensureWallet(transaction.getUserId());
        int rows = iUserWalletService.incr(transaction.getUserId(), transaction.getAmount());
        if (rows <= 0) {
            throw new BizException("钱包充值失败");
        }
        transaction.setStatus(2);
        WalletRechargeExtra extra = WalletRechargeExtra.parse(transaction.getExtraData());
        extra.setOrderNo(orderNo);
        extra.setBusinessType("wallet");
        if (StringUtils.isNotBlank(payChannel)) {
            extra.setPayChannel(payChannel);
        }
        if (StringUtils.isNotBlank(tradeNo)) {
            extra.setPayTradeNo(tradeNo);
        }
        transaction.setExtraData(extra.toJson());
        String desc = "充值单号：" + orderNo;
        if (StringUtils.isNotBlank(payChannel)) {
            desc += "，支付方式：" + payChannel;
        }
        if (StringUtils.isNotBlank(tradeNo)) {
            desc += "，流水号：" + tradeNo;
        }
        transaction.setDescription(desc);
        iUserWalletTransactionService.updateById(transaction);
        photoUserNotifyService.notifyWalletRecharge(transaction.getUserId(), transaction.getAmount(), orderNo);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveWithdrawAccount(Long userId, UserWalletWithdrawAccountBo bo) {
        ensureUserWalletEnabled();
        if (userId == null) {
            throw new BizException("请先登录");
        }
        if (bo.getType() == null || (bo.getType() != 1 && bo.getType() != 2)) {
            throw new BizException("不支持的账户类型");
        }
        if (bo.getType() == 1) {
            if (StringUtils.isAnyBlank(bo.getAccountName(), bo.getAccountNumber())) {
                throw new BizException("请填写支付宝姓名和账号");
            }
        } else if (StringUtils.isBlank(bo.getAccountNumber())) {
            throw new BizException("请上传微信收款码");
        }
        WithdrawalAccount exists = iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, userId)
                .eq(WithdrawalAccount::getType, bo.getType())
                .last("limit 1"));
        if (exists == null) {
            WithdrawalAccount account = new WithdrawalAccount();
            account.setUserId(userId);
            account.setType(bo.getType());
            account.setAccountName(StringUtils.trimToEmpty(bo.getAccountName()));
            account.setAccountNumber(StringUtils.trimToEmpty(bo.getAccountNumber()));
            iWithdrawalAccountService.save(account);
            return;
        }
        exists.setAccountName(StringUtils.trimToEmpty(bo.getAccountName()));
        exists.setAccountNumber(StringUtils.trimToEmpty(bo.getAccountNumber()));
        iWithdrawalAccountService.updateById(exists);
    }

    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long userId, UserWalletWithdrawBo bo) {
        ensureUserWalletEnabled();
        if (userId == null) {
            throw new BizException("请先登录");
        }
        if (bo.getAmount() == null || bo.getAmount().compareTo(new BigDecimal("0.01")) < 0) {
            throw new BizException("提现金额必须大于0");
        }
        WithdrawalAccount account = iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, userId)
                .eq(WithdrawalAccount::getType, bo.getAccountType())
                .last("limit 1"));
        if (account == null) {
            throw new BizException("请先绑定提现账户");
        }
        validateWithdrawAmount(bo.getAmount());
        ensureWallet(userId);
        int rows = iUserWalletService.decr(userId, bo.getAmount());
        if (rows <= 0) {
            throw new BizException("钱包余额不足");
        }

        BigDecimal serviceFee = calcServiceFee(bo.getAmount());
        BigDecimal actualAmount = bo.getAmount().subtract(serviceFee);
        if (actualAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("提现金额扣除手续费后必须大于0");
        }

        WithdrawRecord withdrawRecord = new WithdrawRecord();
        withdrawRecord.setUserId(userId);
        withdrawRecord.setAmount(bo.getAmount());
        withdrawRecord.setActualAmount(actualAmount);
        withdrawRecord.setServiceFee(serviceFee);
        withdrawRecord.setAccountType(bo.getAccountType());
        withdrawRecord.setStatus(1);
        iWithdrawRecordService.save(withdrawRecord);

        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(bo.getAmount());
        transaction.setTransactionType(4);
        transaction.setDirection(2);
        transaction.setBizType(4);
        transaction.setStatus(1);
        transaction.setTitle("余额提现");
        transaction.setDescription(buildWithdrawDesc(account, actualAmount, serviceFee));
        transaction.setExtraData("{\"withdrawRecordId\":" + withdrawRecord.getId() + "}");
        iUserWalletTransactionService.save(transaction);
        photoUserNotifyService.notifyWalletWithdrawSubmitted(userId, bo.getAmount());
    }

    private void validateWithdrawAmount(BigDecimal amount) {
        String maxAmount = getWithdrawConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MAX);
        if (StringUtils.isNotBlank(maxAmount) && amount.compareTo(new BigDecimal(maxAmount)) > 0) {
            throw new BizException("最大提现金额为" + maxAmount);
        }
        String minAmount = getWithdrawConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MIN);
        if (StringUtils.isNotBlank(minAmount) && amount.compareTo(new BigDecimal(minAmount)) < 0) {
            throw new BizException("最小提现金额为" + minAmount);
        }
    }

    private BigDecimal calcServiceFee(BigDecimal amount) {
        return amount.multiply(parseWithdrawConfigRate(ReferralConstant.withdraw.SYS_WITHDRAW_RATE))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal parseWithdrawConfigAmount(String configKey, BigDecimal defaultValue) {
        String value = getWithdrawConfigValue(configKey);
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private BigDecimal parseWithdrawConfigRate(String configKey) {
        String value = getWithdrawConfigValue(configKey);
        if (StringUtils.isBlank(value)) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal rate = new BigDecimal(value.trim());
            return rate.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : rate;
        } catch (NumberFormatException ignored) {
            return BigDecimal.ZERO;
        }
    }

    private String getWithdrawConfigValue(String configKey) {
        try {
            return iSysConfigService.getConfigValue(configKey);
        } catch (Exception ignored) {
            return "";
        }
    }

    private String buildWithdrawDesc(WithdrawalAccount account, BigDecimal actualAmount, BigDecimal serviceFee) {
        String accountLabel = Objects.equals(account.getType(), 1) ? "支付宝" : "微信收款码";
        StringBuilder builder = new StringBuilder("提现至").append(accountLabel);
        if (Objects.equals(account.getType(), 1)) {
            builder.append("（").append(account.getAccountName()).append(" / ").append(account.getAccountNumber()).append("）");
        }
        builder.append("，预计到账 ").append(actualAmount).append(" 元");
        if (serviceFee.compareTo(BigDecimal.ZERO) > 0) {
            builder.append("，手续费 ").append(serviceFee).append(" 元");
        }
        return builder.toString();
    }

    private UserWalletTransaction getPendingRecharge(String orderNo) {
        UserWalletTransaction transaction = iUserWalletTransactionService.getOne(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getTransactionType, 1)
                .eq(UserWalletTransaction::getStatus, 1)
                .like(UserWalletTransaction::getExtraData, orderNo)
                .orderByDesc(UserWalletTransaction::getCreateTime)
                .last("limit 1"));
        if (transaction == null) {
            throw new BizException("充值单不存在或已处理");
        }
        return transaction;
    }

    private UnifiedPayRequest buildRechargePayRequest(Long userId, String orderNo, UserWalletRechargeBo bo) {
        PayChannel payChannel = PayChannel.fromCode(mapPayChannel(bo.getPayChannel()));
        String tradeType = resolveTradeType(bo.getPayChannel(), bo.getPlatform());
        String clientType = RequestUtil.getClientType();
        ClientEnum client = ClientEnum.fromCode(StringUtils.defaultIfBlank(clientType, ClientEnum.USER.getCode()));
        return UnifiedPayRequest.builder()
                .orderNo(orderNo)
                .tradeType(tradeType)
                .amount(bo.getAmount())
                .channel(payChannel.getValue())
                .returnUrl(StringUtils.defaultIfBlank(bo.getRedirectUri(), resolveDefaultReturnUrl(client)))
                .clientIp("127.0.0.1")
                .openId(resolveOpenId(userId, bo.getPayChannel(), bo.getPlatform()))
                .notifyUrl(PayNotifyUrlHelper.build(client.getDomain(), String.format(NOTIFY_URL, payChannel.getValue())))
                .subject(BusinessType.WALLET.getDesc())
                .appId(resolvePayAppId(bo.getPayChannel(), tradeType))
                .build();
    }

    private String resolveDefaultReturnUrl(ClientEnum client) {
        String domain = ConfigUtil.getConfigValueOrDefault(client.getDomain());
        if (StringUtils.isBlank(domain)) {
            return "/";
        }
        return domain.endsWith("/") ? domain : domain + "/";
    }

    private String resolvePayAppId(String payChannel, String tradeType) {
        if (Objects.equals("alipay", payChannel)) {
            return null;
        }
        return getWxAppId(tradeType);
    }

    private String mapPayChannel(String payChannel) {
        if (Objects.equals("wechat", payChannel)) {
            return PayChannel.WX.getValue();
        }
        if (Objects.equals("alipay", payChannel)) {
            return PayChannel.ALI.getValue();
        }
        throw new BizException("不支持的支付渠道");
    }

    private String resolveTradeType(String payChannel, String platform) {
        if (Objects.equals("alipay", payChannel)) {
            return Objects.equals("app", platform) ? PayTradeType.APP.getCode() : PayTradeType.H5.getCode();
        }
        if (Objects.equals("mp", platform) || Objects.equals("mp-account", platform)) {
            return PayTradeType.JSAPI.getCode();
        }
        if (Objects.equals("app", platform)) {
            return PayTradeType.APP.getCode();
        }
        return PayTradeType.H5.getCode();
    }

    private String resolveOpenId(Long userId, String payChannel, String platform) {
        if (!Objects.equals("wechat", payChannel) || userId == null) {
            return null;
        }
        UserEntity user = userService.getById(userId);
        if (user == null) {
            return null;
        }
        if (Objects.equals("mp-account", platform)) {
            return user.getMpOpenId();
        }
        return user.getMaOpenId();
    }

    private String getWxAppId(String tradeType) {
        if (Objects.equals(tradeType, PayTradeType.JSAPI.getCode())) {
            return ConfigUtil.getConfigValue(PayConstant.Wx.User.MA_APP_ID);
        }
        if (Objects.equals(tradeType, PayTradeType.H5.getCode())) {
            return ConfigUtil.getConfigValue("pay_wx_h5_app_id");
        }
        if (Objects.equals(tradeType, PayTradeType.APP.getCode())) {
            return ConfigUtil.getConfigValue("pay_wx_app_id");
        }
        throw new BizException("不支持的交易类型");
    }

    private void ensureWallet(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("limit 1"));
        if (wallet != null) {
            return;
        }
        UserWallet newWallet = new UserWallet();
        newWallet.setUserId(userId);
        newWallet.setAmount(BigDecimal.ZERO);
        iUserWalletService.save(newWallet);
    }

    private void persistRechargePayMeta(UserWalletTransaction transaction, UnifiedPayRequest request, String payChannel) {
        if (transaction == null || transaction.getId() == null) {
            return;
        }
        WalletRechargeExtra extra = WalletRechargeExtra.parse(transaction.getExtraData());
        extra.setPayChannel(mapPayChannel(payChannel));
        if (StringUtils.isNotBlank(request.getAppId())) {
            extra.setPayAppId(request.getAppId());
        }
        UserWalletTransaction update = new UserWalletTransaction();
        update.setId(transaction.getId());
        update.setExtraData(extra.toJson());
        iUserWalletTransactionService.updateById(update);
        transaction.setExtraData(extra.toJson());
    }

    private String buildOrderNoExtra(String orderNo) {
        WalletRechargeExtra extra = new WalletRechargeExtra();
        extra.setOrderNo(orderNo);
        extra.setBusinessType("wallet");
        return extra.toJson();
    }
}
