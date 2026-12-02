/*
 * =============================================================================
 * 文件：mapper/AgentxSessionMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：agentx_session 会话消息状态表 Mapper。
 * =============================================================================
 */
package agentx.mapper;

import agentx.domain.entities.AgentxSession;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * agentx_session 表 Mapper。
 * <p>
 * 按 conversation_id + state_key 组织消息状态，历史回放时按
 * item_index 顺序还原消息链。
 */
@Mapper
public interface AgentxSessionMapper extends BaseMapper<AgentxSession> {
}
