/*
 * =============================================================================
 * 文件：domain/vo/ConversationPage.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：会话列表分页结果：当前页会话、总数、页码、页大小和是否有更多。
 * =============================================================================
 */
package agentx.domain.vo;

import java.util.List;

/**
 * 会话列表分页响应。
 *
 * @param conversations 当前页的会话列表
 * @param total         全部会话总数（不是消息轮数）
 * @param page          当前页码（0-based）
 * @param size          每页大小
 * @param hasMore       是否还有更多
 */
public record ConversationPage(List<ConversationVO> conversations,
                               int total,
                               int page,
                               int size,
                               boolean hasMore) {

    /**
     * 无数据时返回一个合法的空分页对象。
     */
    public static ConversationPage empty(int page, int size) {
        return new ConversationPage(List.of(), 0, page, size, false);
    }
}
