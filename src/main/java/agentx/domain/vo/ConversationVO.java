/*
 * =============================================================================
 * 文件：domain/vo/ConversationVO.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：会话列表项：会话 ID、标题、轮数、创建和最近活跃时间。
 * =============================================================================
 */
package agentx.domain.vo;

import java.time.LocalDateTime;

/**
 * 会话列表项（侧栏展示）。
 *
 * @param conversationId 会话 id
 * @param title          会话标题（取首轮问题，超长截断）
 * @param messageCount   该会话的问答轮数
 * @param createdAt      首轮创建时间
 * @param lastActiveAt   末轮创建时间
 */
public record ConversationVO(String conversationId,
                             String title,
                             int messageCount,
                             LocalDateTime createdAt,
                             LocalDateTime lastActiveAt) {
}
