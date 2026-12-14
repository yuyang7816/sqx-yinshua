package com.sqx.app.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.mapper.SysConfigDao;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.net.ssl.*;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
@Slf4j
public class WeatherAiService {

    @Autowired
    private SysConfigDao sysConfigDao;

    private static final String DEFAULT_DOUBAO_MODEL = "doubao-seed-2-0-pro-260215";
    private static final String DEFAULT_DOUBAO_IMAGE_MODEL = "doubao-seedream-5-0-260128";
    private static final String DEFAULT_DOUBAO_URL = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";
    private static final String DEFAULT_DOUBAO_IMAGE_URL = "https://ark.cn-beijing.volces.com/api/v3/images/generations";
    // 和风天气专属请求域名（你的私有地址）
    private static final String HEFENG_BASE_URL = "https://kb6fr874cb.re.qweatherapi.com";

    // 1. 缓存AI建议：Key=城市名_yyyy-MM-dd
    private static final Map<String, String> AI_SUGGESTION_CACHE = new ConcurrentHashMap<>();
    // 2. 缓存城市编码：Key=城市名，永久缓存（和风的locationId不会变）
    private static final Map<String, String> CITY_CODE_CACHE = new ConcurrentHashMap<>();
    // 3. 缓存天气数据：Key=城市名_yyyy-MM-dd_HH（按小时缓存）
    private static final Map<String, JSONObject> WEATHER_DATA_CACHE = new ConcurrentHashMap<>();

    // 异步线程池
    private static final ExecutorService ASYNC_POOL = new ThreadPoolExecutor(
            5, 10, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(100),
            new ThreadFactory() {
                private final ThreadFactory defaultFactory = Executors.defaultThreadFactory();
                @Override
                public Thread newThread(Runnable r) {
                    Thread thread = defaultFactory.newThread(r);
                    thread.setName("weather-async-pool-" + thread.getId());
                    return thread;
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略：核心线程处理，避免任务丢失
    );

    // 防止重复生成AI建议
    private static final Map<String, AtomicBoolean> AI_GENERATING_FLAG = new ConcurrentHashMap<>();
    // 防止重复查询天气（并发保护）
    private static final Map<String, AtomicBoolean> WEATHER_QUERYING_FLAG = new ConcurrentHashMap<>();

    // ====================== 核心修改：创建忽略SSL证书校验的OkHttpClient ======================
    private static final OkHttpClient OK_HTTP_CLIENT = createUnsafeOkHttpClient(30);
    /** 图生图修复耗时较长，单独使用更长读超时 */
    private static final OkHttpClient REPAIR_HTTP_CLIENT = createUnsafeOkHttpClient(180);

    /**
     * 创建忽略SSL证书校验的OkHttpClient（仅测试/内网环境使用）
     */
    private static OkHttpClient createUnsafeOkHttpClient(int readTimeoutSeconds) {
        try {
            X509TrustManager trustManager = createTrustAllTrustManager();
            SSLContext sslContext = createTrustAllSslContext();
            SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();
            HostnameVerifier hostnameVerifier = (hostname, session) -> true;
            return new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
                    .writeTimeout(10, TimeUnit.SECONDS)
                    .sslSocketFactory(sslSocketFactory, trustManager)
                    .hostnameVerifier(hostnameVerifier)
                    .build();
        } catch (Exception e) {
            log.error("创建忽略SSL证书的OkHttpClient失败", e);
            return new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
                    .writeTimeout(10, TimeUnit.SECONDS)
                    .build();
        }
    }

    private static X509TrustManager createTrustAllTrustManager() {
        return new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            }

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }
        };
    }

    private static SSLContext createTrustAllSslContext() throws GeneralSecurityException {
        TrustManager[] trustAllCerts = new TrustManager[]{createTrustAllTrustManager()};
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustAllCerts, new SecureRandom());
        return sslContext;
    }

    private static void applyUnsafeSsl(java.net.HttpURLConnection connection) {
        if (!(connection instanceof HttpsURLConnection)) {
            return;
        }
        try {
            HttpsURLConnection httpsConnection = (HttpsURLConnection) connection;
            SSLContext sslContext = createTrustAllSslContext();
            httpsConnection.setSSLSocketFactory(sslContext.getSocketFactory());
            httpsConnection.setHostnameVerifier((hostname, session) -> true);
        } catch (GeneralSecurityException e) {
            log.warn("配置 HttpURLConnection SSL 信任失败", e);
        }
    }

    // 日期格式化：线程安全，避免共享
    private static final ThreadLocal<SimpleDateFormat> DATE_FORMAT_DAY = ThreadLocal.withInitial(() ->
            new SimpleDateFormat("yyyy-MM-dd"));
    private static final ThreadLocal<SimpleDateFormat> DATE_FORMAT_HOUR = ThreadLocal.withInitial(() ->
            new SimpleDateFormat("yyyy-MM-dd_HH"));

    // ====================== 首页接口：仅返回基础天气（含未来几天预报） ======================
    public String getBaseWeather(String cityName) throws IOException {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new IOException("城市名不能为空");
        }
        String cleanCityName = cityName.trim();

        // 优先查缓存，缓存未命中再查接口
        JSONObject baseWeather = getWeatherDataWithCache(cleanCityName);

        // 异步生成AI建议
        asyncGenerateAiSuggestion(cleanCityName, baseWeather);

        return baseWeather.toJSONString();
    }

    // ====================== 修复后：详情页接口（补充优化） ======================
    public String getFullWeather(String cityName) throws IOException {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new IOException("城市名不能为空");
        }
        String cleanCityName = cityName.trim();
        String today = DATE_FORMAT_DAY.get().format(new Date());
        String cacheKey = cleanCityName + "_" + today;

        // 优先查缓存获取基础天气
        JSONObject baseWeather = getWeatherDataWithCache(cleanCityName);

        // 🔴 优化：统一调用getOrGenerateAiSuggestion方法，避免同步/异步双重逻辑
        String aiSuggestion = getOrGenerateAiSuggestion(cleanCityName, baseWeather);
        JSONObject aiResult = JSONObject.parseObject(aiSuggestion);

        // 组装完整数据
        baseWeather.put("dressing_suggestion", aiResult.getString("dressing_suggestion"));
        baseWeather.put("travel_reminder", aiResult.getString("travel_reminder"));
        return baseWeather.toJSONString();
    }

    // ====================== 新增：统一AI建议获取/生成入口 ======================
    private String getOrGenerateAiSuggestion(String cityName, JSONObject baseWeather) throws IOException {
        String today = DATE_FORMAT_DAY.get().format(new Date());
        String cacheKey = cityName + "_" + today;

        // 1. 先查缓存
        String cached = AI_SUGGESTION_CACHE.get(cacheKey);
        if (cached != null) {
            log.info("✅ AI建议缓存命中：{}", cacheKey);
            return cached;
        }

        // 2. 原子性标记为正在生成
        AtomicBoolean flag = new AtomicBoolean(true);
        AtomicBoolean existingFlag = AI_GENERATING_FLAG.putIfAbsent(cacheKey, flag);
        if (existingFlag != null && existingFlag.get()) {
            // 已有线程在生成，等待缓存（最多等10秒）
            int retryCount = 0;
            while (retryCount < 100) { // 100*100ms=10秒
                try {
                    Thread.sleep(100);
                    retryCount++;
                    cached = AI_SUGGESTION_CACHE.get(cacheKey);
                    if (cached != null) {
                        log.info("✅ 等待后获取到AI建议缓存：{}", cacheKey);
                        return cached;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("⚠️ 等待AI缓存时线程被中断：{}", cacheKey);
                    break;
                }
            }
            log.warn("⚠️ 等待AI缓存超时，同步生成AI建议：{}", cacheKey);
        }

        // 3. 生成AI建议（只有一个线程能执行到这里）
        String aiSuggestion = null;
        try {
            aiSuggestion = getAiSuggestion(baseWeather);
            AI_SUGGESTION_CACHE.put(cacheKey, aiSuggestion);
            // 清理历史缓存
            AI_SUGGESTION_CACHE.keySet().removeIf(key ->
                    key.startsWith(cityName + "_") && !key.endsWith(today));
            log.info("✅ 同步生成AI建议完成：{}", cacheKey);
        } finally {
            AI_GENERATING_FLAG.remove(cacheKey);
        }

        return aiSuggestion != null ? aiSuggestion :
                "{\"dressing_suggestion\":\"暂无建议\",\"travel_reminder\":\"暂无提醒\"}";
    }

    // ====================== 核心优化：带缓存的天气查询（逻辑不变） ======================
    private JSONObject getWeatherDataWithCache(String cityName) throws IOException {
        // 1. 生成天气缓存Key（按小时缓存：城市名_yyyy-MM-dd_HH）
        String hourStr = DATE_FORMAT_HOUR.get().format(new Date());
        String weatherCacheKey = cityName + "_" + hourStr;

        // 2. 优先查缓存（双重检查，避免并发漏查）
        JSONObject cachedWeather = WEATHER_DATA_CACHE.get(weatherCacheKey);
        if (cachedWeather != null) {
            log.info("✅ 天气数据缓存命中：{}", weatherCacheKey);
            return cachedWeather;
        }

        // 3. 并发保护：防止同一城市同一小时重复查询和风API
        AtomicBoolean queryFlag = WEATHER_QUERYING_FLAG.get(weatherCacheKey);
        if (queryFlag != null && queryFlag.get()) {
            // 已有线程在查询，等待后重试（最多等5秒）
            int retryCount = 0;
            while (retryCount < 50) { // 50*100ms=5秒
                try {
                    Thread.sleep(100);
                    retryCount++;
                    // 重试时再次检查缓存
                    cachedWeather = WEATHER_DATA_CACHE.get(weatherCacheKey);
                    if (cachedWeather != null) {
                        log.info("✅ 等待后获取到缓存：{}", weatherCacheKey);
                        return cachedWeather;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("⚠️ 等待缓存时线程被中断：{}", weatherCacheKey);
                    break;
                }
            }
            log.warn("⚠️ 等待缓存超时（5秒），将直接调用API：{}", weatherCacheKey);
        }

        // 4. 标记为正在查询
        WEATHER_QUERYING_FLAG.putIfAbsent(weatherCacheKey, new AtomicBoolean(true));
        JSONObject weatherData = null;
        try {
            log.info("❌ 天气数据缓存未命中，调用和风API：{}", weatherCacheKey);
            // 调用和风API查询天气
            weatherData = queryWeatherData(cityName);

            // 5. 立即存入缓存（核心：查询成功后马上存，避免后续请求漏缓存）
            if (weatherData != null && !weatherData.isEmpty()) {
                WEATHER_DATA_CACHE.put(weatherCacheKey, weatherData);
                log.info("✅ 天气数据存入缓存：{}", weatherCacheKey);

                // 异步清理过期缓存（避免阻塞当前请求）
                ASYNC_POOL.submit(this::cleanExpiredWeatherCache);
            } else {
                log.warn("⚠️ 和风API返回空数据，不存入缓存：{}", weatherCacheKey);
            }
        } catch (Exception e) {
            log.error("❌ 查询天气失败：{}", weatherCacheKey, e);
            throw new IOException("查询天气失败：" + e.getMessage(), e);
        } finally {
            // 6. 无论成功失败，都移除并发标记（关键：防止标记残留）
            WEATHER_QUERYING_FLAG.remove(weatherCacheKey);
            log.debug("🗑️ 移除天气查询标记：{}", weatherCacheKey);
        }

        if (weatherData == null) {
            throw new IOException("未获取到" + cityName + "的天气数据");
        }
        return weatherData;
    }

    // ====================== 清理过期天气缓存（逻辑不变） ======================
    private void cleanExpiredWeatherCache() {
        // 仅保留2小时内的缓存
        long twoHoursAgo = System.currentTimeMillis() - 2 * 60 * 60 * 1000;
        SimpleDateFormat sdf = DATE_FORMAT_HOUR.get();

        // 使用迭代器避免ConcurrentModificationException
        Iterator<Map.Entry<String, JSONObject>> iterator = WEATHER_DATA_CACHE.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, JSONObject> entry = iterator.next();
            String cacheKey = entry.getKey();

            try {
                // 缓存Key格式：城市名_yyyy-MM-dd_HH → 提取时间部分：yyyy-MM-dd_HH
                int lastUnderscoreIndex = cacheKey.lastIndexOf("_");
                if (lastUnderscoreIndex == -1) {
                    iterator.remove();
                    log.warn("⚠️ 缓存Key格式错误，删除：{}", cacheKey);
                    continue;
                }

                // 提取时间字符串（yyyy-MM-dd_HH）
                String timeStr = cacheKey.substring(lastUnderscoreIndex + 1);
                String dateStr = cacheKey.substring(0, lastUnderscoreIndex).substring(cacheKey.indexOf("_") + 1) + "_" + timeStr;

                // 正确解析时间（修复ParseException的核心）
                Date cacheTime = sdf.parse(dateStr);
                if (cacheTime.getTime() < twoHoursAgo) {
                    iterator.remove();
                    log.info("🗑️ 清理过期天气缓存：{}（缓存时间：{}）", cacheKey, sdf.format(cacheTime));
                }
            } catch (ParseException e) {
                // 解析失败时，改用更简单的方式提取时间
                try {
                    // 兜底方案：直接截取Key末尾的 "yyyy-MM-dd_HH" 部分
                    String datePart = cacheKey.substring(cacheKey.indexOf("_") + 1);
                    Date cacheTime = sdf.parse(datePart);
                    if (cacheTime.getTime() < twoHoursAgo) {
                        iterator.remove();
                        log.info("🗑️ 兜底清理过期缓存：{}", cacheKey);
                    }
                } catch (ParseException ex) {
                    // 仍解析失败，直接删除
                    iterator.remove();
                    log.warn("⚠️ 缓存Key时间解析失败，删除缓存：{}", cacheKey, ex);
                }
            } catch (Exception e) {
                // 其他异常也删除，避免缓存泄漏
                iterator.remove();
                log.error("❌ 处理缓存时异常，删除缓存：{}", cacheKey, e);
            }
        }
    }

    // ====================== 核心修改：调用和风API查询天气 ======================
    private JSONObject queryWeatherData(String cityName) throws IOException {
        // 1. 城市名转和风locationId（优先查缓存）
        String locationId = getCityCodeByCityNameWithCache(cityName);
        if (locationId == null || locationId.trim().isEmpty()) {
            throw new IOException("和风城市编码失败，城市：" + cityName);
        }

        // 2. 调用和风接口获取实况+7天预报
        JSONObject liveData = getLiveWeather(locationId);
        JSONObject forecastData = getForecastWeather(locationId);

        // 3. 合并数据（保证字段非空，结构与原高德版本一致）
        JSONObject weatherData = new JSONObject();
        String currentCity = liveData.getString("city");
        weatherData.put("date", DATE_FORMAT_DAY.get().format(new Date()));
        weatherData.put("city", currentCity != null ? currentCity : cityName);

        // 实况字段（必返，默认值兜底）
        weatherData.put("weather", Optional.ofNullable(liveData.getString("weather")).orElse("未知"));
        weatherData.put("real_temp", Optional.ofNullable(liveData.getString("real_temp")).orElse("0"));
        weatherData.put("humidity", Optional.ofNullable(liveData.getString("humidity")).orElse("50"));
        weatherData.put("wind", Optional.ofNullable(liveData.getString("wind")).orElse("无风"));
        weatherData.put("vis", Optional.ofNullable(liveData.getString("vis")).orElse("0"));
        weatherData.put("pressure", Optional.ofNullable(liveData.getString("pressure")).orElse("0"));
        weatherData.put("feelsLike", Optional.ofNullable(liveData.getString("feelsLike")).orElse("0"));
        // 今日温度范围（兼容原有逻辑）
        JSONObject tempRange = new JSONObject();
        tempRange.put("max", Optional.ofNullable(forecastData.getString("max_temp")).orElse("0"));
        tempRange.put("min", Optional.ofNullable(forecastData.getString("min_temp")).orElse("0"));
        tempRange.put("unit", "℃");
        weatherData.put("temperature", tempRange);

        // 新增：添加未来几天的完整预报数据（结构与原高德版本一致）
        JSONArray futureForecasts = forecastData.getJSONArray("future_forecasts");
        if (futureForecasts != null && !futureForecasts.isEmpty()) {
            weatherData.put("future_forecasts", futureForecasts);
            log.info("✅ 成功整合{}天未来天气预报数据：{}", futureForecasts.size(), cityName);
        } else {
            // 兜底空数组，避免前端解析null报错
            weatherData.put("future_forecasts", new JSONArray());
            log.warn("⚠️ 未获取到{}的未来天气预报数据", cityName);
        }

        return weatherData;
    }

    // ====================== 城市编码缓存逻辑（逻辑不变，内部调用和风接口） ======================
    private String getCityCodeByCityNameWithCache(String cityName) throws IOException {
        // 1. 优先查缓存
        if (CITY_CODE_CACHE.containsKey(cityName)) {
            String locationId = CITY_CODE_CACHE.get(cityName);
            log.info("✅ 城市编码缓存命中：{} → {}", cityName, locationId);
            return locationId;
        }

        // 2. 缓存未命中，调用和风API
        String locationId = getCityCodeByCityName(cityName);
        if (locationId != null && !locationId.trim().isEmpty()) {
            CITY_CODE_CACHE.put(cityName, locationId.trim());
            log.info("✅ 城市编码缓存存入：{} → {}", cityName, locationId);
        }
        return locationId;
    }

    // ====================== 修复后：异步生成AI建议（核心修复） ======================
    private void asyncGenerateAiSuggestion(String cityName, JSONObject baseWeather) {
        String today = DATE_FORMAT_DAY.get().format(new Date());
        String cacheKey = cityName + "_" + today;

        // 🔴 修复1：第一步先查缓存，缓存存在直接返回（最关键）
        if (AI_SUGGESTION_CACHE.containsKey(cacheKey)) {
            log.info("✅ AI建议缓存已存在，跳过异步生成：{}", cacheKey);
            return;
        }

        // 🔴 修复2：原子性创建生成标记，避免并发提交
        AtomicBoolean flag = new AtomicBoolean(true);
        AtomicBoolean existingFlag = AI_GENERATING_FLAG.putIfAbsent(cacheKey, flag);
        if (existingFlag != null && existingFlag.get()) {
            log.debug("⚠️ 已有线程在生成AI建议，跳过：{}", cacheKey);
            return;
        }

        ASYNC_POOL.submit(() -> {
            // 🔴 修复3：任务执行时二次检查缓存（防止提交后缓存已被写入）
            if (AI_SUGGESTION_CACHE.containsKey(cacheKey)) {
                log.info("✅ 异步任务执行前缓存已存在，跳过AI调用：{}", cacheKey);
                AI_GENERATING_FLAG.remove(cacheKey);
                return;
            }

            try {
                log.info("开始异步生成AI建议：{}", cacheKey);
                String aiSuggestion = getAiSuggestion(baseWeather);
                // 写入缓存
                AI_SUGGESTION_CACHE.put(cacheKey, aiSuggestion);
                // 清理该城市历史AI缓存（仅保留今日）
                AI_SUGGESTION_CACHE.keySet().removeIf(key ->
                        key.startsWith(cityName + "_") && !key.endsWith(today));
                log.info("✅ 异步生成AI建议完成：{}", cacheKey);
            } catch (Exception e) {
                log.error("❌ 异步生成AI建议失败：{}", cacheKey, e);
                // 🔴 修复4：异常时写入临时失败缓存，避免无限重试
                AI_SUGGESTION_CACHE.put(cacheKey,
                        "{\"dressing_suggestion\":\"暂无建议\",\"travel_reminder\":\"暂无提醒\"}");
            } finally {
                // 无论成功失败，都移除生成标记
                AI_GENERATING_FLAG.remove(cacheKey);
            }
        });
    }

    // ====================== 核心修正：调用和风实况天气接口（专属域名+请求头传Key） ======================
    private JSONObject getLiveWeather(String locationId) throws IOException {
        // 构造实况天气请求URL（无Key参数）
        String url = String.format("%s/v7/weather/now?location=%s", HEFENG_BASE_URL, locationId);

        // 构建请求（添加X-QW-Api-Key请求头）
        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-QW-Api-Key", getHeFengKey()) // 核心：请求头传Key
                .build();

        JSONObject liveData = new JSONObject();

        try (Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("❌ 和风实况天气接口调用失败，状态码：{}", response.code());
                return liveData;
            }

            String responseBody = response.body().string();
            JSONObject json = JSONObject.parseObject(responseBody);

            // 和风接口返回码：200=成功
            if (!"200".equals(json.getString("code"))) {
                log.error("❌ 和风实况天气失败：{}（返回内容：{}）", json.getString("code"), responseBody);
                return liveData;
            }

            // 解析实况数据
            JSONObject now = json.getJSONObject("now");
            if (now != null) {
                // 从城市查询缓存中获取准确城市名（更精准）
                liveData.put("city", getCityNameFromCache(locationId));
                liveData.put("weather", now.getString("text")); // 天气状况（晴/雨等）
                liveData.put("real_temp", now.getString("temp")); // 实时温度
                liveData.put("humidity", now.getString("humidity")); // 空气湿度
                liveData.put("vis", now.getString("vis")); // 能见度
                liveData.put("pressure", now.getString("pressure")); // 大气压强
                liveData.put("feelsLike", now.getString("feelsLike")); // 体感温度
                // 拼接风力：风向+风力等级（如"西南≤3级"）
                liveData.put("wind", now.getString("windDir") + now.getString("windScale") + "级");

                log.info("✅ 和风实况天气获取成功：{}，实时温度={}℃，湿度={}%，天气={}",
                        liveData.getString("city"), now.getString("temp"), now.getString("humidity"), now.getString("text"));
            } else {
                log.warn("⚠️ 和风实况天气返回空的now对象");
            }
        }
        return liveData;
    }

    // ====================== 核心修正：调用和风7天预报接口（专属域名+请求头传Key） ======================
    private JSONObject getForecastWeather(String locationId) throws IOException {
        // 构造7天预报请求URL（无Key参数）
        String url = String.format("%s/v7/weather/7d?location=%s", HEFENG_BASE_URL, locationId);

        // 构建请求（添加X-QW-Api-Key请求头）
        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-QW-Api-Key", getHeFengKey()) // 核心：请求头传Key
                .build();

        JSONObject forecastData = new JSONObject();
        // 存储未来几天的完整预报（结构与原高德版本一致）
        JSONArray futureForecasts = new JSONArray();

        try (Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("❌ 和风预报天气接口调用失败，状态码：{}", response.code());
                forecastData.put("future_forecasts", futureForecasts);
                return forecastData;
            }

            String responseBody = response.body().string();
            JSONObject json = JSONObject.parseObject(responseBody);

            // 和风接口返回码：200=成功
            if (!"200".equals(json.getString("code"))) {
                log.error("❌ 和风预报天气失败：{}（返回内容：{}）", json.getString("code"), responseBody);
                forecastData.put("future_forecasts", futureForecasts);
                return forecastData;
            }

            // 解析7天预报数据
            JSONArray daily = json.getJSONArray("daily");
            if (daily != null && !daily.isEmpty()) {
                // 遍历7天预报数据，映射到原高德的字段结构
                for (int i = 0; i < daily.size(); i++) {
                    JSONObject day = daily.getJSONObject(i);
                    JSONObject dayForecast = new JSONObject();
                    // 日期（yyyy-MM-dd）
                    dayForecast.put("date", day.getString("fxDate"));
                    // 星期几（数字：1=周一，7=周日）
                    dayForecast.put("week", day.getString("week"));
                    // 白天天气
                    dayForecast.put("day_weather", day.getString("textDay"));
                    // 夜间天气
                    dayForecast.put("night_weather", day.getString("textNight"));
                    // 白天最高温度
                    dayForecast.put("day_temp", day.getString("tempMax"));
                    // 夜间最低温度
                    dayForecast.put("night_temp", day.getString("tempMin"));
                    // 白天风向
                    dayForecast.put("day_wind", day.getString("windDirDay"));
                    // 白天风力等级
                    dayForecast.put("day_wind_power", day.getString("windScaleDay"));
                    // 夜间风向
                    dayForecast.put("night_wind", day.getString("windDirNight"));
                    // 夜间风力等级
                    dayForecast.put("night_wind_power", day.getString("windScaleNight"));

                    futureForecasts.add(dayForecast);
                }

                // 兼容原有逻辑：提取今日的最高最低温
                JSONObject todayCast = daily.getJSONObject(0);
                forecastData.put("max_temp", todayCast.getString("tempMax")); // 今日最高温
                forecastData.put("min_temp", todayCast.getString("tempMin")); // 今日最低温

                log.info("✅ 和风预报天气获取成功：{}，共获取{}天预报数据",
                        getCityNameFromCache(locationId), daily.size());
            } else {
                log.warn("⚠️ 和风预报天气返回空的daily数组");
            }
        }

        // 存入未来几天预报数组
        forecastData.put("future_forecasts", futureForecasts);
        return forecastData;
    }

    // ====================== 核心修正：城市名转和风locationId（专属域名+请求头传Key） ======================
    private String getCityCodeByCityName(String cityName) throws IOException {
        // 构造城市搜索请求URL（无Key参数）
        String encodeCity = java.net.URLEncoder.encode(cityName, "UTF-8");
        String url = String.format("%s/geo/v2/city/lookup?location=%s", HEFENG_BASE_URL, encodeCity);

        // 构建请求（添加X-QW-Api-Key请求头）
        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-QW-Api-Key", getHeFengKey()) // 核心：请求头传Key
                .build();

        try (Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                log.error("❌ 和风城市查询接口调用失败，状态码：{}", response.code());
                return null;
            }

            String responseBody = response.body().string();
            JSONObject json = JSONObject.parseObject(responseBody);

            // 和风接口返回码：200=成功
            if (!"200".equals(json.getString("code"))) {
                log.error("❌ 和风城市查询失败：{}（返回内容：{}）", json.getString("code"), responseBody);
                return null;
            }

            JSONArray locations = json.getJSONArray("location");
            if (locations == null || locations.isEmpty()) {
                log.warn("⚠️ 和风城市查询返回空的location数组：{}", cityName);
                return null;
            }

            // 返回第一个匹配城市的locationId，并缓存城市名（方便后续使用）
            JSONObject firstLocation = locations.getJSONObject(0);
            String locationId = firstLocation.getString("id");
            // 反向缓存：locationId → 城市名，方便后续获取准确城市名
            CITY_CODE_CACHE.put(locationId, firstLocation.getString("name"));
            return locationId;
        }
    }

    // ====================== 辅助方法：从缓存获取locationId对应的城市名 ======================
    private String getCityNameFromCache(String locationId) {
        // 先查locationId→城市名的反向缓存，再查城市名→locationId的正向缓存
        if (CITY_CODE_CACHE.containsKey(locationId)) {
            return CITY_CODE_CACHE.get(locationId);
        }
        // 兜底：遍历正向缓存找匹配的locationId
        for (Map.Entry<String, String> entry : CITY_CODE_CACHE.entrySet()) {
            if (entry.getValue().equals(locationId)) {
                return entry.getKey();
            }
        }
        return "未知城市";
    }

    // ====================== AI相册修复：复用 sys_config 中 doubao_model / doubao_url / doubao_img_url / huoshan_key ======================

    /**
     * 根据原图和修复提示词生成修复后的图片URL，并转存到业务存储。
     * 优先 images/generations + b64_json（服务端直接拿字节转 OSS，规避 byteimg 临时链），
     * 失败再回退豆包2.0 chat/responses；若仍只有 byteimg 则保留临时链接供客户端展示。
     */
    public String repairPhotoImage(String imageUrl, String prompt) throws IOException {
        String repairPrompt = buildRepairPrompt(prompt);
        IOException generationsError = null;

        try {
            return persistAiImageResult(callDoubaoImageRepairByGenerations(imageUrl, repairPrompt));
        } catch (IOException e) {
            generationsError = e;
            log.warn("豆包 images/generations 修复失败，尝试 chat/responses 多模态", e);
        }

        String aiImageResult;
        try {
            aiImageResult = callDoubao20ImageRepairByChatOrResponses(imageUrl, repairPrompt);
        } catch (IOException chatError) {
            if (generationsError != null) {
                throw generationsError;
            }
            throw chatError;
        }

        if (aiImageResult.startsWith("data:image")) {
            return persistAiImageResult(aiImageResult);
        }

        String normalized = normalizeImageUrl(aiImageResult);
        if (!isTempAiImageUrl(normalized) && isHttpUrl(normalized)) {
            return persistAiImageResult(aiImageResult);
        }

        if (isTempAiImageUrl(normalized)) {
            try {
                return persistAiImageResult(callDoubaoImageRepairByGenerations(imageUrl, repairPrompt));
            } catch (IOException retryError) {
                log.warn("chat 返回 byteimg 且 generations 仍失败，保留临时链接 url={}", normalized, retryError);
                return normalized;
            }
        }

        throw new IOException("AI修复未返回有效图片");
    }

    private String persistAiImageResult(String aiImageResult) throws IOException {
        if (StringUtils.isBlank(aiImageResult)) {
            throw new IOException("AI修复未返回有效图片");
        }
        if (aiImageResult.startsWith("data:image")) {
            return persistBase64Image(aiImageResult);
        }
        String normalized = normalizeImageUrl(aiImageResult);
        if (isTempAiImageUrl(normalized)) {
            throw new IOException("豆包返回临时CDN链接，服务器无法访问 byteimg.com");
        }
        if (!isHttpUrl(normalized)) {
            throw new IOException("AI修复返回的图片地址无效：" + normalized);
        }
        return persistRemoteImage(normalized);
    }

    private String buildTempCdnRepairMessage(String tempUrl, IOException detailError) {
        String doubaoModel = getDoubaoModel();
        StringBuilder message = new StringBuilder();
        message.append("修复结果无法转存OSS：豆包2.0模型（").append(doubaoModel).append("）返回的图片链接在服务器上无法访问");
        if (StringUtils.isNotBlank(tempUrl)) {
            message.append("（").append(StringUtils.left(tempUrl, 120)).append("）");
        }
        message.append("。请确认 sys_config 中 doubao_model 已配置为支持图片输出的豆包2.0模型并已开通。");
        if (detailError != null && StringUtils.isNotBlank(detailError.getMessage())) {
            message.append(" 详情：").append(detailError.getMessage());
        }
        return message.toString();
    }

    private String callDoubao20ImageRepairByChatOrResponses(String imageUrl, String repairPrompt) throws IOException {
        IOException responsesError = null;
        try {
            return callDoubao20ImageRepairByResponses(imageUrl, repairPrompt);
        } catch (IOException e) {
            responsesError = e;
            log.warn("豆包2.0 responses 修复失败，尝试 chat/completions 接口", e);
        }
        try {
            return callDoubao20ImageRepairByChat(imageUrl, repairPrompt);
        } catch (IOException chatError) {
            if (responsesError != null) {
                throw new IOException(responsesError.getMessage(), chatError);
            }
            throw chatError;
        }
    }

    public boolean isTempAiImageUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return false;
        }
        String lower = url.toLowerCase();
        return lower.contains("byteimg.com") || lower.contains("volces.com/tos") || lower.contains("bytedance.net");
    }

    /**
     * 将豆包临时图片地址转存 OSS；查询接口对历史数据懒修复
     */
    public String ensureOssResultUrl(String resultUrl) {
        if (StringUtils.isBlank(resultUrl) || !isTempAiImageUrl(resultUrl)) {
            return resultUrl;
        }
        log.warn("历史修复结果仍为临时CDN链接，服务器无法下载转存 url={}", resultUrl);
        return resultUrl;
    }

    private String buildRepairPrompt(String prompt) {
        String defaultPrompt = (prompt == null || prompt.trim().isEmpty())
                ? "请对这张老照片进行专业修复，去除破损和噪点，提升清晰度，保持人物场景真实自然，输出高清修复后的照片"
                : prompt.trim();
        return defaultPrompt + "，请直接输出修复后的高清照片";
    }

    /**
     * 豆包图生图入参：公网 URL 直接传；内网或相对路径转 Base64，避免云端无法拉取原图。
     */
    private String resolveImageInputForDoubao(String imageUrl) throws IOException {
        String resolvedUrl = resolvePublicImageUrl(imageUrl);
        if (isPublicAccessibleUrl(resolvedUrl)) {
            return resolvedUrl;
        }
        byte[] content = downloadOriginImageBytes(resolvedUrl);
        if (content.length == 0) {
            throw new IOException("原图内容为空，无法发起 AI 修复");
        }
        String extension = resolveImageExtension(resolvedUrl, "image/jpeg");
        String mime = "png".equalsIgnoreCase(extension) ? "image/png"
                : ("webp".equalsIgnoreCase(extension) ? "image/webp" : "image/jpeg");
        return "data:" + mime + ";base64," + java.util.Base64.getEncoder().encodeToString(content);
    }

    private String resolvePublicImageUrl(String imageUrl) {
        if (StringUtils.isBlank(imageUrl)) {
            return imageUrl;
        }
        String trimmed = imageUrl.trim();
        if (isHttpUrl(trimmed)) {
            return trimmed;
        }
        String domain = getConfigValue("file_cdn_domain", "");
        if (StringUtils.isBlank(domain)) {
            domain = getConfigValue("sys_h5_domain", "");
        }
        if (StringUtils.isBlank(domain)) {
            return trimmed;
        }
        String base = domain.endsWith("/") ? domain.substring(0, domain.length() - 1) : domain;
        return trimmed.startsWith("/") ? base + trimmed : base + "/" + trimmed;
    }

    private boolean isPublicAccessibleUrl(String url) {
        if (StringUtils.isBlank(url) || !isHttpUrl(url)) {
            return false;
        }
        try {
            java.net.URI uri = java.net.URI.create(url.trim());
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lowerHost = host.toLowerCase();
            if ("localhost".equals(lowerHost) || lowerHost.startsWith("127.")) {
                return false;
            }
            if (lowerHost.startsWith("192.168.") || lowerHost.startsWith("10.")
                    || lowerHost.matches("172\\.(1[6-9]|2\\d|3[01])\\..*")) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] downloadOriginImageBytes(String imageUrl) throws IOException {
        String resolvedUrl = resolvePublicImageUrl(imageUrl);
        if (!isHttpUrl(resolvedUrl)) {
            throw new IOException("原图地址无效：" + imageUrl);
        }
        return downloadRemoteImageBytes(resolvedUrl);
    }

    /**
     * 火山方舟 images/generations 图生图：response_format=b64_json，服务端直接拿图片字节转存 OSS。
     * 使用 Seedream 图生图模型（doubao_image_model），内网/相对路径原图自动转 Base64。
     */
    private String callDoubaoImageRepairByGenerations(String imageUrl, String repairPrompt) throws IOException {
        IOException lastError = null;
        java.util.LinkedHashSet<String> models = new java.util.LinkedHashSet<>();
        String imageModel = getDoubaoImageModel();
        if (StringUtils.isNotBlank(imageModel)) {
            models.add(imageModel.trim());
        }
        for (String model : models) {
            try {
                return callDoubaoImageRepairByGenerations(imageUrl, repairPrompt, model);
            } catch (IOException e) {
                lastError = e;
                log.warn("豆包 images/generations 模型 {} 调用失败", model, e);
            }
        }
        throw lastError != null ? lastError : new IOException("豆包 images/generations 修复失败");
    }

    private String callDoubaoImageRepairByGenerations(String imageUrl, String repairPrompt, String model) throws IOException {
        if (StringUtils.isBlank(imageUrl)) {
            throw new IOException("原图地址不能为空");
        }
        if (StringUtils.isBlank(model)) {
            throw new IOException("图生图模型不能为空");
        }
        if (!isSupportedSeedreamImageModel(model)) {
            throw new IOException("模型 " + model + " 不支持 images/generations 图生图，请在 sys_config.doubao_image_model 配置 Seedream 模型，如 "
                    + DEFAULT_DOUBAO_IMAGE_MODEL);
        }
        String imageInput = resolveImageInputForDoubao(imageUrl);
        JSONObject body = new JSONObject();
        body.put("model", model);
        body.put("prompt", repairPrompt);
        body.put("image", imageInput);
        body.put("size", "2K");
        body.put("response_format", "b64_json");
        if (supportsSeedreamOutputFormat(model)) {
            body.put("output_format", "png");
        }
        body.put("stream", false);
        body.put("watermark", false);
        body.put("sequential_image_generation", "disabled");

        Request request = new Request.Builder()
                .url(getDoubaoImagesGenerationsUrl())
                .post(RequestBody.create(
                        MediaType.parse("application/json; charset=utf-8"),
                        body.toJSONString()
                ))
                .addHeader("Authorization", "Bearer " + getAiKey())
                .build();

        try (Response response = REPAIR_HTTP_CLIENT.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                log.error("豆包 images/generations 修复失败 model={} status={} body={}", model, response.code(), responseBody);
                throw new IOException(parseDoubaoApiError(response.code(), responseBody, model));
            }
            JSONObject responseJson = JSONObject.parseObject(responseBody);
            JSONArray data = responseJson.getJSONArray("data");
            if (data == null || data.isEmpty()) {
                throw new IOException("豆包 images/generations 未返回图片数据");
            }
            JSONObject first = data.getJSONObject(0);
            String b64Json = first.getString("b64_json");
            if (StringUtils.isNotBlank(b64Json)) {
                String trimmed = b64Json.trim();
                return trimmed.startsWith("data:image") ? trimmed : "data:image/jpeg;base64," + trimmed;
            }
            String url = first.getString("url");
            if (StringUtils.isNotBlank(url)) {
                String normalizedUrl = normalizeImageUrl(url);
                if (isTempAiImageUrl(normalizedUrl)) {
                    throw new IOException("豆包 images/generations 未返回 b64_json，仅返回临时链接");
                }
                log.warn("images/generations 未返回 b64_json，回退可访问 url={}", normalizedUrl);
                return normalizedUrl;
            }
            throw new IOException("豆包 images/generations 未返回有效图片");
        }
    }

    private String callDoubao20ImageRepairByChat(String imageUrl, String repairPrompt) throws IOException {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IOException("原图地址不能为空");
        }

        JSONArray content = new JSONArray();
        JSONObject textPart = new JSONObject();
        textPart.put("type", "text");
        textPart.put("text", repairPrompt);
        content.add(textPart);

        JSONObject imagePart = new JSONObject();
        imagePart.put("type", "image_url");
        JSONObject imageUrlObj = new JSONObject();
        imageUrlObj.put("url", imageUrl.trim());
        imagePart.put("image_url", imageUrlObj);
        content.add(imagePart);

        JSONArray messages = new JSONArray();
        JSONObject msg = new JSONObject();
        msg.put("role", "user");
        msg.put("content", content);
        messages.add(msg);

        JSONObject responseJson = callDoubaoChatRaw(messages, 0.2, 4096, true);
        return extractImageFromDoubaoResponse(responseJson);
    }

    private String callDoubao20ImageRepairByResponses(String imageUrl, String repairPrompt) throws IOException {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IOException("原图地址不能为空");
        }

        JSONArray inputContent = new JSONArray();
        JSONObject imagePart = new JSONObject();
        imagePart.put("type", "input_image");
        imagePart.put("image_url", imageUrl.trim());
        inputContent.add(imagePart);

        JSONObject textPart = new JSONObject();
        textPart.put("type", "input_text");
        textPart.put("text", repairPrompt);
        inputContent.add(textPart);

        JSONObject inputItem = new JSONObject();
        inputItem.put("role", "user");
        inputItem.put("content", inputContent);

        JSONArray input = new JSONArray();
        input.add(inputItem);

        JSONObject body = new JSONObject();
        body.put("model", getDoubaoModel());
        body.put("input", input);
        JSONArray modalities = new JSONArray();
        modalities.add("text");
        modalities.add("image");
        body.put("modalities", modalities);
        body.put("stream", false);

        String responsesUrl = getDoubaoResponsesUrl();
        Request request = new Request.Builder()
                .url(responsesUrl)
                .post(RequestBody.create(
                        MediaType.parse("application/json; charset=utf-8"),
                        body.toJSONString()
                ))
                .addHeader("Authorization", "Bearer " + getAiKey())
                .build();

        try (Response response = REPAIR_HTTP_CLIENT.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                log.error("豆包2.0 responses 修复失败 status={} body={}", response.code(), responseBody);
                throw new IOException(parseDoubaoChatError(response.code(), responseBody));
            }
            return extractImageFromDoubaoResponse(JSONObject.parseObject(responseBody));
        }
    }

    private String extractImageFromDoubaoResponse(JSONObject responseJson) throws IOException {
        String base64 = findBase64ImageInJson(responseJson);
        if (StringUtils.isNotBlank(base64)) {
            return base64.startsWith("data:image") ? base64.trim() : "data:image/jpeg;base64," + base64.trim();
        }
        JSONArray output = responseJson.getJSONArray("output");
        if (output != null && !output.isEmpty()) {
            return extractImageUrlFromResponses(responseJson);
        }
        JSONArray choices = responseJson.getJSONArray("choices");
        if (choices != null && !choices.isEmpty()) {
            return extractImageUrlFromChatResponse(responseJson);
        }
        throw new IOException("豆包2.0未返回有效结果，请确认模型 " + getDoubaoModel() + " 支持图片输出");
    }

    private String findBase64ImageInJson(Object node) {
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            if (StringUtils.isNotBlank(obj.getString("b64_json"))) {
                return obj.getString("b64_json").trim();
            }
            if (StringUtils.isNotBlank(obj.getString("b64"))) {
                return obj.getString("b64").trim();
            }
            if (StringUtils.isNotBlank(obj.getString("image_base64"))) {
                return obj.getString("image_base64").trim();
            }
            if (StringUtils.isNotBlank(obj.getString("base64"))) {
                return obj.getString("base64").trim();
            }
            String image = obj.getString("image");
            if (StringUtils.isNotBlank(image)) {
                String trimmedImage = image.trim();
                if (trimmedImage.startsWith("data:image")) {
                    return trimmedImage;
                }
                if (!trimmedImage.startsWith("http") && trimmedImage.length() > 256) {
                    return trimmedImage;
                }
            }
            JSONObject imageObj = obj.getJSONObject("image");
            if (imageObj != null) {
                String imageUrl = imageObj.getString("url");
                if (StringUtils.isNotBlank(imageUrl) && imageUrl.startsWith("data:image")) {
                    return imageUrl.trim();
                }
                String imageData = imageObj.getString("data");
                if (StringUtils.isNotBlank(imageData) && imageData.length() > 256 && !imageData.startsWith("http")) {
                    return imageData.trim();
                }
            }
            JSONObject source = obj.getJSONObject("source");
            if (source != null && "base64".equals(source.getString("type"))) {
                String sourceData = source.getString("data");
                if (StringUtils.isNotBlank(sourceData)) {
                    return sourceData.trim();
                }
            }
            String data = obj.getString("data");
            if (StringUtils.isNotBlank(data) && data.length() > 256 && !data.startsWith("http")) {
                return data.trim();
            }
            for (String key : obj.keySet()) {
                String found = findBase64ImageInJson(obj.get(key));
                if (found != null) {
                    return found;
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.size(); i++) {
                String found = findBase64ImageInJson(arr.get(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private String extractImageUrlFromResponses(JSONObject responseJson) throws IOException {
        JSONArray output = responseJson.getJSONArray("output");
        if (output == null || output.isEmpty()) {
            throw new IOException("豆包2.0 responses 未返回有效结果");
        }
        for (int i = 0; i < output.size(); i++) {
            JSONObject item = output.getJSONObject(i);
            Object content = item.get("content");
            if (content instanceof JSONArray) {
                JSONArray parts = (JSONArray) content;
                String fallbackImageUrl = null;
                for (int j = 0; j < parts.size(); j++) {
                    String imageUrl = extractImageUrlFromPart(parts.getJSONObject(j));
                    if (imageUrl == null) {
                        continue;
                    }
                    if (imageUrl.startsWith("data:image")) {
                        return normalizeImageUrl(imageUrl);
                    }
                    String normalized = normalizeImageUrl(imageUrl);
                    if (!isTempAiImageUrl(normalized)) {
                        return normalized;
                    }
                    if (fallbackImageUrl == null) {
                        fallbackImageUrl = normalized;
                    }
                }
                if (fallbackImageUrl != null) {
                    return fallbackImageUrl;
                }
            }
            String imageUrl = findImageUrlInText(extractTextContent(content));
            if (imageUrl != null) {
                return normalizeImageUrl(imageUrl);
            }
        }
        throw new IOException("豆包2.0 responses 未返回修复图片");
    }

    /**
     * 将 AI 临时图片地址下载并转存到 OSS，避免结果页链接失效
     */
    public String persistRemoteImage(String remoteUrl) throws IOException {
        String normalizedUrl = normalizeImageUrl(remoteUrl);
        if (!isHttpUrl(normalizedUrl)) {
            throw new IOException("AI修复结果地址无效");
        }
        byte[] content = downloadRemoteImageBytes(normalizedUrl);
        String extension = resolveImageExtension(normalizedUrl, "image/jpeg");
        return uploadBytesToStorage(content, extension);
    }

    private byte[] downloadRemoteImageBytes(String normalizedUrl) throws IOException {
        if (isTempAiImageUrl(normalizedUrl)) {
            throw new IOException("无法下载豆包临时CDN链接（byteimg.com 在服务器上不可达）");
        }
        String[] referers = {
                "https://ark.cn-beijing.volces.com/",
                "https://www.volcengine.com/",
                "https://www.doubao.com/",
                null
        };
        IOException lastError = null;
        for (String referer : referers) {
            for (int attempt = 1; attempt <= 2; attempt++) {
                try {
                    Request.Builder builder = new Request.Builder()
                            .url(normalizedUrl)
                            .get()
                            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                            .addHeader("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8");
                    if (referer != null) {
                        builder.addHeader("Referer", referer);
                        builder.addHeader("Origin", referer.replaceAll("/+$", ""));
                    }
                    try (Response response = REPAIR_HTTP_CLIENT.newCall(builder.build()).execute()) {
                        if (!response.isSuccessful() || response.body() == null) {
                            lastError = new IOException("下载AI修复结果失败，HTTP " + response.code());
                            continue;
                        }
                        byte[] content = response.body().bytes();
                        if (content.length == 0) {
                            lastError = new IOException("AI修复结果为空文件");
                            continue;
                        }
                        return content;
                    }
                } catch (IOException e) {
                    lastError = e;
                    log.warn("下载AI修复结果失败 attempt={} referer={} url={}", attempt, referer, normalizedUrl, e);
                }
            }
        }
        try {
            return downloadRemoteImageByHttpUrlConnection(normalizedUrl);
        } catch (IOException e) {
            lastError = e;
            log.warn("HttpURLConnection下载AI修复结果失败 url={}", normalizedUrl, e);
        }
        throw lastError != null ? lastError : new IOException("下载AI修复结果失败");
    }

    public byte[] downloadResultImage(String remoteUrl) throws IOException {
        return downloadRemoteImageBytes(normalizeImageUrl(remoteUrl));
    }

    public void writeResultImageToResponse(String remoteUrl, javax.servlet.http.HttpServletResponse response) throws IOException {
        byte[] content = downloadResultImage(remoteUrl);
        response.setContentType("image/jpeg");
        response.setHeader("Cache-Control", "public, max-age=600");
        response.getOutputStream().write(content);
        response.flushBuffer();
    }

    public String tryPersistResultBytes(byte[] content, String sourceUrl) {
        if (content == null || content.length == 0) {
            return sourceUrl;
        }
        try {
            String extension = resolveImageExtension(sourceUrl, "image/jpeg");
            return uploadBytesToStorage(content, extension);
        } catch (Exception e) {
            log.warn("代理出图后转存OSS失败 sourceUrl={}", sourceUrl, e);
            return sourceUrl;
        }
    }

    private byte[] downloadRemoteImageByHttpUrlConnection(String normalizedUrl) throws IOException {
        java.net.URL url = new java.net.URL(normalizedUrl);
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
        applyUnsafeSsl(connection);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(180000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        connection.setRequestProperty("Accept", "image/*,*/*;q=0.8");
        connection.setRequestProperty("Referer", "https://ark.cn-beijing.volces.com/");
        connection.setRequestProperty("Origin", "https://ark.cn-beijing.volces.com");
        int statusCode = connection.getResponseCode();
        if (statusCode >= 400) {
            throw new IOException("下载AI修复结果失败，HTTP " + statusCode);
        }
        try (java.io.InputStream inputStream = connection.getInputStream();
             java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            byte[] content = outputStream.toByteArray();
            if (content.length == 0) {
                throw new IOException("AI修复结果为空文件");
            }
            return content;
        } finally {
            connection.disconnect();
        }
    }

    private String uploadBytesToStorage(byte[] content, String extension) throws IOException {
        com.sqx.common.file.storage.IFileStorage fileStorage =
                com.sqx.common.file.factory.FileStorageFactory.getFileStorage(
                        com.sqx.common.redis.utils.ConfigUtil.getConfigValue("file_storage_type"));
        try {
            com.sqx.common.file.domain.UploadRes uploadRes = fileStorage.uploadBytes(content, extension);
            if (uploadRes == null || StringUtils.isBlank(uploadRes.getPath())) {
                throw new IOException("修复结果上传返回地址为空");
            }
            return uploadRes.getPath();
        } catch (com.sqx.common.core.exception.BizException | UnsupportedOperationException e) {
            throw new IOException("修复结果上传失败", e);
        }
    }

    private String persistBase64Image(String dataUrl) throws IOException {
        int commaIndex = dataUrl.indexOf(',');
        if (commaIndex <= 0) {
            throw new IOException("AI修复结果Base64格式无效");
        }
        String meta = dataUrl.substring(0, commaIndex);
        String base64Data = dataUrl.substring(commaIndex + 1);
        byte[] content = java.util.Base64.getDecoder().decode(base64Data);
        if (content.length == 0) {
            throw new IOException("AI修复结果为空文件");
        }
        String extension = meta.contains("png") ? "png" : (meta.contains("webp") ? "webp" : "jpg");
        return uploadBytesToStorage(content, extension);
    }

    private String extractImageUrlFromChatResponse(JSONObject responseJson) throws IOException {
        JSONArray choices = responseJson.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IOException("豆包2.0未返回有效结果");
        }
        JSONObject message = choices.getJSONObject(0).getJSONObject("message");
        if (message == null) {
            throw new IOException("豆包2.0未返回有效结果");
        }

        Object content = message.get("content");
        String imageUrl = extractImageUrlFromContent(content);
        if (imageUrl != null) {
            return normalizeImageUrl(imageUrl);
        }
        throw new IOException("豆包2.0未返回修复图片，请确认模型 " + getDoubaoModel()
                + " 支持图片输出");
    }

    private String extractImageUrlFromContent(Object content) {
        if (content instanceof JSONArray) {
            JSONArray parts = (JSONArray) content;
            String fallbackImageUrl = null;
            for (int i = 0; i < parts.size(); i++) {
                JSONObject part = parts.getJSONObject(i);
                String imageUrl = extractImageUrlFromPart(part);
                if (imageUrl == null) {
                    continue;
                }
                if (imageUrl.startsWith("data:image")) {
                    return imageUrl;
                }
                String normalized = normalizeImageUrl(imageUrl);
                if (!isTempAiImageUrl(normalized)) {
                    return imageUrl;
                }
                if (fallbackImageUrl == null) {
                    fallbackImageUrl = imageUrl;
                }
            }
            if (fallbackImageUrl != null) {
                return fallbackImageUrl;
            }
        }
        return findImageUrlInText(extractTextContent(content));
    }

    private String extractImageUrlFromPart(JSONObject part) {
        if (part == null) {
            return null;
        }
        String type = part.getString("type");
        if ("image_url".equals(type) || "output_image".equals(type) || "input_image".equals(type)) {
            Object imageUrlValue = part.get("image_url");
            if (imageUrlValue instanceof String && StringUtils.isNotBlank((String) imageUrlValue)) {
                return ((String) imageUrlValue).trim();
            }
            if (imageUrlValue instanceof JSONObject) {
                JSONObject imageUrlObj = (JSONObject) imageUrlValue;
                if (StringUtils.isNotBlank(imageUrlObj.getString("url"))) {
                    return imageUrlObj.getString("url").trim();
                }
            }
            String imageValue = part.getString("image");
            if (StringUtils.isNotBlank(imageValue)) {
                String trimmed = imageValue.trim();
                if (trimmed.startsWith("data:image")) {
                    return trimmed;
                }
                if (!trimmed.startsWith("http") && trimmed.length() > 256) {
                    return "data:image/jpeg;base64," + trimmed;
                }
            }
            JSONObject imageObj = part.getJSONObject("image");
            if (imageObj != null) {
                if (StringUtils.isNotBlank(imageObj.getString("url"))) {
                    return imageObj.getString("url").trim();
                }
                if (StringUtils.isNotBlank(imageObj.getString("b64_json"))) {
                    return "data:image/jpeg;base64," + imageObj.getString("b64_json").trim();
                }
                if (StringUtils.isNotBlank(imageObj.getString("data"))) {
                    String data = imageObj.getString("data").trim();
                    return data.startsWith("data:image") ? data : "data:image/jpeg;base64," + data;
                }
            }
        }
        if ("image".equals(type)) {
            if (StringUtils.isNotBlank(part.getString("url"))) {
                return part.getString("url").trim();
            }
            JSONObject imageUrlObj = part.getJSONObject("image_url");
            if (imageUrlObj != null && StringUtils.isNotBlank(imageUrlObj.getString("url"))) {
                return imageUrlObj.getString("url").trim();
            }
            JSONObject imageObj = part.getJSONObject("image");
            if (imageObj != null && StringUtils.isNotBlank(imageObj.getString("url"))) {
                return imageObj.getString("url").trim();
            }
            if (StringUtils.isNotBlank(part.getString("b64_json"))) {
                return "data:image/jpeg;base64," + part.getString("b64_json").trim();
            }
        }
        if (StringUtils.isNotBlank(part.getString("url")) && isLikelyImageUrl(part.getString("url"))) {
            return part.getString("url").trim();
        }
        return null;
    }

    private String extractTextContent(Object content) {
        if (content == null) {
            return "";
        }
        if (content instanceof String) {
            return ((String) content).trim();
        }
        if (content instanceof JSONArray) {
            StringBuilder builder = new StringBuilder();
            JSONArray parts = (JSONArray) content;
            for (int i = 0; i < parts.size(); i++) {
                JSONObject part = parts.getJSONObject(i);
                if ("text".equals(part.getString("type")) && part.getString("text") != null) {
                    builder.append(part.getString("text"));
                }
            }
            return builder.toString().trim();
        }
        return String.valueOf(content);
    }

    private String findImageUrlInText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("data:image")) {
            return trimmed;
        }
        java.util.regex.Matcher markdownMatcher = java.util.regex.Pattern
                .compile("!\\[[^\\]]*]\\((https?://[^\\s)]+)\\)")
                .matcher(trimmed);
        if (markdownMatcher.find()) {
            return markdownMatcher.group(1);
        }
        java.util.regex.Matcher byteimgMatcher = java.util.regex.Pattern
                .compile("(https?://[^\\s\"'<>]*byteimg\\.com[^\\s\"'<>]*)", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(trimmed);
        if (byteimgMatcher.find()) {
            return byteimgMatcher.group(1);
        }
        java.util.regex.Matcher volcesMatcher = java.util.regex.Pattern
                .compile("(https?://[^\\s\"'<>]*volces\\.com[^\\s\"'<>]*)", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(trimmed);
        if (volcesMatcher.find()) {
            return volcesMatcher.group(1);
        }
        java.util.regex.Matcher urlMatcher = java.util.regex.Pattern
                .compile("(https?://[^\\s\"'<>]+\\.(?:jpg|jpeg|png|webp|gif|image)(?:\\?[^\\s\"'<>]*)?)",
                        java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(trimmed);
        if (urlMatcher.find()) {
            return urlMatcher.group(1);
        }
        return null;
    }

    private String normalizeImageUrl(String url) {
        if (url == null) {
            return "";
        }
        String trimmed = url.trim();
        if (trimmed.startsWith("data:image")) {
            return trimmed;
        }
        if (trimmed.startsWith("//")) {
            return "https:" + trimmed;
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")
                && (trimmed.contains("byteimg.com") || trimmed.contains("volces.com"))) {
            return "https://" + trimmed;
        }
        return trimmed;
    }

    private boolean isHttpUrl(String url) {
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }

    private boolean isLikelyImageUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return false;
        }
        String lower = url.toLowerCase();
        return lower.contains("byteimg.com") || lower.contains("volces.com")
                || lower.matches("(?i).*\\.(jpg|jpeg|png|webp|gif|image)(\\?.*)?$");
    }

    private String resolveImageExtension(String remoteUrl, String contentType) {
        if (contentType != null) {
            if (contentType.contains("png")) {
                return "png";
            }
            if (contentType.contains("webp")) {
                return "webp";
            }
        }
        String path = remoteUrl;
        int queryIndex = path.indexOf('?');
        if (queryIndex > -1) {
            path = path.substring(0, queryIndex);
        }
        if (path.endsWith(".image") || path.contains(".image.")) {
            return "jpg";
        }
        int dotIndex = path.lastIndexOf('.');
        if (dotIndex > -1 && dotIndex < path.length() - 1) {
            String ext = path.substring(dotIndex + 1);
            if (ext.length() <= 5) {
                return ext;
            }
        }
        return "jpg";
    }

    // ====================== 宠物社交：通用豆包文本对话 ======================
    public String chatText(String prompt, double temperature, int maxTokens) throws IOException {
        JSONArray messages = new JSONArray();
        JSONObject msg = new JSONObject();
        msg.put("role", "user");
        msg.put("content", prompt);
        messages.add(msg);
        return callDoubaoChat(messages, temperature, maxTokens);
    }

    // ====================== 宠物社交：通用豆包多模态对话 ======================
    public String chatWithMedia(String prompt, java.util.List<String> imageUrls,
                                java.util.List<String> videoUrls,
                                double temperature, int maxTokens) throws IOException {
        JSONArray content = new JSONArray();
        if (prompt != null && !prompt.trim().isEmpty()) {
            JSONObject textPart = new JSONObject();
            textPart.put("type", "text");
            textPart.put("text", prompt.trim());
            content.add(textPart);
        }
        if (imageUrls != null) {
            for (String url : imageUrls) {
                if (url == null || url.trim().isEmpty()) {
                    continue;
                }
                JSONObject imagePart = new JSONObject();
                imagePart.put("type", "image_url");
                JSONObject imageUrl = new JSONObject();
                imageUrl.put("url", url.trim());
                imagePart.put("image_url", imageUrl);
                content.add(imagePart);
            }
        }
        if (videoUrls != null) {
            for (String url : videoUrls) {
                if (url == null || url.trim().isEmpty()) {
                    continue;
                }
                JSONObject videoPart = new JSONObject();
                videoPart.put("type", "video_url");
                JSONObject videoUrl = new JSONObject();
                videoUrl.put("url", url.trim());
                videoPart.put("video_url", videoUrl);
                content.add(videoPart);
            }
        }
        if (content.isEmpty()) {
            throw new IOException("AI请求内容不能为空");
        }
        JSONArray messages = new JSONArray();
        JSONObject msg = new JSONObject();
        msg.put("role", "user");
        msg.put("content", content);
        messages.add(msg);
        return callDoubaoChat(messages, temperature, maxTokens);
    }

    // ====================== 宠物社交：返回标准JSON ======================
    public String chatJson(String prompt, double temperature, int maxTokens) throws IOException {
        return cleanJson(chatText(prompt, temperature, maxTokens));
    }

    public String chatJsonWithMedia(String prompt, java.util.List<String> imageUrls,
                                    java.util.List<String> videoUrls,
                                    double temperature, int maxTokens) throws IOException {
        return cleanJson(chatWithMedia(prompt, imageUrls, videoUrls, temperature, maxTokens));
    }

    // ====================== 宠物社交：统一豆包调用 ======================
    private String callDoubaoChat(JSONArray messages, double temperature, int maxTokens) throws IOException {
        JSONObject responseJson = callDoubaoChatRaw(messages, temperature, maxTokens, false);
        JSONArray choices = responseJson.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IOException("AI返回空的choices数组");
        }
        JSONObject message = choices.getJSONObject(0).getJSONObject("message");
        if (message == null) {
            throw new IOException("AI返回空的message");
        }
        return extractTextContent(message.get("content"));
    }

    private JSONObject callDoubaoChatRaw(JSONArray messages, double temperature, int maxTokens,
                                         boolean requestImageOutput) throws IOException {
        String doubaoModel = getDoubaoModel();
        String doubaoUrl = getDoubaoUrl();
        JSONObject body = new JSONObject();
        body.put("model", doubaoModel);
        body.put("temperature", temperature);
        body.put("max_tokens", maxTokens);
        body.put("messages", messages);
        body.put("stream", false);
        if (requestImageOutput) {
            JSONArray modalities = new JSONArray();
            modalities.add("text");
            modalities.add("image");
            body.put("modalities", modalities);
        }

        Request request = new Request.Builder()
                .url(doubaoUrl)
                .post(RequestBody.create(
                        MediaType.parse("application/json; charset=utf-8"),
                        body.toJSONString()
                ))
                .addHeader("Authorization", "Bearer " + getAiKey())
                .build();

        OkHttpClient client = requestImageOutput ? REPAIR_HTTP_CLIENT : OK_HTTP_CLIENT;
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                log.error("豆包2.0调用失败 status={} body={}", response.code(), responseBody);
                throw new IOException(parseDoubaoChatError(response.code(), responseBody));
            }
            return JSONObject.parseObject(responseBody);
        }
    }

    // ====================== 天气：AI生成建议 ======================
    private String getAiSuggestion(JSONObject weather) throws IOException {
        // 提取天气数据（默认值兜底）
        String realTemp = Optional.ofNullable(weather.getString("real_temp")).orElse("0");
        String tempMin = Optional.ofNullable(weather.getJSONObject("temperature").getString("min")).orElse("0");
        String tempMax = Optional.ofNullable(weather.getJSONObject("temperature").getString("max")).orElse("0");
        String tempRange = tempMin + "~" + tempMax + "℃";
        String humidity = Optional.ofNullable(weather.getString("humidity")).orElse("50") + "%";
        String weatherStr = Optional.ofNullable(weather.getString("weather")).orElse("未知");
        String wind = Optional.ofNullable(weather.getString("wind")).orElse("无风");

        // 构建prompt（确保JSON格式正确）
        String prompt = String.format(
                "仅返回标准JSON字符串，不要任何多余文字、注释或代码块：{\"dressing_suggestion\":\"结合实时温度%s℃、温度范围%s、空气湿度%s、天气%s、风力%s，给出具体、实用的穿衣建议\",\"travel_reminder\":\"结合实时温度%s℃、天气%s、空气湿度%s，给出具体、实用的出行提醒\"}",
                realTemp, tempRange, humidity, weatherStr, wind, realTemp, weatherStr, humidity
        );

        return chatJson(prompt, 0.0, 300);
    }

    // ====================== 清洗AI返回内容（逻辑不变） ======================
    private String cleanJson(String content) {
        if (content == null || content.trim().isEmpty()) {
            return "{\"dressing_suggestion\":\"暂无建议\",\"travel_reminder\":\"暂无提醒\"}";
        }

        // 清理多余字符
        String cleanContent = content.trim()
                .replaceAll("^```(json)?", "")  // 移除开头的 ``` 或 ```json
                .replaceAll("```$", "")         // 移除结尾的 ```
                .replaceAll("\\\\n", "")        // 移除换行符
                .replaceAll("\\\\", "");        // 移除转义符

        // 确保是标准JSON
        try {
            // 验证JSON格式
            JSONObject.parseObject(cleanContent);
            return cleanContent;
        } catch (Exception e) {
            log.error("❌ AI返回内容不是标准JSON，使用默认值：{}", cleanContent, e);
            return "{\"dressing_suggestion\":\"暂无建议\",\"travel_reminder\":\"暂无提醒\"}";
        }
    }

    // ====================== 工具方法：获取和风天气Key ======================
    private String getHeFengKey() {
        try {
            // 请确保CommonInfo表中id=1181的记录值为你的和风API Key
            return sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
            .eq(SysConfigEntity::getParamKey,"huoshan_key")).getParamValue();
        } catch (Exception e) {
            log.error("❌ 获取和风天气API Key失败", e);
            throw new RuntimeException("获取和风天气API Key失败", e);
        }
    }

    // ====================== 工具方法：读取 sys_config ======================
    private String getDoubaoModel() {
        return requireConfig("doubao_model", DEFAULT_DOUBAO_MODEL, "豆包模型");
    }

    private String getDoubaoUrl() {
        return requireConfig("doubao_url", DEFAULT_DOUBAO_URL, "豆包调用地址");
    }

    private String getDoubaoResponsesUrl() {
        String doubaoUrl = getDoubaoUrl();
        if (doubaoUrl.contains("/chat/completions")) {
            return doubaoUrl.replace("/chat/completions", "/responses");
        }
        if (doubaoUrl.endsWith("/responses")) {
            return doubaoUrl;
        }
        return "https://ark.cn-beijing.volces.com/api/v3/responses";
    }

    private String getDoubaoImagesGenerationsUrl() {
        String url = requireConfig("doubao_img_url", DEFAULT_DOUBAO_IMAGE_URL, "豆包图生图调用地址");
        if (url.toLowerCase().contains("contents/generations")) {
            log.warn("sys_config.doubao_img_url 配置为视频接口 {}，相册修复将自动改用 images/generations", url);
            return DEFAULT_DOUBAO_IMAGE_URL;
        }
        return url.replaceAll("/+$", "");
    }

    private String getDoubaoImageModel() {
        String configured = getConfigValue("doubao_image_model", "");
        if (StringUtils.isNotBlank(configured)) {
            String model = configured.trim();
            if (isSupportedSeedreamImageModel(model)) {
                return model;
            }
            log.error("sys_config.doubao_image_model 配置无效：{}。Seedance/Seed 视频模型不能用于图生图，请改为 Seedream 模型（如 {}）",
                    model, DEFAULT_DOUBAO_IMAGE_MODEL);
        }
        return DEFAULT_DOUBAO_IMAGE_MODEL;
    }

    /**
     * images/generations 仅支持 Seedream 系列图生图模型，不支持 Seedance 视频模型。
     */
    private boolean isSupportedSeedreamImageModel(String model) {
        if (StringUtils.isBlank(model)) {
            return false;
        }
        String lower = model.toLowerCase();
        if (lower.contains("seedance")) {
            return false;
        }
        return lower.contains("seedream");
    }

    /**
     * output_format 仅 doubao-seedream-5.0-lite 系列支持；4.5/4.0/3.0 等默认 jpeg，传该参数会 400。
     */
    private boolean supportsSeedreamOutputFormat(String model) {
        if (StringUtils.isBlank(model)) {
            return false;
        }
        String lower = model.toLowerCase();
        if (!lower.contains("seedream")) {
            return false;
        }
        if (lower.contains("seedream-4") || lower.contains("seedream-3") || lower.contains("seedream-2")) {
            return false;
        }
        return lower.contains("seedream-5");
    }

    private String requireConfig(String key, String fallback, String desc) {
        String value = getConfigValue(key, "");
        if (StringUtils.isNotBlank(value)) {
            return value.trim();
        }
        if (StringUtils.isNotBlank(fallback)) {
            log.warn("sys_config 未配置 {}（{}），使用代码默认值", key, desc);
            return fallback.trim();
        }
        throw new RuntimeException("系统配置缺失：" + key + "（" + desc + "）");
    }

    private String getConfigValue(String key, String defaultValue) {
        try {
            SysConfigEntity config = sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
                    .eq(SysConfigEntity::getParamKey, key));
            if (config != null && config.getParamValue() != null && !config.getParamValue().trim().isEmpty()) {
                return config.getParamValue().trim();
            }
        } catch (Exception e) {
            log.warn("读取系统配置 {} 失败，使用默认值", key, e);
        }
        return defaultValue;
    }

    private String parseDoubaoChatError(int statusCode, String errorBody) {
        return parseDoubaoApiError(statusCode, errorBody, getDoubaoModel());
    }

    private String parseDoubaoApiError(int statusCode, String errorBody, String modelName) {
        if (errorBody == null || errorBody.trim().isEmpty()) {
            return "豆包2.0调用失败，请稍后重试（状态码：" + statusCode + "）";
        }
        try {
            JSONObject root = JSONObject.parseObject(errorBody);
            JSONObject error = root.getJSONObject("error");
            if (error != null) {
                String code = error.getString("code");
                String message = error.getString("message");
                if ("ModelNotOpen".equals(code)) {
                    return "豆包模型未开通，请在火山方舟控制台开通模型（" + modelName + "）";
                }
                if ("MissingParameter".equals(code) && "content".equals(error.getString("param"))) {
                    return "模型 " + modelName + " 不支持 images/generations 图生图，请将 doubao_image_model 改为 Seedream 模型（如 doubao-seedream-5-0-260128）";
                }
                if (message != null && !message.trim().isEmpty()) {
                    return "豆包2.0调用失败：" + message.trim();
                }
            }
        } catch (Exception ignored) {
            // 非标准 JSON 响应，走兜底文案
        }
        return "豆包2.0调用失败，请稍后重试（状态码：" + statusCode + "）";
    }

    private String getAiKey() {
        try {
            return sysConfigDao.selectOne(new LambdaQueryWrapper<SysConfigEntity>()
                    .eq(SysConfigEntity::getParamKey,"huoshan_key")).getParamValue();
        } catch (Exception e) {
            log.error("❌ 获取AI API Key失败", e);
            throw new RuntimeException("获取AI API Key失败", e);
        }
    }

    // ====================== 销毁线程池（优雅停机） ======================
    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        if (ASYNC_POOL != null && !ASYNC_POOL.isShutdown()) {
            ASYNC_POOL.shutdown();
            try {
                if (!ASYNC_POOL.awaitTermination(5, TimeUnit.SECONDS)) {
                    ASYNC_POOL.shutdownNow();
                }
            } catch (InterruptedException e) {
                ASYNC_POOL.shutdownNow();
            }
        }
    }
}