/*
 * =============================================================================
 * 文件：sys/entity/SysUserRole.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：sys_user_role 实体：用户与角色的多对多关联，联合主键。
 * =============================================================================
 */
package agentx.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * sys_user_role 用户-角色关联表实体（联合主键）。
 */
@Data
@TableName("sys_user_role")
public class SysUserRole implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;

    private Long roleId;

    private LocalDateTime createdAt;
}
