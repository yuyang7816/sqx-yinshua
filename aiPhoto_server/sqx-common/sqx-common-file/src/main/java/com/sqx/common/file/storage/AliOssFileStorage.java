package com.sqx.common.file.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.file.domain.UploadParam;
import com.sqx.common.file.domain.UploadRes;
import com.sqx.common.file.enums.FileError;
import com.sqx.common.file.utils.FileUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * @author chengming
 * @since 2025/1/17
 */
@Slf4j
public class AliOssFileStorage implements IFileStorage {

    @Override
    public UploadRes upload(MultipartFile file) {
        // 设置 OSS Endpoint 和 Bucket 名称
        String endpoint = ConfigUtil.getConfigValue("file_endpoint");;
        String bucketName = ConfigUtil.getConfigValue("file_bucket");
        String accessKeyId = ConfigUtil.getConfigValue("file_ali_oss_accessKeyId");
        String secretAccessKey = ConfigUtil.getConfigValue("file_ali_oss_secretAccessKey");

        // 文件上传路径  yyyy/MM/dd/name（OSS 对象键统一使用 /）
        String extension = FileUtil.getFileExtension(file.getOriginalFilename());
        String fileName = buildObjectKey(extension);

        // 创建 OSSClient 实例
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, secretAccessKey);
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, fileName, new ByteArrayInputStream(file.getBytes()));
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            log.info("文件上传成功, eTag: {}", result.getETag());
        } catch (OSSException oe) {
            log.error("文件上传失败, 错误信息{}", oe.getErrorMessage());
            log.error("Request ID: {}", oe.getRequestId());
            log.error("Host ID: {}", oe.getHostId());
            throw new BizException(FileError.UPLOAD_FAILED);
        } catch (IOException e) {
            log.error("文件读取失败: {}", e.getMessage());
            throw new BizException(FileError.UPLOAD_FAILED);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }

        String domain = resolveAccessDomain(endpoint, bucketName);
        UploadRes res = new UploadRes();
        res.setPath(domain + "/" + fileName);
        return res;
    }

    private String buildObjectKey(String extension) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                + "/"
                + UUID.randomUUID()
                + "."
                + extension;
    }

    @Override
    public UploadRes uploadBytes(byte[] content, String extension) {
        if (content == null || content.length == 0) {
            throw new BizException(FileError.NONSUPPORT_EMPTY_FILE);
        }
        String safeExtension = StringUtils.isBlank(extension) ? "jpg" : extension.replace(".", "");
        String fileName = buildObjectKey(safeExtension);

        String endpoint = ConfigUtil.getConfigValue("file_endpoint");
        String bucketName = ConfigUtil.getConfigValue("file_bucket");
        String accessKeyId = ConfigUtil.getConfigValue("file_ali_oss_accessKeyId");
        String secretAccessKey = ConfigUtil.getConfigValue("file_ali_oss_secretAccessKey");

        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, secretAccessKey);
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, fileName, new ByteArrayInputStream(content));
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            log.info("AI修复结果转存成功, eTag: {}", result.getETag());
        } catch (OSSException oe) {
            log.error("AI修复结果转存失败, 错误信息{}", oe.getErrorMessage());
            throw new BizException(FileError.UPLOAD_FAILED);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }

        String domain = resolveAccessDomain(endpoint, bucketName);
        UploadRes res = new UploadRes();
        res.setPath(domain + "/" + fileName);
        res.setRelativePath(fileName);
        res.setExtension(safeExtension);
        res.setSize((long) content.length);
        return res;
    }

    /**
     * 优先使用 CDN 域名；未配置或配置为 OSS 区域 endpoint 时回退为 https://{bucket}.{endpoint}
     */
    private String resolveAccessDomain(String endpoint, String bucketName) {
        String domain = ConfigUtil.getConfigValueOrDefault("file_cdn_domain");
        if (StringUtils.isNotBlank(domain)) {
            domain = domain.endsWith("/") ? domain.substring(0, domain.length() - 1) : domain;
            if (isValidOssAccessDomain(domain, bucketName)) {
                return domain;
            }
            log.warn("file_cdn_domain 配置无效：{}，请使用 https://{bucket}.oss-cn-xxx.aliyuncs.com 或自定义 CDN 域名，已回退 bucket 默认访问地址", domain);
        }
        String host = endpoint.replaceFirst("^https?://", "").replaceAll("/+$", "");
        return "https://" + bucketName + "." + host;
    }

    /**
     * 拒绝仅配置 OSS 区域 endpoint（如 https://oss-cn-beijing.aliyuncs.com），该类地址无法直接访问对象。
     */
    private boolean isValidOssAccessDomain(String domain, String bucketName) {
        if (StringUtils.isBlank(domain)) {
            return false;
        }
        String host = domain.replaceFirst("^https?://", "").replaceAll("/+$", "").toLowerCase();
        if (host.matches("^oss-[a-z0-9-]+\\.aliyuncs\\.com$")) {
            return false;
        }
        if (StringUtils.isNotBlank(bucketName) && host.startsWith(bucketName.toLowerCase() + ".")) {
            return true;
        }
        return StringUtils.isNotBlank(host) && host.contains(".");
    }

    @Override
    public UploadRes upload(UploadParam uploadParam) {
        String extension = FileUtil.getFileExtension(uploadParam.getFileName());
        String fileName = buildObjectKey(extension);

        // 创建 OSSClient 实例
        OSS ossClient = new OSSClientBuilder().build(uploadParam.getEndpoint(), uploadParam.getAccessKeyId(), uploadParam.getSecretAccessKey());
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(uploadParam.getBucket(), fileName, uploadParam.getInputStream());
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            log.info("文件上传成功, eTag: {}", result.getETag());
        } catch (OSSException oe) {
            log.error("文件上传失败, 错误信息{}", oe.getErrorMessage());
            log.error("Request ID: {}", oe.getRequestId());
            log.error("Host ID: {}", oe.getHostId());
            throw new BizException(FileError.UPLOAD_FAILED);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }

        UploadRes res = new UploadRes();
        res.setPath(fileName);
        return res;
    }
}
