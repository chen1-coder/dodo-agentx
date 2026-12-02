/*
 * =============================================================================
 * 文件：mapper/AgentxFileMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：agentx_file 上传附件表 Mapper。
 * =============================================================================
 */
package agentx.mapper;

import agentx.domain.entities.AgentxFile;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * agentx_file 表 Mapper。
 * <p>
 * 负责上传附件的单表访问；文件与会话、会话轮次的关联由
 * {@link agentx.service.FileManageService} 使用 UpdateWrapper 批量完成。
 */
@Mapper
public interface AgentxFileMapper extends BaseMapper<AgentxFile> {
}
