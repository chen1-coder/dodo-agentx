/*
 * =============================================================================
 * 文件：sys/mapper/SysUserRoleMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：sys_user_role 用户-角色关联表 Mapper。
 * =============================================================================
 */
package agentx.sys.mapper;

import agentx.sys.entity.SysUserRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * sys_user_role 表 Mapper。
 * <p>
 * 该表使用 userId + roleId 联合主键，更新/删除均通过条件包装器完成，
 * 不使用按单主键的 selectById / updateById。
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}
