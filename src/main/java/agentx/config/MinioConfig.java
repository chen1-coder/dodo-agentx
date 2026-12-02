/*
 * =============================================================================
 * 文件：config/MinioConfig.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：MinIO 客户端配置：按 endpoint 和凭证构建 MinioClient。
 * =============================================================================
 */
package agentx.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 客户端配置。
 */
@Configuration
public class MinioConfig {

    @Bean
    public MinioClient minioClient(
            @Value("${minio.endpoint}") String endpoint,
            @Value("${minio.access-key}") String accessKey,
            @Value("${minio.secret-key}") String secretKey) {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
