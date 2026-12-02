/*
 * =============================================================================
 * 文件：sys/service/RoleService.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：角色查询服务：返回启用状态的角色列表供前端选择。
 * =============================================================================
 */
package agentx.sys.service;

import agentx.sys.entity.SysRole;
import agentx.sys.mapper.SysRoleMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色服务（只读列表，不做角色 CRUD）。
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private static final String STATUS_ACTIVE = "ACTIVE";

    private final SysRoleMapper sysRoleMapper;

    /**
     * 查询所有启用状态的角色，按 sort 排序。
     */
    public List<SysRole> list() {
        return sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getStatus, STATUS_ACTIVE)
                        .orderByAsc(SysRole::getSort));
    }
}
