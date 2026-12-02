/*
 * =============================================================================
 * 文件：domain/dto/BirdEvalResponse.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：BIRD 评测响应：是否成功、生成的 SQL、错误和耗时。
 * =============================================================================
 */
package agentx.domain.dto;

/**
 * BIRD 评测单题响应。
 */
public record BirdEvalResponse(
        boolean success,
        String sql,
        String error,
        long durationMs
) {
}
