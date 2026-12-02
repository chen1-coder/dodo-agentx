/*
 * =============================================================================
 * 文件：mapper/AgentxConversationMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：agentx_conversation 会话调用边界表 Mapper。
 * =============================================================================
 */
package agentx.mapper;

import agentx.domain.entities.AgentxConversation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * agentx_conversation 表 Mapper。
 * <p>
 * 每次 Agent 调用写入一行，用于会话列表聚合和历史回放的轮次边界。
 */
@Mapper
public interface AgentxConversationMapper extends BaseMapper<AgentxConversation> {
}
