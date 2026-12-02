/*
 * =============================================================================
 * 文件：sys/entity/SysUserDept.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：sys_user_dept 实体：用户与部门的多对多关联，支持跨部门兼职。
 * =============================================================================
 */
package agentx.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * sys_user_dept 用户-部门关联表实体（联合主键，支持跨部门兼职）。
 */
@Data
@TableName("sys_user_dept")
public class SysUserDept implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;

    private Long deptId;

    private LocalDateTime createdAt;
}
