/*
 * =============================================================================
 * 文件：sys/mapper/SysRoleMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：sys_role 角色表 Mapper。
 * =============================================================================
 */
package agentx.sys.mapper;

import agentx.sys.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * sys_role 表 Mapper，提供角色单表 CRUD。
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}
