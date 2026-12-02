/*
 * =============================================================================
 * 文件：sys/mapper/SysDeptMapper.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：sys_dept 部门表 Mapper。
 * =============================================================================
 */
package agentx.sys.mapper;

import agentx.sys.entity.SysDept;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * sys_dept 表 Mapper，提供部门单表 CRUD。
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {
}
