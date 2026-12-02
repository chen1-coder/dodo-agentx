/*
 * =============================================================================
 * 文件：service/MinioService.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：MinIO 文件存储服务：确保 bucket 存在，提供上传、下载和删除。
 * =============================================================================
 */
package agentx.service;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * MinIO 文件存储服务。
 * 桶策略：publicRead（图表 / 上传文件都通过 URL 直接访问，与 dodo-agent 一致）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.bucket-name}")
    private String bucketName;

    /**
     * 启动时确保 bucket 存在；首次创建时写入公开读桶策略，
     * 让图表和上传文件能通过 URL 直接访问。
     */
    public void ensureBucket() {
        try {
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                // 仅允许匿名 GetObject，写入仍需凭证，适合展示图表/预览附件
                String policy = "{\"Version\":\"2012-10-17\",\"Statement\":[{\"Effect\":\"Allow\",\"Principal\":{\"AWS\":[\"*\"]},\"Action\":[\"s3:GetObject\"],\"Resource\":[\"arn:aws:s3:::" + bucketName + "/*\"]}]}";
                minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                        .bucket(bucketName).config(policy).build());
                log.info("[dodo-agentx] MinIO bucket 创建完成: {}", bucketName);
            }
        } catch (Exception e) {
            log.error("[dodo-agentx] MinIO bucket 检查/创建失败: {}", e.getMessage(), e);
            throw new RuntimeException("MinIO 初始化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 上传文件并返回可直接访问的完整 URL。
     *
     * @param file       上传的 MultipartFile
     * @param objectName 对象存储中的 object key
     */
    public String uploadFile(MultipartFile file, String objectName) throws Exception {
        ensureBucket();
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build());
        // 统一拼出 endpoint/bucket/object 格式的 URL
        String cleanEndpoint = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        return String.format("%s/%s/%s", cleanEndpoint, bucketName, objectName);
    }

    /**
     * 下载文件流；调用方负责关闭返回的响应。
     */
    public InputStream downloadFile(String objectName) throws Exception {
        GetObjectResponse response = minioClient.getObject(GetObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .build());
        return response;
    }

    /**
     * 删除指定对象。
     */
    public void deleteFile(String objectName) throws Exception {
        minioClient.removeObject(RemoveObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .build());
    }
}
