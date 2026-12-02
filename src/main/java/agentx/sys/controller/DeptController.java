/*
 * =============================================================================
 * 文件：sys/controller/DeptController.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：部门接口：仅 admin 可访问，返回部门树。
 * =============================================================================
 */
package agentx.sys.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import agentx.common.R;
import agentx.sys.entity.SysDept;
import agentx.sys.service.DeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 部门接口（只读树，仅 admin 可访问）。
 */
@RestController
@RequestMapping("/sys/dept")
@RequiredArgsConstructor
@SaCheckRole("admin")
public class DeptController {

    private final DeptService deptService;

    /**
     * 部门树（用于用户编辑时选择部门）。
     * <p>
     * 只读接口，部门数据由初始化 SQL 或数据库维护，本接口不提供增删改。
     */
    @GetMapping("/tree")
    public R<List<SysDept>> tree() {
        return R.ok(deptService.tree());
    }
}
