/*
 * =============================================================================
 * 文件：sys/mapper/SysUserMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：sys_user 用户表 Mapper。
 * =============================================================================
 */
package agentx.sys.mapper;

import agentx.sys.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * sys_user 表 Mapper，提供用户单表 CRUD。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
