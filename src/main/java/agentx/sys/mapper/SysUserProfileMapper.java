/*
 * =============================================================================
 * 文件：sys/mapper/SysUserProfileMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：user_profile 用户档案表 Mapper。
 * =============================================================================
 */
package agentx.sys.mapper;

import agentx.sys.entity.SysUserProfile;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * user_profile 表 Mapper，提供用户档案单表 CRUD。
 */
@Mapper
public interface SysUserProfileMapper extends BaseMapper<SysUserProfile> {
}
