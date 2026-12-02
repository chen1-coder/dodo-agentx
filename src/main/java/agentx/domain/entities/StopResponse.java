/*
 * =============================================================================
 * 文件：domain/entities/StopResponse.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：中断接口响应：会话 ID、是否中断成功和是否存在可恢复状态。
 * =============================================================================
 */
package agentx.domain.entities;

/**
 * /agent/stop 响应体。
 *
 * @param conversationId     被中断的会话 ID
 * @param stopped            中断指令是否已触发
 * @param hasInterruptState  是否已持久化可恢复的中断快照
 */
public record StopResponse(String conversationId, boolean stopped, boolean hasInterruptState) {
}
