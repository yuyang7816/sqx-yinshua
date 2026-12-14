package com.sqx.app.photo.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.photo.db.service.IPhotoOrderService;
import com.sqx.app.photo.domain.entity.PhotoOrder;
import com.sqx.app.photo.domain.vo.PhotoLogisticsTrackVo;
import com.sqx.app.photo.domain.vo.PhotoLogisticsVo;
import com.sqx.app.photo.enums.PrintMakingStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderStatusEnum;
import com.sqx.app.photo.enums.PhotoOrderTypeEnum;
import com.sqx.app.photo.service.PhotoLogisticsService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.Md5Utils;
import com.sqx.common.core.utils.http.OkHttpUtil;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.mapper.SysConfigDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 物流查询服务实现
 */
@Slf4j
@Service
public class PhotoLogisticsServiceImpl implements PhotoLogisticsService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String DEFAULT_ALIYUN_EXPRESS_API_URL = "https://wuliu.market.alicloudapi.com/kdi";
    private static final String KUAIDI100_QUERY_URL = "https://poll.kuaidi100.com/poll/query.do";
    private static final String QUERY_TIP_NOT_CONFIGURED = "暂未配置物流查询服务，当前展示订单基础物流信息";
    private static final String QUERY_TIP_QUERY_FAILED = "暂无法同步实时物流轨迹，请复制运单号到快递公司官网或客服查询";

    private static final Map<String, String> KUAIDI100_COMPANY_CODE_MAP = new LinkedHashMap<>();
    private static final Map<String, String> ALIYUN_COMPANY_CODE_MAP = new LinkedHashMap<>();

    static {
        KUAIDI100_COMPANY_CODE_MAP.put("顺丰速运", "shunfeng");
        KUAIDI100_COMPANY_CODE_MAP.put("顺丰", "shunfeng");
        KUAIDI100_COMPANY_CODE_MAP.put("中通快递", "zhongtong");
        KUAIDI100_COMPANY_CODE_MAP.put("中通", "zhongtong");
        KUAIDI100_COMPANY_CODE_MAP.put("圆通速递", "yuantong");
        KUAIDI100_COMPANY_CODE_MAP.put("圆通", "yuantong");
        KUAIDI100_COMPANY_CODE_MAP.put("韵达快递", "yunda");
        KUAIDI100_COMPANY_CODE_MAP.put("韵达", "yunda");
        KUAIDI100_COMPANY_CODE_MAP.put("申通快递", "shentong");
        KUAIDI100_COMPANY_CODE_MAP.put("申通", "shentong");
        KUAIDI100_COMPANY_CODE_MAP.put("EMS", "ems");
        KUAIDI100_COMPANY_CODE_MAP.put("邮政快递包裹", "youzhengguonei");
        KUAIDI100_COMPANY_CODE_MAP.put("邮政", "youzhengguonei");
        KUAIDI100_COMPANY_CODE_MAP.put("京东物流", "jd");
        KUAIDI100_COMPANY_CODE_MAP.put("京东", "jd");
        KUAIDI100_COMPANY_CODE_MAP.put("极兔速递", "jtexpress");
        KUAIDI100_COMPANY_CODE_MAP.put("极兔", "jtexpress");
        KUAIDI100_COMPANY_CODE_MAP.put("德邦快递", "debangkuaidi");
        KUAIDI100_COMPANY_CODE_MAP.put("德邦", "debangkuaidi");

        ALIYUN_COMPANY_CODE_MAP.put("顺丰速运", "sf");
        ALIYUN_COMPANY_CODE_MAP.put("顺丰", "sf");
        ALIYUN_COMPANY_CODE_MAP.put("中通快递", "zto");
        ALIYUN_COMPANY_CODE_MAP.put("中通", "zto");
        ALIYUN_COMPANY_CODE_MAP.put("圆通速递", "yto");
        ALIYUN_COMPANY_CODE_MAP.put("圆通", "yto");
        ALIYUN_COMPANY_CODE_MAP.put("韵达快递", "yd");
        ALIYUN_COMPANY_CODE_MAP.put("韵达", "yd");
        ALIYUN_COMPANY_CODE_MAP.put("申通快递", "sto");
        ALIYUN_COMPANY_CODE_MAP.put("申通", "sto");
        ALIYUN_COMPANY_CODE_MAP.put("EMS", "ems");
        ALIYUN_COMPANY_CODE_MAP.put("邮政快递包裹", "yzpy");
        ALIYUN_COMPANY_CODE_MAP.put("邮政", "yzpy");
        ALIYUN_COMPANY_CODE_MAP.put("京东物流", "jd");
        ALIYUN_COMPANY_CODE_MAP.put("京东", "jd");
        ALIYUN_COMPANY_CODE_MAP.put("极兔速递", "jt");
        ALIYUN_COMPANY_CODE_MAP.put("极兔", "jt");
        ALIYUN_COMPANY_CODE_MAP.put("德邦快递", "db");
        ALIYUN_COMPANY_CODE_MAP.put("德邦", "db");
    }

    @Resource
    private IPhotoOrderService photoOrderService;
    @Resource
    private SysConfigDao sysConfigDao;

    @Override
    public PhotoLogisticsVo queryLogistics(Long userId, Long orderId) {
        PhotoOrder order = photoOrderService.getById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (userId != null && !Objects.equals(order.getUserId(), userId)) {
            throw new BizException("无权查看该订单物流");
        }
        if (!PhotoOrderTypeEnum.PRINT.getCode().equals(order.getOrderType())) {
            throw new BizException("仅冲印订单支持查询物流");
        }
        if (!isLogisticsQueryable(order.getOrderStatus())) {
            throw new BizException("当前订单状态暂不支持查询物流");
        }

        PhotoLogisticsVo vo = buildBaseVo(order);
        if (PhotoOrderStatusEnum.DOING.getCode().equals(order.getOrderStatus())) {
            vo.setShipped(false);
            vo.setThirdPartyQuery(false);
            vo.setCurrentStatus("商家" + PrintMakingStatusEnum.resolveText(order.getLogisticsStatus()) + "，等待发货");
            vo.setTracks(buildPreparingTracks(order));
            return vo;
        }

        vo.setShipped(true);
        List<PhotoLogisticsTrackVo> thirdPartyTracks = queryThirdPartyTracks(order, vo);
        if (!thirdPartyTracks.isEmpty()) {
            vo.setThirdPartyQuery(true);
            vo.setQueryTip(null);
            vo.setTracks(thirdPartyTracks);
            vo.setCurrentStatus(thirdPartyTracks.get(0).getContext());
            return vo;
        }

        vo.setThirdPartyQuery(false);
        if (StringUtils.isBlank(vo.getQueryTip())) {
            vo.setQueryTip(resolveFallbackQueryTip(order));
        }
        vo.setTracks(buildShippedFallbackTracks(order));
        vo.setCurrentStatus(vo.getTracks().get(0).getContext());
        return vo;
    }

    private boolean isLogisticsQueryable(String status) {
        return PhotoOrderStatusEnum.DOING.getCode().equals(status)
                || PhotoOrderStatusEnum.SHIPPED.getCode().equals(status)
                || PhotoOrderStatusEnum.COMPLETED.getCode().equals(status)
                || PhotoOrderStatusEnum.DONE.getCode().equals(status);
    }

    private PhotoLogisticsVo buildBaseVo(PhotoOrder order) {
        PhotoLogisticsVo vo = new PhotoLogisticsVo();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setStatusText(mapStatusText(order.getOrderStatus()));
        vo.setLogisticsCompany(order.getLogisticsCompany());
        vo.setLogisticsNo(order.getLogisticsNo());
        vo.setLogisticsStatus(order.getLogisticsStatus());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setFullAddress(buildFullAddress(order));
        return vo;
    }

    private String buildFullAddress(PhotoOrder order) {
        if (StringUtils.isAnyBlank(order.getProvince(), order.getCity(), order.getDistrict(), order.getDetailAddress())) {
            return null;
        }
        return order.getProvince() + order.getCity() + order.getDistrict() + order.getDetailAddress();
    }

    private String mapStatusText(String status) {
        if (PhotoOrderStatusEnum.DOING.getCode().equals(status)) {
            return "冲印制作中";
        }
        if (PhotoOrderStatusEnum.SHIPPED.getCode().equals(status)) {
            return "待收货";
        }
        if (PhotoOrderStatusEnum.COMPLETED.getCode().equals(status) || PhotoOrderStatusEnum.DONE.getCode().equals(status)) {
            return "已收货";
        }
        return "处理中";
    }

    private List<PhotoLogisticsTrackVo> buildPreparingTracks(PhotoOrder order) {
        List<PhotoLogisticsTrackVo> tracks = new ArrayList<>();
        if (order.getPayTime() != null) {
            tracks.add(buildTrack(order.getPayTime().format(FORMATTER), "支付成功，商家已收到冲印订单", "paid"));
        }
        tracks.add(buildTrack(formatTime(order.getUpdateTime()), "商家" + PrintMakingStatusEnum.resolveText(order.getLogisticsStatus()) + "，完成后将安排快递发货", order.getLogisticsStatus()));
        tracks.add(buildTrack("", "等待商家发货", "waiting_ship"));
        Collections.reverse(tracks);
        return tracks;
    }

    private List<PhotoLogisticsTrackVo> buildShippedFallbackTracks(PhotoOrder order) {
        List<PhotoLogisticsTrackVo> tracks = new ArrayList<>();
        if (PhotoOrderStatusEnum.COMPLETED.getCode().equals(order.getOrderStatus())
                || PhotoOrderStatusEnum.DONE.getCode().equals(order.getOrderStatus())) {
            tracks.add(buildTrack(formatTime(order.getUpdateTime()), "用户已确认收货，订单完成", "received"));
        }
        if (StringUtils.isNotBlank(order.getLogisticsNo())) {
            String company = StringUtils.defaultString(order.getLogisticsCompany(), "快递公司");
            tracks.add(buildTrack(formatTime(order.getUpdateTime()),
                    "包裹已发出（" + company + " " + order.getLogisticsNo() + "），暂无法同步实时轨迹", "shipped"));
        } else {
            tracks.add(buildTrack(formatTime(order.getUpdateTime()), "商家已安排发货，运单号待更新", "shipped"));
        }
        if (order.getPayTime() != null) {
            tracks.add(buildTrack(order.getPayTime().format(FORMATTER), "支付成功，商家开始冲印制作", "paid"));
        }
        tracks.add(buildTrack(formatTime(order.getCreateTime()), "冲印订单已提交", "created"));
        return tracks;
    }

    private List<PhotoLogisticsTrackVo> queryThirdPartyTracks(PhotoOrder order, PhotoLogisticsVo vo) {
        if (StringUtils.isBlank(order.getLogisticsNo())) {
            vo.setQueryTip("商家已发货，运单号待更新，暂无法查询物流轨迹");
            return Collections.emptyList();
        }
        String appCode = resolveAliyunExpressAppCode();
        if (StringUtils.isNotBlank(appCode)) {
            List<PhotoLogisticsTrackVo> aliyunTracks = queryAliyunTracks(order, appCode);
            if (!aliyunTracks.isEmpty()) {
                return aliyunTracks;
            }
            vo.setQueryTip(QUERY_TIP_QUERY_FAILED);
        } else {
            vo.setQueryTip(QUERY_TIP_NOT_CONFIGURED);
        }
        List<PhotoLogisticsTrackVo> kuaidi100Tracks = queryKuaidi100Tracks(order);
        if (!kuaidi100Tracks.isEmpty()) {
            vo.setQueryTip(null);
            return kuaidi100Tracks;
        }
        return Collections.emptyList();
    }

    private List<PhotoLogisticsTrackVo> queryAliyunTracks(PhotoOrder order, String appCode) {
        String apiUrl = StringUtils.defaultIfBlank(
                getConfigValue(SysConfigConstant.Aiphoto.ALIYUN_EXPRESS_API_URL),
                DEFAULT_ALIYUN_EXPRESS_API_URL
        );
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "APPCODE " + appCode);
        Map<String, String> params = new HashMap<>();
        params.put("no", order.getLogisticsNo());
        String companyCode = resolveCompanyCode(order.getLogisticsCompany(), ALIYUN_COMPANY_CODE_MAP);
        if (StringUtils.isNotBlank(companyCode)) {
            params.put("type", companyCode);
        }
        try {
            String responseBody = safeHttpGet(apiUrl, params, headers);
            if (StringUtils.isBlank(responseBody)) {
                return Collections.emptyList();
            }
            JSONObject responseJson = JSONObject.parseObject(responseBody);
            if (responseJson == null) {
                return Collections.emptyList();
            }
            String status = StringUtils.defaultString(responseJson.getString("status"));
            if (!"0".equals(status)) {
                log.warn("阿里云物流查询失败 orderId={} status={} msg={}", order.getId(), status, responseJson.getString("msg"));
                return Collections.emptyList();
            }
            JSONObject result = responseJson.getJSONObject("result");
            JSONArray list = result != null ? result.getJSONArray("list") : null;
            if (list == null || list.isEmpty()) {
                return Collections.emptyList();
            }
            List<PhotoLogisticsTrackVo> tracks = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                JSONObject item = list.getJSONObject(i);
                if (item == null) {
                    continue;
                }
                PhotoLogisticsTrackVo track = new PhotoLogisticsTrackVo();
                track.setTime(item.getString("time"));
                track.setContext(item.getString("status"));
                track.setStatus("transit");
                tracks.add(track);
            }
            return tracks;
        } catch (Exception e) {
            log.warn("查询阿里云物流失败 orderId={}", order.getId(), e);
            return Collections.emptyList();
        }
    }

    private List<PhotoLogisticsTrackVo> queryKuaidi100Tracks(PhotoOrder order) {
        if (StringUtils.isAnyBlank(order.getLogisticsCompany(), order.getLogisticsNo())) {
            return Collections.emptyList();
        }
        String customer = getConfigValue("kuaidi100_customer");
        String key = getConfigValue("kuaidi100_key");
        if (StringUtils.isAnyBlank(customer, key)) {
            return Collections.emptyList();
        }
        String companyCode = resolveCompanyCode(order.getLogisticsCompany(), KUAIDI100_COMPANY_CODE_MAP);
        if (StringUtils.isBlank(companyCode)) {
            log.warn("未识别物流公司编码 company={}", order.getLogisticsCompany());
            return Collections.emptyList();
        }
        try {
            JSONObject param = new JSONObject();
            param.put("com", companyCode);
            param.put("num", order.getLogisticsNo());
            if (StringUtils.isNotBlank(order.getReceiverPhone()) && order.getReceiverPhone().length() >= 4) {
                param.put("phone", order.getReceiverPhone().substring(order.getReceiverPhone().length() - 4));
            }
            String paramJson = param.toJSONString();
            String sign = Md5Utils.md5Encrypt32Upper(paramJson + key + customer);
            Map<String, String> form = new HashMap<>();
            form.put("customer", customer);
            form.put("sign", sign);
            form.put("param", paramJson);
            String responseBody = OkHttpUtil.doPostForm(KUAIDI100_QUERY_URL, form);
            JSONObject responseJson = JSONObject.parseObject(responseBody);
            if (responseJson == null || !"200".equals(responseJson.getString("status"))) {
                log.warn("快递100查询失败 orderId={} response={}", order.getId(), responseBody);
                return Collections.emptyList();
            }
            JSONArray data = responseJson.getJSONArray("data");
            if (data == null || data.isEmpty()) {
                return Collections.emptyList();
            }
            List<PhotoLogisticsTrackVo> tracks = new ArrayList<>();
            for (int i = 0; i < data.size(); i++) {
                JSONObject item = data.getJSONObject(i);
                PhotoLogisticsTrackVo track = new PhotoLogisticsTrackVo();
                track.setTime(item.getString("ftime"));
                track.setContext(item.getString("context"));
                track.setStatus(item.getString("status"));
                tracks.add(track);
            }
            return tracks;
        } catch (Exception e) {
            log.warn("查询快递100物流失败 orderId={}", order.getId(), e);
            return Collections.emptyList();
        }
    }

    private String resolveFallbackQueryTip(PhotoOrder order) {
        if (StringUtils.isBlank(order.getLogisticsNo())) {
            return "商家已发货，运单号待更新，暂无法查询物流轨迹";
        }
        if (StringUtils.isBlank(resolveAliyunExpressAppCode())) {
            return QUERY_TIP_NOT_CONFIGURED;
        }
        return QUERY_TIP_QUERY_FAILED;
    }

    private String resolveAliyunExpressAppCode() {
        for (String key : Arrays.asList(
                SysConfigConstant.Aiphoto.ALIYUN_EXPRESS_APP_CODE,
                "aliyun_express_appcode",
                "阿里云快递查询AppCode"
        )) {
            String value = getConfigValue(key);
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        SysConfigEntity config = sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
                .like(SysConfigEntity::getRemark, "阿里云快递")
                .last("limit 1"));
        return config != null ? StringUtils.trimToEmpty(config.getParamValue()) : "";
    }

    private String resolveCompanyCode(String companyName, Map<String, String> companyCodeMap) {
        if (StringUtils.isBlank(companyName)) {
            return null;
        }
        String trimmed = companyName.trim();
        if (companyCodeMap.containsKey(trimmed)) {
            return companyCodeMap.get(trimmed);
        }
        for (Map.Entry<String, String> entry : companyCodeMap.entrySet()) {
            if (trimmed.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private PhotoLogisticsTrackVo buildTrack(String time, String context, String status) {
        PhotoLogisticsTrackVo track = new PhotoLogisticsTrackVo();
        track.setTime(StringUtils.defaultIfBlank(time, "待更新"));
        track.setContext(context);
        track.setStatus(status);
        return track;
    }

    private String formatTime(java.time.LocalDateTime time) {
        return time != null ? time.format(FORMATTER) : "";
    }

    private String safeHttpGet(String url, Map<String, String> params, Map<String, String> headers) {
        try {
            return OkHttpUtil.doGet(url, params, headers);
        } catch (Exception e) {
            log.warn("HTTP GET 失败 url={}", url, e);
            return null;
        }
    }

    private String getConfigValue(String key) {
        SysConfigEntity config = sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, key).last("limit 1"));
        return config != null ? StringUtils.trimToEmpty(config.getParamValue()) : "";
    }
}
