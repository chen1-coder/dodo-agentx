/*
 * =============================================================================
 * 文件：mapper/AgentxSkillMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：agentx_skill 技能表 Mapper。
 * =============================================================================
 */
package agentx.mapper;

import agentx.domain.entities.AgentxSkill;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * agentx_skill 表 Mapper。
 * <p>
 * 继承 MyBatis-Plus 的 BaseMapper 后，单表 CRUD 无需手写 SQL；
 * 具体业务查询由 {@link agentx.skill.SkillManager} 用 LambdaQueryWrapper 完成。
 */
@Mapper
public interface AgentxSkillMapper extends BaseMapper<AgentxSkill> {
}
