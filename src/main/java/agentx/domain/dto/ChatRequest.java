/*
 * =============================================================================
 * 文件：domain/dto/ChatRequest.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：流式问答请求体：问题、会话 ID、联网开关和附件 ID 列表。
 * =============================================================================
 */
package agentx.domain.dto;

import java.util.List;

/**
 * /agent/stream 请求体。
 *
 * @param query          用户问题
 * @param conversationId 会话 id
 * @param online         是否开启联网搜索
 * @param fileIds        关联文档 id 列表
 */
public record ChatRequest(
        String query,
        String conversationId,
        Boolean online,
        List<String> fileIds
) {
}
