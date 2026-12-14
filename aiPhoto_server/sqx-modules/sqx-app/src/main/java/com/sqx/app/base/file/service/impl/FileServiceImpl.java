package com.sqx.app.base.file.service.impl;

import com.sqx.app.base.file.service.FileService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.file.domain.UploadRes;
import com.sqx.common.file.factory.FileStorageFactory;
import com.sqx.common.file.storage.IFileStorage;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * @author chengming
 * @since 2025/4/29
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    private static final Set<String> ALLOWED_HOST_SUFFIXES = new HashSet<>(Arrays.asList(
            ".aliyuncs.com",
            ".xianmaxiong.com",
            ".xianmxkj.com",
            ".mianyuuiju.com",
            ".qlogo.cn"
    ));

    @Override
    public Result<UploadRes> upload(MultipartFile file) {
        String fileStorageType = ConfigUtil.getConfigValue("file_storage_type");
        IFileStorage fileStorage = FileStorageFactory.getFileStorage(fileStorageType);
        UploadRes uploadRes = fileStorage.upload(file);

        return Result.success(uploadRes);
    }

    @Override
    public void proxyImage(String url, HttpServletResponse response) throws IOException {
        String normalizedUrl = normalizeRemoteUrl(url);
        if (!isAllowedRemoteUrl(normalizedUrl)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "不允许代理该图片地址");
            return;
        }
        try {
            byte[] content = downloadRemoteImage(normalizedUrl);
            response.setContentType(resolveContentType(normalizedUrl));
            response.setHeader("Cache-Control", "public, max-age=600");
            response.getOutputStream().write(content);
            response.flushBuffer();
        } catch (Exception e) {
            log.warn("代理远程图片失败 url={}", normalizedUrl, e);
            response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "图片下载失败");
        }
    }

    private String normalizeRemoteUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return "";
        }
        String trimmed = url.trim();
        if (trimmed.startsWith("//")) {
            return "https:" + trimmed;
        }
        return trimmed;
    }

    private boolean isAllowedRemoteUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return false;
        }
        try {
            URI uri = URI.create(url);
            String scheme = StringUtils.defaultString(uri.getScheme()).toLowerCase(Locale.ROOT);
            if (!"http".equals(scheme) && !"https".equals(scheme)) {
                return false;
            }
            String host = StringUtils.defaultString(uri.getHost()).toLowerCase(Locale.ROOT);
            if (StringUtils.isBlank(host) || isPrivateOrLocalHost(host)) {
                return false;
            }
            if (matchesAllowedHost(host)) {
                return true;
            }
            String cdnDomain = ConfigUtil.getConfigValueOrDefault("file_cdn_domain");
            if (StringUtils.isNotBlank(cdnDomain) && host.equals(extractHost(cdnDomain))) {
                return true;
            }
            String endpoint = ConfigUtil.getConfigValueOrDefault("file_endpoint");
            String bucketName = ConfigUtil.getConfigValueOrDefault("file_bucket");
            if (StringUtils.isNotBlank(endpoint) && StringUtils.isNotBlank(bucketName)) {
                String endpointHost = extractHost(endpoint);
                String bucketHost = (bucketName + "." + endpointHost).toLowerCase(Locale.ROOT);
                if (host.equals(bucketHost)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.warn("校验远程图片地址失败 url={}", url, e);
            return false;
        }
    }

    private boolean matchesAllowedHost(String host) {
        for (String suffix : ALLOWED_HOST_SUFFIXES) {
            if (host.equals(suffix.substring(1)) || host.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }

    private String extractHost(String value) {
        if (StringUtils.isBlank(value)) {
            return "";
        }
        String normalized = value.trim();
        if (!normalized.contains("://")) {
            normalized = "https://" + normalized;
        }
        return URI.create(normalized).getHost().toLowerCase(Locale.ROOT);
    }

    private boolean isPrivateOrLocalHost(String host) {
        if ("localhost".equals(host) || host.endsWith(".local")) {
            return true;
        }
        if (host.matches("^\\d{1,3}(\\.\\d{1,3}){3}$")) {
            try {
                InetAddress address = InetAddress.getByName(host);
                return address.isAnyLocalAddress()
                        || address.isLoopbackAddress()
                        || address.isLinkLocalAddress()
                        || address.isSiteLocalAddress();
            } catch (Exception e) {
                return true;
            }
        }
        return false;
    }

    private byte[] downloadRemoteImage(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        connection.setRequestProperty("Accept", "image/*,*/*;q=0.8");
        int statusCode = connection.getResponseCode();
        if (statusCode >= 400) {
            throw new IOException("下载远程图片失败，HTTP " + statusCode);
        }
        try (InputStream inputStream = connection.getInputStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }
            byte[] content = outputStream.toByteArray();
            if (content.length == 0) {
                throw new IOException("下载远程图片失败，内容为空");
            }
            return content;
        } finally {
            connection.disconnect();
        }
    }

    private String resolveContentType(String url) {
        String lowerUrl = url.toLowerCase(Locale.ROOT);
        if (lowerUrl.contains(".png")) {
            return "image/png";
        }
        if (lowerUrl.contains(".webp")) {
            return "image/webp";
        }
        if (lowerUrl.contains(".gif")) {
            return "image/gif";
        }
        return "image/jpeg";
    }
}
