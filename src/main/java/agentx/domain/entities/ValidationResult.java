/*
 * =============================================================================
 * 文件：domain/entities/ValidationResult.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：SQL 校验结果：是否通过、失败原因和注入 LIMIT 后的安全 SQL。
 * =============================================================================
 */
package agentx.domain.entities;

/**
 * SQL 安全校验结果。
 *
 * @param valid   是否通过
 * @param reason  失败原因（可回给 LLM）；成功时为 "OK"
 * @param safeSql 通过时的安全 SQL（已注入/截断 LIMIT）；失败时为 null
 */
public record ValidationResult(boolean valid,
                               String reason,
                               String safeSql) {
}
