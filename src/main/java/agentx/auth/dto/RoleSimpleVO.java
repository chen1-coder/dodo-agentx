/*
 * =============================================================================
 * 文件：auth/dto/RoleSimpleVO.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：角色简要信息：ID、代码和名称，不暴露内部字段。
 * =============================================================================
 */
package agentx.auth.dto;

import lombok.Data;

/**
 * 角色简要信息（不含 dataScope/sort/status 等内部字段）。
 */
@Data
public class RoleSimpleVO {

    private Long id;

    private String code;

    private String name;
}
