/*
 * =============================================================================
 * 文件：sys/controller/RoleController.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：角色接口：仅 admin 可访问，返回角色列表。
 * =============================================================================
 */
package agentx.sys.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import agentx.common.R;
import agentx.sys.entity.SysRole;
import agentx.sys.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 角色接口（只读列表，仅 admin 可访问）。
 */
@RestController
@RequestMapping("/sys/role")
@RequiredArgsConstructor
@SaCheckRole("admin")
public class RoleController {

    private final RoleService roleService;

    /**
     * 角色列表（用于用户编辑时选择角色）。
     * <p>
     * 只读接口，角色数据由初始化 SQL 或数据库维护，本接口不提供增删改。
     */
    @GetMapping("/list")
    public R<List<SysRole>> list() {
        return R.ok(roleService.list());
    }
}
