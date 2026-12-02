/*
 * =============================================================================
 * 文件：domain/vo/ConversationDetailVO.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：会话详情：会话 ID 和按时间排序的问答轮次。
 * =============================================================================
 */
package agentx.domain.vo;

import java.util.List;

/**
 * 会话详情（点击历史会话后加载，包含所有轮次）。
 *
 * @param conversationId 会话 id
 * @param messages       按时间排序的问答轮次
 */
public record ConversationDetailVO(String conversationId,
                                   List<SessionMessageVO> messages) {
}
